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
        String lockKey = buildLockKey("work-order", "submit");
        return distributedLockService.executeWithLock(lockKey, 3, 30, () -> {
            // 校验工单总金额与明细小计是否一致，防止客户端篡改金额
            validateAmountConsistency(dto);

            // 1. upsert 车辆
            Long vehicleId = vehicleMapper.getIdByPlateNumber(dto.getPlateNumber());
            if (vehicleId == null) {
                Vehicle vehicle = Vehicle.builder()
                        .plateNumber(dto.getPlateNumber())
                        .ownerName(dto.getOwnerName())
                        .Phone(dto.getPhone())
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
                        dto.getVinCode(), dto.getCarModel(), dto.getMileage());
            }

            // 2. 插入工单
            String orderNo = workOrderNoGenerator.generate();
            WorkOrder workOrder = WorkOrder.builder()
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
        });
    }

    /**
     * 修改工单：更新工单基本信息 + 重建维保项目明细
     * @param id
     * @param dto
     */
    @Override
    @Transactional
    public void update(Long id, WorkOrderSubmitDTO dto) {
        String lockKey = buildLockKey("work-order", "update", id);
        distributedLockService.executeWithLock(lockKey, 3, 30, () -> {
            // 校验工单是否存在且未删除
            WorkOrder existing = workOrderMapper.getById(id);
            if (existing == null || WorkOrder.IS_DELETED.equals(existing.getIsdeleted())) {
                throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
            }

            // 校验工单总金额与明细小计是否一致
            validateAmountConsistency(dto);

            // 更新车辆信息
            vehicleMapper.updateByPlateNumber(dto.getPlateNumber(),
                    dto.getOwnerName(), dto.getPhone(),
                    dto.getVinCode(), dto.getCarModel(), dto.getMileage());

            // 更新工单
            WorkOrder workOrder = WorkOrder.builder()
                    .id(id)
                    .totalAmount(dto.getTotalAmount())
                    .remark(dto.getRemark())
                    .updateTime(LocalDateTime.now())
                    .build();
            workOrderMapper.update(workOrder);

            // 重建维保项目明细：先删后批量插
            workOrderItemMapper.deleteByOrderId(id);
            insertWorkOrderItems(id, dto);
        });
    }

    /**
     * 逻辑删除工单
     * @param id
     */
    @Override
    @Transactional
    public void delete(Long id) {
        String lockKey = buildLockKey("work-order", "delete", id);
        distributedLockService.executeWithLock(lockKey, 3, 30, () -> {
            WorkOrder workOrder = workOrderMapper.getById(id);
            if (workOrder == null || WorkOrder.IS_DELETED.equals(workOrder.getIsdeleted())) {
                throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
            }
            // 已收款工单不允许删除
            if (WorkOrder.STATUS_PAID.equals(workOrder.getStatus())) {
                throw new OrderBusinessException(MessageConstant.ORDER_PAID_CANNOT_DELETE);
            }
            // 删除维保项目明细
            workOrderItemMapper.deleteByOrderId(id);
            workOrderMapper.deleteById(id);
        });
    }

    /**
     * 修改收款状态
     * @param orderNo
     * @param status
     */
    @Override
    @Transactional
    public void updatePayStatus(String orderNo, Integer status) {
        String lockKey = buildLockKey("work-order", "pay-status", orderNo);
        distributedLockService.executeWithLock(lockKey, 3, 30, () -> {
            workOrderMapper.updatePayStatus(orderNo, status);
        });
    }

    /**
     * 分页查询工单列表
     * @param dto
     */
    @Override
    public PageResult pageQuery(WorkOrderPageQueryDTO dto) {
        PageHelper.startPage(dto.getPage(), dto.getPageSize());
        Page<WorkOrderDetailVO> page = (Page<WorkOrderDetailVO>) workOrderMapper.pageQuery(dto);
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 查询工单详情
     * @param id
     */
    @Override
    public WorkOrderDetailVO getDetail(Long id) {
        return workOrderMapper.getDetailById(id);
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
     * 构建分布式锁 key：f6car:lock:user:{userId}:op:{biz}:{op}:{ids...}
     */
    private String buildLockKey(String biz, String op, Object... ids) {
        Long userId = BaseContext.getCurrentId();
        StringBuilder key = new StringBuilder(RedisKeyConstant.LOCK_PREFIX)
                .append("user:").append(userId == null ? "anonymous" : userId)
                .append(":op:").append(biz).append(":").append(op);
        for (Object id : ids) {
            key.append(":").append(id);
        }
        return key.toString();
    }
}
