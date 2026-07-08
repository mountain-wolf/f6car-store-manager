package com.f6car.controller.admin;

import com.f6car.dto.WorkOrderPageQueryDTO;
import com.f6car.dto.WorkOrderSubmitDTO;
import com.f6car.result.PageResult;
import com.f6car.result.Result;
import com.f6car.service.WorkService;
import com.f6car.vo.WorkOrderDetailVO;
import com.f6car.vo.WorkOrderSubmitVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 工单管理
 */
@RestController
@RequestMapping("/workOrder")
@Slf4j
@Tag(name = "工单相关接口")
public class WorkController {

    @Autowired
    private WorkService workService;

    @PostMapping("/submit")
    @Operation(summary = "接车开单")
    public Result<WorkOrderSubmitVO> submit(@Valid @RequestBody WorkOrderSubmitDTO dto) {
        log.info("接车开单：{}", dto);
        WorkOrderSubmitVO vo = workService.submit(dto);
        return Result.success(vo);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询工单列表")
    public Result<PageResult> page(@Valid WorkOrderPageQueryDTO dto) {
        log.info("分页查询工单：{}", dto);
        PageResult result = workService.pageQuery(dto);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询工单详情")
    public Result<WorkOrderDetailVO> detail(@PathVariable Long id) {
        log.info("查询工单详情：id={}", id);
        WorkOrderDetailVO vo = workService.getDetail(id);
        return Result.success(vo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改工单")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody WorkOrderSubmitDTO dto) {
        log.info("修改工单：id={}，数据={}", id, dto);
        workService.update(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除工单")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("删除工单：id={}", id);
        workService.delete(id);
        return Result.success();
    }

    @PutMapping("/status")
    @Operation(summary = "修改收款状态")
    public Result<Void> updateStatus(@RequestParam String orderNo, @RequestParam Integer status) {
        log.info("修改收款状态：orderNo={}，status={}", orderNo, status);
        workService.updatePayStatus(orderNo, status);
        return Result.success();
    }
}
