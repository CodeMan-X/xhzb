package com.xhzb.nursing.service.impl;

import java.util.List;

import com.xhzb.common.utils.DateUtils;
import com.xhzb.common.utils.bean.BeanUtils;
import com.xhzb.nursing.domain.NursingProjectPlan;
import com.xhzb.nursing.domain.dto.NursingPlanDto;
import com.xhzb.nursing.domain.dto.NursingProjectPlanDto;
import com.xhzb.nursing.domain.vo.NursingPlanVo;
import com.xhzb.nursing.mapper.NursingProjectPlanMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.NursingPlanMapper;
import com.xhzb.nursing.domain.NursingPlan;
import com.xhzb.nursing.service.INursingPlanService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 护理计划Service业务层处理
 *
 * @author ruoyi
 * @date 2026-06-25
 */
@Service
public class NursingPlanServiceImpl implements INursingPlanService
{
    @Autowired
    private NursingPlanMapper nursingPlanMapper;
    @Autowired
    private NursingProjectPlanMapper nursingProjectPlanMapper;

    /**
     * 查询护理计划
     *
     * @param id 护理计划主键
     * @return 护理计划
     */
    @Override
    public NursingPlan selectNursingPlanById(Long id)
    {
        return nursingPlanMapper.selectNursingPlanById(id);
    }

    /**
     * 根据id查询护理计划（含关联项目列表）
     *
     * @param id 护理计划主键
     * @return 护理计划视图对象
     */
    @Override
    public NursingPlanVo selectNursingPlanWithProjectPlans(Long id)
    {
        // 查询护理计划
        NursingPlan plan = nursingPlanMapper.selectNursingPlanById(id);
        if (plan == null)
        {
            return null;
        }
        // 属性拷贝到VO
        NursingPlanVo vo = new NursingPlanVo();
        BeanUtils.copyProperties(plan, vo);
        // 查询关联的护理项目列表
        NursingProjectPlan queryParam = new NursingProjectPlan();
        queryParam.setPlanId(id);
        List<NursingProjectPlan> projectPlans = nursingProjectPlanMapper.selectNursingProjectPlanList(queryParam);
        vo.setProjectPlans(projectPlans);
        return vo;
    }

    /**
     * 查询护理计划列表
     *
     * @param nursingPlan 护理计划
     * @return 护理计划
     */
    @Override
    public List<NursingPlan> selectNursingPlanList(NursingPlan nursingPlan)
    {
        return nursingPlanMapper.selectNursingPlanList(nursingPlan);
    }

    /**
     * 新增护理计划
     *
     * @param nursingPlan 护理计划
     * @return 结果
     */
    @Override
    public int insertNursingPlan(NursingPlan nursingPlan)
    {
        nursingPlan.setCreateTime(DateUtils.getNowDate());
        return nursingPlanMapper.insertNursingPlan(nursingPlan);
    }

    /**
     * 修改护理计划
     *
     * @param nursingPlan 护理计划
     * @return 结果
     */
    @Override
    public int updateNursingPlan(NursingPlan nursingPlan)
    {
        nursingPlan.setUpdateTime(DateUtils.getNowDate());
        return nursingPlanMapper.updateNursingPlan(nursingPlan);
    }

    /**
     * 修改护理计划（含关联项目列表）
     * 如果关联项目列表不为空，先删除旧关联数据再插入新数据
     *
     * @param dto 护理计划DTO
     * @return 结果
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public int updateNursingPlan(NursingPlanDto dto)
    {
        // 属性拷贝到新对象并修改护理计划
        NursingPlan nursingPlan = new NursingPlan();
        BeanUtils.copyProperties(dto, nursingPlan);
        nursingPlan.setUpdateTime(DateUtils.getNowDate());
        nursingPlanMapper.updateNursingPlan(nursingPlan);

        // 判断关联项目列表是否为空
        if (dto.getProjectPlans() != null && !dto.getProjectPlans().isEmpty())
        {
            // 根据护理计划id删除旧的中间表数据
            nursingProjectPlanMapper.deleteNursingProjectPlanByPlanId(dto.getId());
            // 设置关联数据并批量插入
            List<NursingProjectPlanDto> projectPlans = dto.getProjectPlans();
            projectPlans.forEach(item -> {
                item.setPlanId(dto.getId());
                item.setCreateTime(DateUtils.getNowDate());
            });
            nursingProjectPlanMapper.batchInsert(projectPlans);
        }
        return 1;
    }

    /**
     * 批量删除护理计划（同时删除关联的中间表数据）
     *
     * @param ids 需要删除的护理计划主键
     * @return 结果
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public int deleteNursingPlanByIds(Long[] ids)
    {
        // 先根据每个护理计划id删除中间表关联数据
        for (Long planId : ids)
        {
            nursingProjectPlanMapper.deleteNursingProjectPlanByPlanId(planId);
        }
        return nursingPlanMapper.deleteNursingPlanByIds(ids);
    }

    /**
     * 删除护理计划信息（同时删除关联的中间表数据）
     *
     * @param id 护理计划主键
     * @return 结果
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public int deleteNursingPlanById(Long id)
    {
        // 先根据护理计划id删除中间表关联数据
        nursingProjectPlanMapper.deleteNursingProjectPlanByPlanId(id);
        return nursingPlanMapper.deleteNursingPlanById(id);
    }

    /**
     * 新增护理计划
     *
     * @param dto 护理计划
     * @return 结果
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public int insertNursingPlan(NursingPlanDto dto)
    {
        // 保存护理计划
        NursingPlan nursingPlan = new NursingPlan();
        BeanUtils.copyProperties(dto, nursingPlan);
        nursingPlan.setCreateTime(DateUtils.getNowDate());
        nursingPlanMapper.insertNursingPlan(nursingPlan);

        // 保存护理项目计划中间关系数据
        if (dto.getProjectPlans() != null && !dto.getProjectPlans().isEmpty())
        {
            dto.getProjectPlans().forEach(projectPlan -> {
                projectPlan.setPlanId(nursingPlan.getId());
                projectPlan.setCreateTime(DateUtils.getNowDate());
            });
            // 批量保存
            return nursingProjectPlanMapper.batchInsert(dto.getProjectPlans());
        }
        return 1;
    }
}
