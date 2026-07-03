package com.f6car.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 接车开单 / 修改工单 返回结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderSubmitVO {
    /** 工单主键 */
    private Long id;
    /** 工单编号 */
    private String orderNo;
}
