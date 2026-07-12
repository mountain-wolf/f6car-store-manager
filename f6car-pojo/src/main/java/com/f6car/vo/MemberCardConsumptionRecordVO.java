package com.f6car.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会员卡消费记录 VO
 */
@Data
@Schema(description = "会员卡消费记录")
public class MemberCardConsumptionRecordVO {

    @Schema(description = "记录 ID")
    private Long id;

    @Schema(description = "会员卡 ID")
    private Long memberCardId;

    @Schema(description = "卡类型：1计次卡 2年卡 3储值卡")
    private Integer cardType;

    @Schema(description = "消费日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate consumptionDate;

    @Schema(description = "消费用户姓名")
    private String consumerName;

    @Schema(description = "消费数量（计次卡/年卡）")
    private Integer quantity;

    @Schema(description = "消费金额（储值卡）")
    private BigDecimal amount;

    @Schema(description = "记录人")
    private String recorder;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}
