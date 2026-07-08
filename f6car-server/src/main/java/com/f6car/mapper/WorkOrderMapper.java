package com.f6car.mapper;

import com.f6car.dto.WorkOrderPageQueryDTO;
import com.f6car.entity.WorkOrder;
import com.f6car.vo.WorkOrderDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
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
     * @return
     */
    void update(WorkOrder workOrder);

    /**根据 id 查询工单
     * @param id
     * @return
     */
    WorkOrder getById(Long id);

    /**根据 id 逻辑删除
     * @param id
     * @return
     */
    @Update("update work_order set isdeleted = 1 where id = #{id}")
    void deleteById(Long id);

    /**根据 orderNo 修改收款状态
     * @param orderNo
     * @param status
     * @return
     */
    @Update("update work_order set status = #{status} where order_no = #{orderNo}")
    void updatePayStatus(@Param("orderNo") String orderNo, @Param("status") int status);

    /**分页查询工单列表（关联 vehicle）
     * @param dto
     * @return
     */
    List<WorkOrderDetailVO> pageQuery(WorkOrderPageQueryDTO dto);

    /**根据 id 查询工单详情（含维保项目明细）
     * @param id
     * @return
     */
    WorkOrderDetailVO getDetailById(Long id);
}
