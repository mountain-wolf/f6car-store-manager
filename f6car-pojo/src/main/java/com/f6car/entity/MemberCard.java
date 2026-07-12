package com.f6car.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberCard {

    /** 卡类型：1计次卡 2年卡 3储值卡 */
    public static final Integer TYPE_COUNT  = 1;
    public static final Integer TYPE_YEAR   = 2;
    public static final Integer TYPE_STORED = 3;

    private Long id;
    /** 所属门店 ID */
    private Long shopId;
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
    /** 年卡有效期截止日 */
    private LocalDate expireDate;
    /** 储值卡余额 */
    private BigDecimal balance;
    /** 备注 */
    private String remark;
    /** 逻辑删除 0正常 1已删除 */
    private Integer isdeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
