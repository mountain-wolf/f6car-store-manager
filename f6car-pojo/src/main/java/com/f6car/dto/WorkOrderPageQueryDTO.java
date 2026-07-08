package com.f6car.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

/**
 * 工单分页查询参数
 */
@Data
public class WorkOrderPageQueryDTO {
    /** 页码，默认第1页 */
    @Min(value = 1, message = "页码必须大于0")
    private int page = 1;
    /** 每页条数，默认10 */
    @Min(value = 1, message = "每页条数必须大于0")
    @Max(value = 100, message = "每页条数不能超过100")
    private int pageSize = 10;
    /** 关键词：车牌/姓名/手机号/VIN 模糊搜索 */
    private String keyword;
    /** 收款状态筛选：1未收款 2挂账 3已收款，null=全部 */
    private Integer status;
}
