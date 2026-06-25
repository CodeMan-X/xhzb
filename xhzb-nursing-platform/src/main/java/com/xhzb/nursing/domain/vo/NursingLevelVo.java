package com.xhzb.nursing.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 护理等级视图对象（含关联计划名称）
 *
 * @author ruoyi
 * @date 2026-06-25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NursingLevelVo {

    /** 编号 */
    private Long id;

    /** 排序号 */
    private Integer sortNo;

    /** 护理等级名称 */
    private String levelName;

    /** 护理计划名称（联表查询 nursing_plan.plan_name） */
    private String planName;

    /** 护理费用 */
    private BigDecimal price;

    /** 等级说明 */
    private String nursingLevelRequirement;

    /** 状态 */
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
}
