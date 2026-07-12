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

    /** 根据 id 更新会员卡基本信息（带门店隔离）
     * @param card
     * @param shopId 门店 ID
     * @return
     */
    void update(@Param("card") MemberCard card, @Param("shopId") Long shopId);

    /** 逻辑删除（带门店隔离）
     * @param id
     * @param shopId 门店 ID
     * @return
     */
    @Update("update member_card set isdeleted = 1 where id = #{id} and shop_id = #{shopId}")
    void deleteById(@Param("id") Long id, @Param("shopId") Long shopId);

    /** 计次卡扣次（SQL 层防止超扣，带门店隔离）
     * @param id
     * @param times
     * @param shopId 门店 ID
     * @return 影响行数，0 表示超扣或卡不存在
     */
    @Update("update member_card set used_times = used_times + #{times}, update_time = NOW() where id = #{id} and isdeleted = 0 and shop_id = #{shopId} and used_times + #{times} <= total_times")
    int deductTimes(@Param("id") Long id, @Param("times") int times, @Param("shopId") Long shopId);

    /** 储值卡扣款（余额不能扣成负数，带门店隔离）
     * @param id
     * @param amount
     * @param shopId 门店 ID
     * @return
     */
    @Update("update member_card set balance = balance - #{amount}, update_time = NOW() where id = #{id} and isdeleted = 0 and shop_id = #{shopId} and balance >= #{amount}")
    int deductBalance(@Param("id") Long id, @Param("amount") BigDecimal amount, @Param("shopId") Long shopId);

    /** 储值卡充值（带门店隔离）
     * @param id
     * @param amount
     * @param shopId 门店 ID
     * @return
     */
    @Update("update member_card set balance = balance + #{amount}, update_time = NOW() where id = #{id} and isdeleted = 0 and shop_id = #{shopId}")
    void recharge(@Param("id") Long id, @Param("amount") BigDecimal amount, @Param("shopId") Long shopId);

    /** 分页查询（带门店隔离）
     * @param dto
     * @param shopId 门店 ID
     * @return
     */
    List<MemberCardVO> pageQuery(@Param("dto") MemberCardPageQueryDTO dto, @Param("shopId") Long shopId);

    /** 根据 id 查详情（带门店隔离）
     * @param id
     * @param shopId 门店 ID
     * @return
     */
    MemberCardVO getById(@Param("id") Long id, @Param("shopId") Long shopId);
}
