package com.f6car.dto;

import lombok.Data;

/**
 * 查卡分页查询参数
 */
@Data
public class MemberCardPageQueryDTO {
    /** 手机号或车牌号（模糊搜索） */
    private String keyword;
    /** 卡类型 null=全部 1计次卡 2年卡 3储值卡 */
    private Integer cardType;
    /** 仅看可用（计次卡剩余>0 / 年卡未过期 / 储值卡余额>0） */
    private Boolean onlyAvailable;
    /** 页码 */
    private int page = 1;
    /** 每页条数 */
    private int pageSize = 20;
}
