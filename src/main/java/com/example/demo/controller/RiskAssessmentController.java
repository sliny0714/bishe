package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.service.RiskAssessmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/risk")
public class RiskAssessmentController {

    @Autowired
    private RiskAssessmentService riskAssessmentService;

    // AI 风险评估（核心接口）
    @GetMapping("/assess")
    public Result assess(@RequestParam Long supplierId) {
        return riskAssessmentService.assessByAI(supplierId);
    }
    // 查询评估记录（支持：搜索名称 + 筛选等级）
    // 分页查询
    @GetMapping("/list")
    public Result list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String level,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return riskAssessmentService.getAssessmentList(keyword, level, pageNum, pageSize);
    }
}