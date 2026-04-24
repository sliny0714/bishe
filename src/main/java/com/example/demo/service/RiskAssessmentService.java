package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.common.Result;
import com.example.demo.entity.RiskAssessment;

public interface RiskAssessmentService extends IService<RiskAssessment> {
    Result assessByAI(Long supplierId); // AI风险评估
    Result getAssessmentList(String keyword, String level, Integer pageNum, Integer pageSize); // 查询评估记录（支持：搜索名称 + 筛选等级 + 分页）
}