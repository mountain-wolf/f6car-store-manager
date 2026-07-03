package com.f6car.controller.admin;

import com.f6car.constant.MessageConstant;
import com.f6car.dto.MemberCardDTO;
import com.f6car.dto.MemberCardPageQueryDTO;
import com.f6car.result.PageResult;
import com.f6car.result.Result;
import com.f6car.service.MemberCardService;
import com.f6car.vo.MemberCardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/checkCard")
@Slf4j
@Tag(name = "查卡相关接口")
public class CheckCardController {

    @Autowired
    private MemberCardService memberCardService;

    @GetMapping("/page")
    @Operation(summary = "分页查询会员卡")
    public Result<PageResult> page(MemberCardPageQueryDTO dto) {
        return Result.success(memberCardService.pageQuery(dto));
    }

    @PostMapping
    @Operation(summary = "开卡")
    public Result<Long> create(@RequestBody MemberCardDTO dto) {
        return Result.success(memberCardService.createCard(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "编辑卡")
    public Result<Void> update(@PathVariable Long id, @RequestBody MemberCardDTO dto) {
        memberCardService.updateCard(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除卡")
    public Result<Void> delete(@PathVariable Long id) {
        memberCardService.deleteCard(id);
        return Result.success();
    }

    @PutMapping("/deduct/{id}")
    @Operation(summary = "计次卡扣次")
    public Result<Void> deductTimes(@PathVariable Long id,
                                    @RequestParam(defaultValue = "1") int times) {
        memberCardService.deductTimes(id, times);
        return Result.success();
    }

    @PutMapping("/deductBalance/{id}")
    @Operation(summary = "储值卡扣款")
    public Result<Void> deductBalance(@PathVariable Long id,
                                      @RequestParam BigDecimal amount) {
        int rows = memberCardService.deductBalance(id, amount);
        if (rows == 0) {
            return Result.error(MessageConstant.MEMBER_CARD_BALANCE_NOT_ENOUGH);
        }
        return Result.success();
    }

    @PutMapping("/recharge/{id}")
    @Operation(summary = "储值卡充値")
    public Result<Void> recharge(@PathVariable Long id,
                                 @RequestParam BigDecimal amount) {
        memberCardService.recharge(id, amount);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询会员卡详情")
    public Result<MemberCardVO> getById(@PathVariable Long id) {
        return Result.success(memberCardService.getById(id));
    }
}
