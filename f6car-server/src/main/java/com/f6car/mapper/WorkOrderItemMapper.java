package com.f6car.mapper;

import com.f6car.entity.WorkOrderItem;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WorkOrderItemMapper {

    /**批量插入工单维保项目明细
     * @param list
     * @return
     */
    void batchInsert(List<WorkOrderItem> list);

    /**根据工单 id 删除所有明细
     * @param orderId
     * @return
     */
    @Delete("delete from work_order_item where order_id = #{orderId}")
    void deleteByOrderId(Long orderId);
}
