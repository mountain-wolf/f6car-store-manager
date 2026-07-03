package com.f6car.mapper;

import com.f6car.dto.MemberCardPageQueryDTO;
import com.f6car.entity.MemberCard;
import com.f6car.vo.MemberCardVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface MemberCardMapper {

    /** 插入新会员卡（回写自增 id）
     * @param card
     * @return
     */
    void insert(MemberCard card);

    /** 根据 id 更新会员卡基本信息
     * @param card
     * @return
     */
    void update(MemberCard card);

    /** 逻辑删除
     * @param id
     * @return
     */
    @Update("update member_card set isdeleted = 1 where id = #{id}")
    void deleteById(Long id);

    /** 计次卡扣次
     * @param id
     * @param times
     * @return
     */
    @Update("update member_card set used_times = used_times + #{times}, update_time = NOW() where id = #{id} and isdeleted = 0")
    void deductTimes(@Param("id") Long id, @Param("times") int times);

    /** 储值卡扣款（余额不能扣成负数）
     * @param id
     * @param amount
     * @return
     */
    @Update("update member_card set balance = balance - #{amount}, update_time = NOW() where id = #{id} and isdeleted = 0 and balance >= #{amount}")
    int deductBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);

    /** 储值卡充值
     * @param id
     * @param amount
     * @return
     */
    @Update("update member_card set balance = balance + #{amount}, update_time = NOW() where id = #{id} and isdeleted = 0")
    void recharge(@Param("id") Long id, @Param("amount") BigDecimal amount);

    /** 分页查询
     * @param dto
     * @return
     */
    List<MemberCardVO> pageQuery(MemberCardPageQueryDTO dto);

    /** 根据 id 查详情
     * @param id
     * @return
     */
    MemberCardVO getById(Long id);
}
