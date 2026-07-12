package com.f6car.service;

import com.f6car.dto.MemberCardDTO;
import com.f6car.dto.MemberCardDeductDTO;
import com.f6car.dto.MemberCardPageQueryDTO;
import com.f6car.result.PageResult;
import com.f6car.vo.MemberCardConsumptionRecordVO;
import com.f6car.vo.MemberCardVO;

import java.util.List;

import java.math.BigDecimal;

public interface MemberCardService {

    /** 分页查询会员卡列表
     * @param dto
     * @return
     */
    PageResult pageQuery(MemberCardPageQueryDTO dto);

    /** 开卡
     * @param dto
     * @return
     */
    Long createCard(MemberCardDTO dto);

    /** 编辑卡
     * @param id
     * @param dto
     * @return
     */
    void updateCard(Long id, MemberCardDTO dto);

    /** 逻辑删除
     * @param id
     * @return
     */
    void deleteCard(Long id);

    /** 计次卡扣 times 次
     * @param id
     * @param times
     */
    void deductTimes(Long id, int times, MemberCardDeductDTO dto);

    /** 储值卡扣款，返回影响行数
     * @param id
     * @param amount
     * @return
     */
    int deductBalance(Long id, BigDecimal amount, MemberCardDeductDTO dto);

    /** 储值卡充值
     * @param id
     * @param amount
     * @return
     */
    void recharge(Long id, BigDecimal amount);

    /** 查看详情
     * @param id
     * @return
     */
    MemberCardVO getById(Long id);
    /** 根据会员卡 ID 查询消费记录
     * @param memberCardId
     * @return
     */
    List<MemberCardConsumptionRecordVO> listConsumptionRecords(Long memberCardId);
}
