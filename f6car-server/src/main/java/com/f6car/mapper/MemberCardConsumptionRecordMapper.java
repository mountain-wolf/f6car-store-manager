package com.f6car.mapper;

import com.f6car.entity.MemberCardConsumptionRecord;
import com.f6car.vo.MemberCardConsumptionRecordVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 会员卡消费记录 Mapper
 */
@Mapper
public interface MemberCardConsumptionRecordMapper {

    /**
     * 插入消费记录
     * @param record
     */
    void insert(MemberCardConsumptionRecord record);

    /**
     * 根据会员卡 ID 查询消费记录列表（按消费日期倒序）
     * @param memberCardId
     * @return
     */
    List<MemberCardConsumptionRecordVO> listByMemberCardId(Long memberCardId);
}
