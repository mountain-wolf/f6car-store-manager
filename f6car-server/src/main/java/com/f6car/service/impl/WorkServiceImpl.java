package com.f6car.service.impl;

import com.f6car.constant.MessageConstant;
import com.f6car.constant.RedisKeyConstant;
import com.f6car.context.BaseContext;
import com.f6car.dto.WorkOrderPageQueryDTO;
import com.f6car.dto.WorkOrderSubmitDTO;
import com.f6car.entity.Vehicle;
import com.f6car.entity.WorkOrder;
import com.f6car.entity.WorkOrderItem;
import com.f6car.exception.OrderBusinessException;
import com.f6car.mapper.VehicleMapper;
import com.f6car.mapper.WorkOrderItemMapper;
import com.f6car.mapper.WorkOrderMapper;
import com.f6car.result.PageResult;
import com.f6car.service.DistributedLockService;
import com.f6car.service.WorkService;
import com.f6car.utils.WorkOrderNoGenerator;
import com.f6car.vo.WorkOrderDetailVO;
import com.f6car.vo.WorkOrderSubmitVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkServiceImpl implements WorkService {

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderItemMapper workOrderItemMapper;
    private final VehicleMapper vehicleMapper;
    private final WorkOrderNoGenerator workOrderNoGenerator;
    private final DistributedLockService distributedLockService;

    /**
     * 接车开单
     * @param dto
     * 1. upsert 车辆信息，获取 vehicleId
     * 2. 生成工单编号并插入 work_order
     * 3. 批量插入 work_order_item 明细
     */
    @Override
    @Transactional
    public WorkOrderSubmitVO submit(WorkOrderSubmitDTO dto) {
        Long shopId = BaseContext.getCurrentShopId();
        // 校验工单总金额与明细小计是否一致，防止客户端篡改金额
        validateAmountConsistency(dto);

        // 1. upsert 车辆（带门店隔离）
        Long vehicleId = vehicleMapper.getIdByPlateNumber(dto.getPlateNumber(), shopId);
        if (vehicleId == null) {
            Vehicle vehicle = Vehicle.builder()
                    .shopId(shopId)
                    .plateNumber(dto.getPlateNumber())
                    .ownerName(dto.getOwnerName())
                    .phone(dto.getPhone())
                    .vinCode(dto.getVinCode())
                    .carModel(dto.getCarModel())
                    .mileage(dto.getMileage())
                    .isdeleted(0)
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();
            vehicleMapper.insert(vehicle);
            vehicleId = vehicle.getId();
        } else {
            vehicleMapper.updateByPlateNumber(dto.getPlateNumber(),
                    dto.getOwnerName(), dto.getPhone(),
                    dto.getVinCode(), dto.getCarModel(), dto.getMileage(), shopId);
        }

        // 2. 插入工单（携带 shopId）
        String orderNo = workOrderNoGenerator.generate(shopId);
        WorkOrder workOrder = WorkOrder.builder()
                .shopId(shopId)
                .orderNo(orderNo)
                .vehicleId(vehicleId)
                .totalAmount(dto.getTotalAmount())
                .status(WorkOrder.STATUS_UNPAID)
                .remark(dto.getRemark())
                .isdeleted(WorkOrder.IS_NORMAL)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        workOrderMapper.insert(workOrder);
        log.info("接车开单成功，工单号：{}，id：{}", orderNo, workOrder.getId());

        // 3. 批量插入维保项目明细
        insertWorkOrderItems(workOrder.getId(), dto);

        return WorkOrderSubmitVO.builder()
                .id(workOrder.getId())
                .orderNo(orderNo)
                .build();
    }

    /**
     * 修改工单：更新工单基本信息 + 重建维保项目明细
     * @param id
     * @param dto
     */
    @Override
    @Transactional
    public void update(Long id, WorkOrderSubmitDTO dto) {
        Long shopId = BaseContext.getCurrentShopId();
        // 校验工单总金额与明细小计是否一致；纯参数校验与并发无关，
        // 放锁外提前快速失败并缩短持锁时间
        validateAmountConsistency(dto);
        // 与 delete 共用同一把锁（work-order:{id}），保证同一工单的
        // 修改与删除相互互斥，防止一边改一边删导致数据错乱
        String lockKey = buildLockKey("work-order", id);
        distributedLockService.executeWithLock(lockKey, 3, () -> doUpdate(id, dto, shopId));
    }

    /**
     * 逻辑删除工单
     * @param id
     */
    @Override
    @Transactional
    public void delete(Long id) {
        Long shopId = BaseContext.getCurrentShopId();
        // 与 update 共用同一把锁（work-order:{id}），保证同一工单的
        // 修改与删除相互互斥
        String lockKey = buildLockKey("work-order", id);
        distributedLockService.executeWithLock(lockKey, 3, () -> doDelete(id, shopId));
    }

    /**
     * 修改收款状态
     * @param orderNo
     * @param status
     */
    @Override
    @Transactional
    public void updatePayStatus(String orderNo, Integer status) {
        Long shopId = BaseContext.getCurrentShopId();

        // 1. 校验目标状态合法性（纯参数校验，与并发无关，锁外提前快速失败）
        if (!WorkOrder.STATUS_UNPAID.equals(status)
                && !WorkOrder.STATUS_CREDIT.equals(status)
                && !WorkOrder.STATUS_PAID.equals(status)) {
            throw new OrderBusinessException("无效的收款状态");
        }

        // 2. 先按工单号查出工单，拿到全局唯一的工单 id，
        //    以便与 update/delete 共用同一把锁（work-order:{id}），
        //    保证同一工单的修改、删除、改收款状态三者相互互斥
        WorkOrder order = workOrderMapper.getByOrderNo(orderNo, shopId);
        if (order == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        String lockKey = buildLockKey("work-order", order.getId());
        distributedLockService.executeWithLock(lockKey, 3, () -> doUpdatePayStatus(orderNo, status, shopId));
    }

    /**
     * 分页查询工单列表
     * @param dto
     */
    @Override
    public PageResult pageQuery(WorkOrderPageQueryDTO dto) {
        Long shopId = BaseContext.getCurrentShopId();
        PageHelper.startPage(dto.getPage(), dto.getPageSize());
        Page<WorkOrderDetailVO> page = (Page<WorkOrderDetailVO>) workOrderMapper.pageQuery(dto, shopId);
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 查询工单详情
     * @param id
     */
    @Override
    public WorkOrderDetailVO getDetail(Long id) {
        Long shopId = BaseContext.getCurrentShopId();
        return workOrderMapper.getDetailById(id, shopId);
    }

    /**
     * 修改工单核心逻辑（在分布式锁内执行，与删除、改收款状态共用 write 锁互斥）
     */
    private void doUpdate(Long id, WorkOrderSubmitDTO dto, Long shopId) {
        // 校验工单是否存在且未删除（带门店隔离）
        WorkOrder existing = workOrderMapper.getById(id, shopId);
        if (existing == null || WorkOrder.IS_DELETED.equals(existing.getIsdeleted())) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 更新车辆信息（带门店隔离）
        vehicleMapper.updateByPlateNumber(dto.getPlateNumber(),
                dto.getOwnerName(), dto.getPhone(),
                dto.getVinCode(), dto.getCarModel(), dto.getMileage(), shopId);

        // 更新工单（带门店隔离）
        WorkOrder workOrder = WorkOrder.builder()
                .id(id)
                .totalAmount(dto.getTotalAmount())
                .remark(dto.getRemark())
                .updateTime(LocalDateTime.now())
                .build();
        workOrderMapper.update(workOrder, shopId);

        // 重建维保项目明细：先删后批量插
        workOrderItemMapper.deleteByOrderId(id);
        insertWorkOrderItems(id, dto);
    }

    /**
     * 逻辑删除工单核心逻辑（在分布式锁内执行，与修改、改收款状态共用 write 锁互斥）
     */
    private void doDelete(Long id, Long shopId) {
        WorkOrder workOrder = workOrderMapper.getById(id, shopId);
        if (workOrder == null || WorkOrder.IS_DELETED.equals(workOrder.getIsdeleted())) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        // 已收款工单不允许删除
        if (WorkOrder.STATUS_PAID.equals(workOrder.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_PAID_CANNOT_DELETE);
        }
        // 删除维保项目明细
        workOrderItemMapper.deleteByOrderId(id);
        workOrderMapper.deleteById(id, shopId);
    }

    /**
     * 修改收款状态核心逻辑（在分布式锁内执行）
     */
    private void doUpdatePayStatus(String orderNo, Integer status, Long shopId) {
        // 3. 加锁后重新查询最新状态，避免用加锁前的旧快照校验导致重复收款
        WorkOrder latest = workOrderMapper.getByOrderNo(orderNo, shopId);
        if (latest == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        // 4. 状态机校验：已收款不允许再修改
        if (WorkOrder.STATUS_PAID.equals(latest.getStatus())) {
            throw new OrderBusinessException("已收款工单不允许修改收款状态");
        }
        // 5. 执行更新（带门店隔离）
        workOrderMapper.updatePayStatus(orderNo, status, shopId);
    }

    /**
     * 批量插入维保项目明细
     * @param workOrderId
     */
    private void insertWorkOrderItems(Long workOrderId, WorkOrderSubmitDTO dto) {
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            return;
        }
        AtomicInteger sortIdx = new AtomicInteger(1);
        LocalDateTime now = LocalDateTime.now();
        List<WorkOrderItem> items = dto.getItems().stream().map(item -> {
            BigDecimal subtotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQty()));
            return WorkOrderItem.builder()
                    .orderId(workOrderId)
                    .itemId(item.getItemId())
                    .itemName(item.getName())
                    .unitPrice(item.getPrice())
                    .quantity(item.getQty())
                    .subtotal(subtotal)
                    .sort(sortIdx.getAndIncrement())
                    .createTime(now)
                    .updateTime(now)
                    .build();
        }).collect(Collectors.toList());
        workOrderItemMapper.batchInsert(items);
    }

    /**
     * 校验工单总金额与明细小计是否一致
     */
    private void validateAmountConsistency(WorkOrderSubmitDTO dto) {
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            return;
        }
        BigDecimal computed = dto.getItems().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQty())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (computed.compareTo(dto.getTotalAmount()) != 0) {
            throw new OrderBusinessException(MessageConstant.ORDER_AMOUNT_MISMATCH);
        }
    }

    /**
     * 构建分布式锁 key：f6car:lock:{biz}:{id1}:{id2}...
     * <p>
     * 锁 key 只由「业务 + 资源标识」决定，不含 userId，也不含操作类型：
     * 同一工单的修改、删除、改收款状态本就应相互互斥，用同一把「按工单 id」的锁即可，
     * 无需再按操作细分（原 op=write 段对这三个操作是常量，属冗余，已移除）。
     * 保留 biz 段是给 id 加资源类型命名空间，避免与其它资源（如会员卡）相同 id 的锁串号。
     * 不含 userId 的原因：本项目每家店（含分店）为一个账号，同一账号可多设备同时登录，
     * 要保证的是「同一资源同一时刻只被一个操作串行处理」，这只与资源本身有关、与设备无关；
     * 工单 id 全局唯一已能精确定位资源，拼 userId 只是冗余且易误导为「按用户加锁」。
     * </p>
     */
    private String buildLockKey(String biz, Object... ids) {
        StringBuilder key = new StringBuilder(RedisKeyConstant.LOCK_PREFIX).append(biz);
        for (Object id : ids) {
            key.append(":").append(id);
        }
        return key.toString();
    }
}
