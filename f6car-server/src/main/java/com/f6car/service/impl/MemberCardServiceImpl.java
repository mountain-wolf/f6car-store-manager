package com.f6car.service.impl;

import com.f6car.dto.MemberCardDTO;
import com.f6car.dto.MemberCardPageQueryDTO;
import com.f6car.entity.MemberCard;
import com.f6car.mapper.MemberCardMapper;
import com.f6car.result.PageResult;
import com.f6car.service.MemberCardService;
import com.f6car.vo.MemberCardVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class MemberCardServiceImpl implements MemberCardService {

    @Autowired
    private MemberCardMapper memberCardMapper;

    /**
     * 分页查询会员卡信息
     * @param dto
     * @return
     */
    @Override
    public PageResult pageQuery(MemberCardPageQueryDTO dto) {
        PageHelper.startPage(dto.getPage(), dto.getPageSize());
        Page<MemberCardVO> page = (Page<MemberCardVO>) memberCardMapper.pageQuery(dto);
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 新增会员卡
     * @param dto
     * @return
     */
    @Override
    public Long createCard(MemberCardDTO dto) {
        MemberCard card = MemberCard.builder()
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
        memberCardMapper.update(card);
    }

    /**
     * 删除会员卡
     * @param id
     */
    @Override
    public void deleteCard(Long id) {
        memberCardMapper.deleteById(id);
    }

    /**
     * 扣减会员卡的次数
     * @param id
     * @param times
     */
    @Override
    public void deductTimes(Long id, int times) {
        memberCardMapper.deductTimes(id, times);
    }

    /**
     * 扣减会员卡的余额
     * @param id
     * @param amount
     * @return 影响行数
     */
    @Override
    public int deductBalance(Long id, BigDecimal amount) {
        return memberCardMapper.deductBalance(id, amount);
    }

    /**
     * 充值会员卡
     * @param id
     * @param amount
     */
    @Override
    public void recharge(Long id, BigDecimal amount) {
        memberCardMapper.recharge(id, amount);
    }

    /**
     * 根据id查询会员卡信息
     * @param id
     * @return
     */
    @Override
    public MemberCardVO getById(Long id) {
        return memberCardMapper.getById(id);
    }
}
