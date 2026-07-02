package com.f6car.service;

import com.f6car.dto.MemberCardDTO;
import com.f6car.dto.MemberCardPageQueryDTO;
import com.f6car.result.PageResult;
import com.f6car.vo.MemberCardVO;

import java.math.BigDecimal;

public interface MemberCardService {

    /** 分页查询会员卡列表 */
    PageResult pageQuery(MemberCardPageQueryDTO dto);

    /** 开卡 */
    Long createCard(MemberCardDTO dto);

    /** 编辑卡 */
    void updateCard(Long id, MemberCardDTO dto);

    /** 逻辑删除 */
    void deleteCard(Long id);

    /** 计次卡扣 times 次 */
    void deductTimes(Long id, int times);

    /** 储值卡扣款，返回影响行数 */
    int deductBalance(Long id, BigDecimal amount);

    /** 储值卡充值 */
    void recharge(Long id, BigDecimal amount);

    /** 查详情 */
    MemberCardVO getById(Long id);
}
