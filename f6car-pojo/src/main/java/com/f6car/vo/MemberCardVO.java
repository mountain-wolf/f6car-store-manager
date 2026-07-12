package com.f6car.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 查卡列表 / 详情 VO
 * available 字段由后端动态计算，前端用于区分"可用"/"已用完"状态
 */
@Data
public class MemberCardVO {
    private Long id;
    /** 卡名称 */
    private String cardName;
    /** 卡类型 1计次卡 2年卡 3储值卡 */
    private Integer cardType;
    /** 车主姓名 */
    private String ownerName;
    /** 手机号 */
    private String phone;
    /** 车牌号 */
    private String plateNumber;
    /** 计次卡总次数 */
    private Integer totalTimes;
    /** 计次卡已用次数 */
    private Integer usedTimes;
    /** 计次卡剩余次数（totalTimes - usedTimes，仅计次卡有效） */
    private Integer remainTimes;
    /** 年卡有效期截止日 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate expireDate;
    /** 储值卡余额 */
    private BigDecimal balance;
    /** 备注 */
    private String remark;
    /** 开卡日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
    /**
     * 是否可用：
     *   计次卡：remainTimes > 0
     *   年卡：expireDate >= today
     *   储值卡：balance > 0
     */
    private Boolean available;
}
