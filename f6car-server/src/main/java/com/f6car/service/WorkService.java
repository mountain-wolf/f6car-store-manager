package com.f6car.service;

import com.f6car.dto.WorkOrderPageQueryDTO;
import com.f6car.dto.WorkOrderSubmitDTO;
import com.f6car.result.PageResult;
import com.f6car.vo.WorkOrderDetailVO;
import com.f6car.vo.WorkOrderSubmitVO;

public interface WorkService {

    /**接车开单
     * @param workOrderSubmitDTO
     * @return
     */
    WorkOrderSubmitVO submit(WorkOrderSubmitDTO workOrderSubmitDTO);

    /**修改工单
     * @param id
     * @param workOrderSubmitDTO
     * @return
     */
    void update(Long id, WorkOrderSubmitDTO workOrderSubmitDTO);

    /**逻辑删除工单
     * @param id
     * @return
     */
    void delete(Long id);

    /**修改收款状态
     * @param orderNo
     * @param status
     * @return
     */
    void updatePayStatus(String orderNo, Integer status);

    /**分页查询工单列表
     * @param dto
     * @return
     */
    PageResult pageQuery(WorkOrderPageQueryDTO dto);

    /**查询工单详情
     * @param id
     * @return
     */
    WorkOrderDetailVO getDetail(Long id);
}
