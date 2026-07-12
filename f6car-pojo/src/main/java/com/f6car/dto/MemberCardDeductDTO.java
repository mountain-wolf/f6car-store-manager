package com.f6car.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 会员卡扣卡/扣款请求参数
 * <p>
 * 扣卡时除了扣减数量或金额外，还需要填写消费记录信息：
 * 消费日期、消费用户、记录人、备注。
 * </p>
 */
@Data
@Schema(description = "会员卡扣卡/扣款请求参数")
public class MemberCardDeductDTO {

    /** 计次卡/年卡：扣除数量；储值卡可不传 */
    @Min(value = 1, message = "扣除数量至少为1")
    @Schema(description = "扣除数量（计次卡/年卡必填）")
    private Integer times;

    /** 储值卡：扣款金额；计次卡/年卡可不传 */
    @Min(value = 0, message = "扣款金额不能为负数")
    @Schema(description = "扣款金额（储值卡必填）")
    private BigDecimal amount;

    /** 消费日期 */
    @NotNull(message = "消费日期不能为空")
    @Schema(description = "消费日期")
    private LocalDate consumptionDate;

    /** 消费用户姓名 */
    @NotBlank(message = "消费用户不能为空")
    @Schema(description = "消费用户姓名")
    private String consumerName;

    /** 记录人 */
    @NotBlank(message = "记录人不能为空")
    @Schema(description = "记录人")
    private String recorder;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;
}
