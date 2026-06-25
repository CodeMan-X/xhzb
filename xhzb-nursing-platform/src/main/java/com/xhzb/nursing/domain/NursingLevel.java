package com.xhzb.nursing.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.xhzb.common.annotation.Excel;
import com.xhzb.common.core.domain.BaseEntity;

/**
 * 护理等级对象 nursing_level
 * 
 * @author ruoyi
 * @date 2026-06-25
 */
public class NursingLevel extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 编号 */
    private Long id;

    /** 排序号 */
    private Integer sortNo;

    /** 护理等级名称 */
    @Excel(name = "护理等级名称")
    private String levelName;

    /** 计划id */
    @Excel(name = "计划id")
    private Long planId;

    /** 护理费用 */
    @Excel(name = "护理费用")
    private BigDecimal price;

    /** 等级说明 */
    @Excel(name = "等级说明")
    private String nursingLevelRequirement;

    /** 状态 */
    @Excel(name = "状态")
    private Integer status;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setSortNo(Integer sortNo) 
    {
        this.sortNo = sortNo;
    }

    public Integer getSortNo() 
    {
        return sortNo;
    }

    public void setLevelName(String levelName) 
    {
        this.levelName = levelName;
    }

    public String getLevelName() 
    {
        return levelName;
    }

    public void setPlanId(Long planId) 
    {
        this.planId = planId;
    }

    public Long getPlanId() 
    {
        return planId;
    }

    public void setPrice(BigDecimal price) 
    {
        this.price = price;
    }

    public BigDecimal getPrice() 
    {
        return price;
    }

    public void setNursingLevelRequirement(String nursingLevelRequirement) 
    {
        this.nursingLevelRequirement = nursingLevelRequirement;
    }

    public String getNursingLevelRequirement() 
    {
        return nursingLevelRequirement;
    }

    public void setStatus(Integer status) 
    {
        this.status = status;
    }

    public Integer getStatus() 
    {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("sortNo", getSortNo())
            .append("levelName", getLevelName())
            .append("planId", getPlanId())
            .append("price", getPrice())
            .append("nursingLevelRequirement", getNursingLevelRequirement())
            .append("status", getStatus())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .append("createBy", getCreateBy())
            .append("updateBy", getUpdateBy())
            .append("remark", getRemark())
            .toString();
    }
}
