package com.f6car.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 开卡 / 编辑卡 DTO
 */
@Data
public class MemberCardDTO {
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
    /** 年卡有效期截止日 */
    private LocalDate expireDate;
    /** 储值卡初始余额 */
    private BigDecimal balance;
    /** 备注 */
    private String remark;
}
