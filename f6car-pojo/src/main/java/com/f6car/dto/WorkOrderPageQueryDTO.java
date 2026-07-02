package com.f6car.dto;

import lombok.Data;

/**
 * 工单分页查询参数
 */
@Data
public class WorkOrderPageQueryDTO {
    /** 页码，默认第1页 */
    private int page = 1;
    /** 每页条数，默认10 */
    private int pageSize = 10;
    /** 关键词：车牌/姓名/手机号/VIN 模糊搜索 */
    private String keyword;
    /** 收款状态筛选：1未收款 2挂账 3已收款，null=全部 */
    private Integer status;
}
