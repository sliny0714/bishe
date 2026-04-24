package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@TableName("t_supplier")
public class Supplier {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;                    // 供应商名称
    private String creditCode;              // 统一社会信用代码
    private String legalRep;                // 法定代表人
    private String industry;                // 所属行业
    private String contactPerson;           // 联系人
    private String contactPhone;            // 联系电话
    private String address;                 // 公司地址
    private String businessScope;           // 经营范围
    private BigDecimal registeredCapital;    // 注册资本
    private Date establishDate;             // 成立日期
    private String externalNews;            // 外部舆情
    private String financialSnapshot;       // 财务数据
    private Integer auditStatus;            // 0待审核 1通过 2驳回
    private Date createTime;                // 创建时间
    private Date updateTime;                // 更新时间
    private Long userId;                    // 提交用户ID
    private String qualificationFile;       // 资质文件路径（多个用逗号分隔）
    private String auditRemark;             // 审核理由（通过/驳回）
    private Long auditUserId;               // 审核人ID（管理员）
    private Date auditTime;                 // 审核时间

    //支持多文件 
    @TableField(exist = false)
    private List<String> qualificationFileList;

    // 自动把逗号分隔字符串 → 列表
    public List<String> getQualificationFileList() {
        if (qualificationFile == null || qualificationFile.isEmpty()) {
            return Arrays.asList();
        }
        return Arrays.asList(qualificationFile.split(","));
    }
}