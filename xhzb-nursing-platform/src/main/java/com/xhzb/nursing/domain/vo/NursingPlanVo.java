package com.xhzb.nursing.domain.vo;

import com.xhzb.nursing.domain.NursingProjectPlan;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 护理计划视图对象（含关联项目列表）
 *
 * @author ruoyi
 * @date 2026-06-25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NursingPlanVo {

    /** 编号 */
    private Long id;

    /** 排序号 */
    private Integer sortNo;

    /** 名称 */
    private String planName;

    /** 状态 0禁用 1启用 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 创建者 */
    private String createBy;

    /** 更新者 */
    private String updateBy;

    /** 备注 */
    private String remark;

    /** 护理计划关联项目列表 */
    private List<NursingProjectPlan> projectPlans;
}
