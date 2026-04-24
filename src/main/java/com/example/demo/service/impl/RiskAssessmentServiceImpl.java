package com.example.demo.service.impl;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.Result;
import com.example.demo.entity.RiskAssessment;
import com.example.demo.entity.Supplier;
import com.example.demo.mapper.RiskAssessmentMapper;
import com.example.demo.service.RiskAssessmentService;
import com.example.demo.service.RiskAlertService;
import com.example.demo.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class RiskAssessmentServiceImpl extends ServiceImpl<RiskAssessmentMapper, RiskAssessment> implements RiskAssessmentService {

    @Value("${ai.tongyi.api-key}")
    private String apiKey;

    @Value("${ai.tongyi.model}")
    private String model;

    private Generation generation;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private RiskAlertService riskAlertService;

    public RiskAssessmentServiceImpl() {
        try {
            System.out.println("🔧 初始化 Generation 对象");
            this.generation = new Generation();
            System.out.println("✅ Generation 对象初始化成功");
        } catch (Exception e) {
            System.err.println("❌ Generation 对象初始化失败：" + e.getMessage());
            e.printStackTrace();
            this.generation = null;
        }
    }

    @Override
    public Result assessByAI(Long supplierId) {
        try {
            System.out.println("=== 开始风险评估，supplierId: " + supplierId);
            Supplier supplier = supplierService.getById(supplierId);
            if (supplier == null) {
                System.out.println("❌ 供应商不存在");
                return Result.fail("供应商不存在");
            }

            String prompt = buildPrompt(supplier);
            String aiResult = callTongyi(prompt);

            int score = parseScore(aiResult);
            String level = getLevel(score);
            String summary = parseSummary(aiResult);

            RiskAssessment assessment = new RiskAssessment();
            assessment.setSupplierId(supplierId);
            assessment.setScore(score);
            assessment.setLevel(level);
            assessment.setSummary(summary);
            assessment.setDetailJson(String.format("{\"result\":\"%s\",\"score\":%d,\"level\":\"%s\",\"summary\":\"%s\"}", aiResult, score, level, summary));
            assessment.setAssessTime(LocalDateTime.now());
            save(assessment);

            riskAlertService.createAutoAlert(supplierId, supplier.getName(), level);
            System.out.println("✅ 评估 & 预警创建完成");

            return Result.success("AI评估完成", assessment);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("风险评估失败：" + e.getMessage());
        }
    }

    // 构建提示词
    private String buildPrompt(Supplier s) {
        try {
            String qualificationFileStatus = s.getQualificationFile() != null && !s.getQualificationFile().isEmpty() ? "已上传" : "未上传";
            String registeredCapital = s.getRegisteredCapital() != null ? s.getRegisteredCapital().toString() : "未知";
            String establishDate = s.getEstablishDate() != null ? s.getEstablishDate().toString() : "未知";
            String industry = s.getIndustry() != null ? s.getIndustry() : "未知";
            String externalNews = s.getExternalNews() != null ? s.getExternalNews() : "无";
            String financialSnapshot = s.getFinancialSnapshot() != null ? s.getFinancialSnapshot() : "无";

            return "你是专业的小微企业供应商风险评估师，客观公正评分，0-100分，分数越高风险越低。\n"
                    + "评估原则：\n"
                    + "1. 小微企业注册资本普遍不高，不苛责；\n"
                    + "2. 新成立企业适当扣分，不直接判高风险；\n"
                    + "3. 资质缺失是风险点，但不直接判定高风险；\n"
                    + "4. 无负面舆情、有基本信息即可获得中等以上分数；\n"
                    + "5. 分数必须合理分布，避免全部低分。\n"
                    + "等级标准：80-100=低，60-79=中，0-59=高\n\n"
                    + "供应商信息：\n"
                    + "名称：" + s.getName() + "\n"
                    + "注册资本：" + registeredCapital + "\n"
                    + "成立日期：" + establishDate + "\n"
                    + "行业：" + industry + "\n"
                    + "舆情：" + externalNews + "\n"
                    + "财务：" + financialSnapshot + "\n"
                    + "资质：" + qualificationFileStatus + "\n\n"
                    + "只返回格式，不要多余内容：分数|风险等级|评估摘要（30字内）";
        } catch (Exception e) {
            return "你是专业的小微企业供应商风险评估师，0-100分，分数越高风险越低，客观评分。\n返回格式：分数|风险等级|评估摘要";
        }
    }

    private String callTongyi(String prompt) {
        try {
            if (generation == null) {
                return "60|中|AI服务暂不可用";
            }

            Message userMsg = Message.builder()
                    .role(Role.USER.getValue())
                    .content(prompt)
                    .build();

            GenerationParam param = GenerationParam.builder()
                    .apiKey(apiKey)
                    .model(model)
                    .messages(Collections.singletonList(userMsg))
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .build();

            GenerationResult result = generation.call(param);
            return result.getOutput().getChoices().get(0).getMessage().getContent();
        } catch (Exception e) {
            e.printStackTrace();
            return "60|中|AI调用异常";
        }
    }

    private int parseScore(String aiResult) {
        try {
            return Integer.parseInt(aiResult.split("\\|")[0].trim());
        } catch (Exception e) {
            return 60;
        }
    }

    
    private String getLevel(int score) {
        if (score >= 80) return "低";
        if (score >= 60) return "中";
        return "高";
    }

    private String parseSummary(String aiResult) {
        try {
            return aiResult.split("\\|")[2].trim();
        } catch (Exception e) {
            return "系统自动评估";
        }
    }

    @Override
    public Result getAssessmentList(String keyword, String level, Integer pageNum, Integer pageSize) {
        List<Supplier> supplierList = supplierService.list(
            new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getAuditStatus, 1)
        );

        supplierList = supplierList.stream()
            .filter(s -> s.getQualificationFile() != null && !s.getQualificationFile().trim().isEmpty())
            .toList();

        List<RiskAssessment> allAssess = this.list(
            new LambdaQueryWrapper<RiskAssessment>()
                .orderByDesc(RiskAssessment::getAssessTime)
        );

        List<RiskAssessment> resultList = new ArrayList<>();
        for (Supplier supplier : supplierList) {
            Long supplierId = supplier.getId();
            RiskAssessment latest = allAssess.stream()
                    .filter(a -> a.getSupplierId().equals(supplierId))
                    .findFirst()
                    .orElse(null);

            if (latest == null) {
                latest = new RiskAssessment();
                latest.setSupplierId(supplierId);
                latest.setSupplierName(supplier.getName());
                latest.setLevel("未评估");
                latest.setScore(null);
                latest.setSummary("暂无评估记录");
                latest.setAssessTime(null);
            } else {
                latest.setSupplierName(supplier.getName());
            }
            resultList.add(latest);
        }

        if (keyword != null && !keyword.isBlank()) {
            resultList = resultList.stream().filter(item -> item.getSupplierName().contains(keyword)).toList();
        }
        if (level != null && !level.isBlank()) {
            resultList = resultList.stream().filter(item -> level.equals(item.getLevel())).toList();
        }

        int total = resultList.size();
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        List<RiskAssessment> pageRecords = start >= total ? new ArrayList<>() : resultList.subList(start, end);

        Map<String, Object> page = new HashMap<>();
        page.put("records", pageRecords);
        page.put("total", total);
        page.put("pageNum", pageNum);
        page.put("pageSize", pageSize);

        return Result.success(page);
    }
}