package com.f6car.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会员卡消费记录
 * <p>
 * 记录会员卡的每次扣卡/扣款流水，包括消费日期、消费用户、消费数量/金额、记录人等信息。
 * 支持计次卡、年卡和储值卡三种类型。
 * </p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberCardConsumptionRecord {

    /** 主键 */
    private Long id;

    /** 会员卡 ID */
    private Long memberCardId;

    /** 卡类型：1计次卡 2年卡 3储值卡 */
    private Integer cardType;

    /** 消费日期 */
    private LocalDate consumptionDate;

    /** 消费用户姓名（哪个用户消费的） */
    private String consumerName;

    /** 消费数量（计次卡/年卡使用） */
    private Integer quantity;

    /** 消费金额（储值卡使用） */
    private BigDecimal amount;

    /** 记录人 */
    private String recorder;

    /** 备注 */
    private String remark;

    /** 逻辑删除 0正常 1已删除 */
    private Integer isdeleted;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
