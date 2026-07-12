package com.f6car.mapper;

import com.f6car.dto.WorkOrderPageQueryDTO;
import com.f6car.entity.WorkOrder;
import com.f6car.vo.WorkOrderDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface WorkOrderMapper {

    /**插入工单（回写自增 id）
     * @param workOrder
     * @return
     */
    void insert(WorkOrder workOrder);

    /**更新工单基本信息
     * @param workOrder
     * @param shopId 门店 ID（用于数据隔离）
     * @return
     */
    void update(@Param("workOrder") WorkOrder workOrder, @Param("shopId") Long shopId);

    /**根据 id 查询工单（带门店隔离）
     * @param id
     * @param shopId 门店 ID
     * @return
     */
    WorkOrder getById(@Param("id") Long id, @Param("shopId") Long shopId);

    /**根据 id 逻辑删除（带门店隔离）
     * @param id
     * @param shopId 门店 ID
     * @return
     */
    @Update("update work_order set isdeleted = 1 where id = #{id} and shop_id = #{shopId}")
    void deleteById(@Param("id") Long id, @Param("shopId") Long shopId);

    /**根据订单编号查询工单（带门店隔离）
     * @param orderNo
     * @param shopId 门店 ID
     * @return
     */
    @Select("select * from work_order where order_no = #{orderNo} and isdeleted = 0 and shop_id = #{shopId}")
    WorkOrder getByOrderNo(@Param("orderNo") String orderNo, @Param("shopId") Long shopId);

    /**根据 orderNo 修改收款状态（带门店隔离）
     * @param orderNo
     * @param status
     * @param shopId 门店 ID
     * @return
     */
    @Update("update work_order set status = #{status} where order_no = #{orderNo} and shop_id = #{shopId}")
    void updatePayStatus(@Param("orderNo") String orderNo, @Param("status") int status, @Param("shopId") Long shopId);

    /**分页查询工单列表（关联 vehicle，带门店隔离）
     * @param dto
     * @param shopId 门店 ID
     * @return
     */
    List<WorkOrderDetailVO> pageQuery(@Param("dto") WorkOrderPageQueryDTO dto, @Param("shopId") Long shopId);

    /**根据 id 查询工单详情（含维保项目明细，带门店隔离）
     * @param id
     * @param shopId 门店 ID
     * @return
     */
    WorkOrderDetailVO getDetailById(@Param("id") Long id, @Param("shopId") Long shopId);
}
