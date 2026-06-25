package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.NursingLevel;
import com.xhzb.nursing.domain.vo.NursingLevelVo;

/**
 * 护理等级Service接口
 *
 * @author ruoyi
 * @date 2026-06-25
 */
public interface INursingLevelService
{
    /**
     * 查询护理等级
     *
     * @param id 护理等级主键
     * @return 护理等级
     */
    public NursingLevel selectNursingLevelById(Long id);

    /**
     * 查询护理等级列表
     *
     * @param nursingLevel 护理等级
     * @return 护理等级集合
     */
    public List<NursingLevel> selectNursingLevelList(NursingLevel nursingLevel);

    /**
     * 根据id查询护理等级（含联表计划名称）
     *
     * @param id 护理等级主键
     * @return 护理等级视图对象
     */
    public NursingLevelVo selectNursingLevelWithPlanName(Long id);

    /**
     * 查询护理等级列表（含联表计划名称）
     *
     * @param nursingLevel 护理等级
     * @return 护理等级视图对象集合
     */
    public List<NursingLevelVo> selectNursingLevelListWithPlanName(NursingLevel nursingLevel);

    /**
     * 新增护理等级
     * 
     * @param nursingLevel 护理等级
     * @return 结果
     */
    public int insertNursingLevel(NursingLevel nursingLevel);

    /**
     * 修改护理等级
     * 
     * @param nursingLevel 护理等级
     * @return 结果
     */
    public int updateNursingLevel(NursingLevel nursingLevel);

    /**
     * 批量删除护理等级
     * 
     * @param ids 需要删除的护理等级主键集合
     * @return 结果
     */
    public int deleteNursingLevelByIds(Long[] ids);

    /**
     * 删除护理等级信息
     * 
     * @param id 护理等级主键
     * @return 结果
     */
    public int deleteNursingLevelById(Long id);
}
