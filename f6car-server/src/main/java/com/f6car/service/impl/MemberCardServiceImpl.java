package com.f6car.service.impl;

import com.f6car.constant.MessageConstant;
import com.f6car.constant.RedisKeyConstant;
import com.f6car.context.BaseContext;
import com.f6car.dto.MemberCardDTO;
import com.f6car.dto.MemberCardDeductDTO;
import com.f6car.dto.MemberCardPageQueryDTO;
import com.f6car.entity.MemberCard;
import com.f6car.entity.MemberCardConsumptionRecord;
import com.f6car.exception.MemberCardBusinessException;
import com.f6car.mapper.MemberCardConsumptionRecordMapper;
import com.f6car.mapper.MemberCardMapper;
import com.f6car.result.PageResult;
import com.f6car.service.DistributedLockService;
import com.f6car.service.MemberCardService;
import com.f6car.vo.MemberCardConsumptionRecordVO;
import com.f6car.vo.MemberCardVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class MemberCardServiceImpl implements MemberCardService {

    @Autowired
    private MemberCardMapper memberCardMapper;

    /** 消费记录 Mapper */
    @Autowired
    private MemberCardConsumptionRecordMapper consumptionRecordMapper;

    /** 分布式锁服务：用于扣卡/扣款/充值等并发敏感操作的互斥控制 */
    @Autowired
    private DistributedLockService lockService;

    /**
     * 分页查询会员卡信息
     * @param dto
     * @return
     */
    @Override
    public PageResult pageQuery(MemberCardPageQueryDTO dto) {
        Long shopId = BaseContext.getCurrentShopId();
        PageHelper.startPage(dto.getPage(), dto.getPageSize());
        Page<MemberCardVO> page = (Page<MemberCardVO>) memberCardMapper.pageQuery(dto, shopId);
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 新增会员卡
     * @param dto
     * @return
     */
    @Override
    public Long createCard(MemberCardDTO dto) {
        Long shopId = BaseContext.getCurrentShopId();
        MemberCard card = MemberCard.builder()
                .shopId(shopId)
                .cardName(dto.getCardName())
                .cardType(dto.getCardType())
                .ownerName(dto.getOwnerName())
                .phone(dto.getPhone())
                .plateNumber(dto.getPlateNumber())
                .totalTimes(dto.getTotalTimes())
                .usedTimes(0)
                .expireDate(dto.getExpireDate())
                .balance(dto.getBalance() != null ? dto.getBalance() : BigDecimal.ZERO)
                .remark(dto.getRemark() != null ? dto.getRemark() : "")
                .isdeleted(0)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        memberCardMapper.insert(card);
        log.info("开卡成功，id={}", card.getId());
        return card.getId();
    }

    /**
     * 修改会员卡信息
     * @param id
     * @param dto
     */
    @Override
    public void updateCard(Long id, MemberCardDTO dto) {
        Long shopId = BaseContext.getCurrentShopId();
        // 写锁（排他）：独占整张卡，与所有减扣（扣次/扣款/充值）及删除互斥
        String lockKey = buildCardLockKey(id);
        lockService.executeWithWriteLock(lockKey, 3, () -> doUpdateCard(id, dto, shopId));
    }

    /**
     * 删除会员卡
     * @param id
     */
    @Override
    public void deleteCard(Long id) {
        Long shopId = BaseContext.getCurrentShopId();
        // 写锁（排他）：独占整张卡，与所有减扣（扣次/扣款/充值）及修改互斥
        String lockKey = buildCardLockKey(id);
        lockService.executeWithWriteLock(lockKey, 3, () -> doDeleteCard(id, shopId));
    }

    /**
     * 构建会员卡读写锁 Key：f6car:lock:card:write:{id}
     * <p>
     * 同一张卡的所有并发控制操作共用此 Key、落在同一把读写锁上：
     * 减扣类（扣次/扣款/充值）走读锁、彼此可并发；修改/删除走写锁、独占互斥。
     * </p>
     */
    private String buildCardLockKey(Long id) {
        return RedisKeyConstant.LOCK_PREFIX + "card:write:" + id;
    }

    /**
     * 扣减会员卡的次数（计次卡 / 年卡通用）
     * <p>
     * 并发安全策略：
     * 1. 分布式锁保证同一张卡的扣卡操作串行化
     * 2. 先查卡校验卡类型和状态（计次卡检查剩余次数，年卡检查有效期）
     * 3. SQL 层用 used_times + times <= total_times 兜底，双重保障
     * </p>
     *
     * @param id    会员卡 ID
     * @param times 扣除次数（年卡固定传 1）
     */
    @Override
    public void deductTimes(Long id, int times, MemberCardDeductDTO dto) {
        Long shopId = BaseContext.getCurrentShopId();
        // 读锁（共享）：扣次/扣款/充值三者互不阻塞、可并发，仅靠 SQL 原子条件兑底；
        // 但与修改/删除的写锁互斥
        String lockKey = buildCardLockKey(id);
        lockService.executeWithReadLock(lockKey, 3, () -> doDeductTimes(id, times, dto, shopId));
    }

    /**
     * 扣减储值卡余额
     * <p>
     * 并发安全策略：
     * 1. 分布式锁保证同一张卡的扣款操作串行化
     * 2. SQL 层用 balance >= amount 兜底，防止余额扣成负数
     * </p>
     *
     * @param id     会员卡 ID
     * @param amount 扣款金额
     * @return 影响行数
     */
    @Override
    public int deductBalance(Long id, BigDecimal amount, MemberCardDeductDTO dto) {
        Long shopId = BaseContext.getCurrentShopId();
        // 读锁（共享）：扣次/扣款/充值三者互不阻塞、可并发，仅靠 SQL balance >= amount 兑底；
        // 但与修改/删除的写锁互斥
        String lockKey = buildCardLockKey(id);
        return lockService.executeWithReadLock(lockKey, 3, () -> {
            return doDeductBalance(id, amount, dto, shopId);
        });
    }

    /**
     * 储值卡充值
     * <p>
     * 并发安全策略：分布式锁保证同一张卡的充值和扣款不交叉执行
     * </p>
     *
     * @param id     会员卡 ID
     * @param amount 充值金额
     */
    @Override
    public void recharge(Long id, BigDecimal amount) {
        Long shopId = BaseContext.getCurrentShopId();
        // 读锁（共享）：扣次/扣款/充值三者互不阻塞、可并发，充值为单条原子 UPDATE；
        // 但与修改/删除的写锁互斥
        String lockKey = buildCardLockKey(id);
        lockService.executeWithReadLock(lockKey, 3, () -> doRecharge(id, amount, shopId));
    }

    /**
     * 根据id查询会员卡信息
     * @param id
     * @return
     */
    @Override
    public MemberCardVO getById(Long id) {
        Long shopId = BaseContext.getCurrentShopId();
        return memberCardMapper.getById(id, shopId);
    }

    @Override
    public List<MemberCardConsumptionRecordVO> listConsumptionRecords(Long memberCardId) {
        return consumptionRecordMapper.listByMemberCardId(memberCardId);
    }

    /**
     * 扣次核心逻辑（在分布式锁内执行，保证同一张卡扣次串行）
     */
    private void doDeductTimes(Long id, int times, MemberCardDeductDTO dto, Long shopId) {
        // 1. 查询当前卡信息（带门店隔离）
        MemberCardVO card = memberCardMapper.getById(id, shopId);
        if (card == null) {
            throw new MemberCardBusinessException("会员卡不存在");
        }

        // 2. 根据卡类型做不同的业务校验
        if (card.getCardType() == MemberCard.TYPE_COUNT) {
            // 计次卡：检查剩余次数是否足够
            int remain = (card.getTotalTimes() == null ? 0 : card.getTotalTimes())
                       - (card.getUsedTimes() == null ? 0 : card.getUsedTimes());
            if (times > remain) {
                throw new MemberCardBusinessException("剩余次数不足");
            }
        } else if (card.getCardType() == MemberCard.TYPE_YEAR) {
            // 年卡：检查有效期是否已过期
            if (card.getExpireDate() == null || card.getExpireDate().isBefore(LocalDate.now())) {
                throw new MemberCardBusinessException("年卡已过期");
            }
        }

        // 3. 执行扣次（SQL 层有 used_times + times <= total_times 兜底，带门店隔离）
        int rows = memberCardMapper.deductTimes(id, times, shopId);
        if (rows == 0) {
            // 兜底：如果 SQL 没有更新任何行，说明并发冲突导致超扣
            throw new MemberCardBusinessException("扣次失败，请重试");
        }

        // 4. 保存消费记录
        saveConsumptionRecord(id, card.getCardType(), times, null, dto);

        log.info("扣次成功：cardId={}, times={}", id, times);
    }

    /**
     * 储值卡扣款核心逻辑（在分布式锁内执行，与充值互斥）
     */
    private int doDeductBalance(Long id, BigDecimal amount, MemberCardDeductDTO dto, Long shopId) {
        // SQL 层已有 balance >= amount 条件，防止扣成负数（带门店隔离）
        int rows = memberCardMapper.deductBalance(id, amount, shopId);
        if (rows == 0) {
            throw new MemberCardBusinessException(MessageConstant.MEMBER_CARD_BALANCE_NOT_ENOUGH);
        }

        // 查询卡类型用于记录（带门店隔离）
        MemberCardVO card = memberCardMapper.getById(id, shopId);
        if (card != null) {
            saveConsumptionRecord(id, card.getCardType(), null, amount, dto);
        }

        log.info("储值卡扣款成功：cardId={}, amount={}", id, amount);
        return rows;
    }

    /**
     * 储值卡充值核心逻辑（在分布式锁内执行，与扣款互斥）
     */
    private void doRecharge(Long id, BigDecimal amount, Long shopId) {
        memberCardMapper.recharge(id, amount, shopId);
        log.info("储值卡充值成功：cardId={}, amount={}", id, amount);
    }

    /**
     * 修改会员卡核心逻辑（在分布式锁内执行，与删除共用 write 锁互斥）
     */
    private void doUpdateCard(Long id, MemberCardDTO dto, Long shopId) {
        MemberCard card = MemberCard.builder()
                .id(id)
                .cardName(dto.getCardName())
                .ownerName(dto.getOwnerName())
                .phone(dto.getPhone())
                .plateNumber(dto.getPlateNumber())
                .totalTimes(dto.getTotalTimes())
                .expireDate(dto.getExpireDate())
                .balance(dto.getBalance())
                .remark(dto.getRemark())
                .updateTime(LocalDateTime.now())
                .build();
        memberCardMapper.update(card, shopId);
    }

    /**
     * 删除会员卡核心逻辑（在分布式锁内执行，与修改共用 write 锁互斥）
     */
    private void doDeleteCard(Long id, Long shopId) {
        memberCardMapper.deleteById(id, shopId);
    }

    /**
     * 保存消费记录
     */
    private void saveConsumptionRecord(Long memberCardId, Integer cardType,
                                       Integer quantity, BigDecimal amount,
                                       MemberCardDeductDTO dto) {
        MemberCardConsumptionRecord record = MemberCardConsumptionRecord.builder()
                .memberCardId(memberCardId)
                .cardType(cardType)
                .consumptionDate(dto.getConsumptionDate())
                .consumerName(dto.getConsumerName())
                .quantity(quantity)
                .amount(amount)
                .recorder(dto.getRecorder())
                .remark(dto.getRemark())
                .isdeleted(0)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        consumptionRecordMapper.insert(record);
        log.info("保存消费记录：cardId={}, recordId={}", memberCardId, record.getId());
    }
}
