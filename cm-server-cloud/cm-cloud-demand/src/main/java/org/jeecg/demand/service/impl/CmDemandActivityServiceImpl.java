package org.jeecg.demand.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.demand.entity.CmDemandActivity;
import org.jeecg.demand.entity.CmDemandDemand;
import org.jeecg.demand.mapper.CmDemandActivityMapper;
import org.jeecg.demand.mapper.CmDemandDemandMapper;
import org.jeecg.demand.mapper.CmDemandSupplierMapper;
import org.jeecg.demand.service.ICmDemandActivityService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Description: 活动
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Service
public class CmDemandActivityServiceImpl extends ServiceImpl<CmDemandActivityMapper, CmDemandActivity> implements ICmDemandActivityService {

    @Resource
    private CmDemandSupplierMapper supplierMapper;
    @Resource
    private CmDemandDemandMapper demandDemandMapper;


    /**
     * 活动列表
     */
    @Override
    public Result<IPage<CmDemandActivity>> selectList(CmDemandActivity cmDemandActivity, Integer pageNo, Integer pageSize) {
        // LambdaQueryWrapper<CmDemandActivity> queryWrapper = new LambdaQueryWrapper<>();
        // if (StrUtil.isNotBlank(cmDemandActivity.getActivityTitle())) {
        //     queryWrapper.like(CmDemandActivity::getActivityTitle, cmDemandActivity.getActivityTitle());
        // }
        Page<CmDemandActivity> page = new Page<>(pageNo, pageSize);
        IPage<CmDemandActivity> pageList = baseMapper.getPage(page, cmDemandActivity);
        return Result.OK(pageList);
    }

    /**
     * app活动列表
     */
    @Override
    public List<CmDemandActivity> appActivityList() {
        return this.baseMapper.appActivityList();
    }

    /**
     * 活动更新
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> update(CmDemandActivity cmDemandActivity) {
        String demandActivityId = cmDemandActivity.getId();
        LambdaQueryWrapper<CmDemandDemand> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CmDemandDemand::getActivityId, demandActivityId);
        List<CmDemandDemand> list = demandDemandMapper.selectList(wrapper);
        if (!list.isEmpty()) {
            return Result.error("活动已关联需求，无法修改");
        }
        this.updateById(cmDemandActivity);
        return Result.ok("修改成功");
    }

    /**
     * 删除活动
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> remove(String id) {
        LambdaQueryWrapper<CmDemandDemand> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CmDemandDemand::getActivityId, id);
        List<CmDemandDemand> list = demandDemandMapper.selectList(wrapper);
        if (!list.isEmpty()) {
            return Result.error("活动已关联需求，无法删除");
        }
        this.removeById(id);
        return Result.ok("删除成功");
    }

    /**
     * 批量删除
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<String> removeBatch(List<String> list) {
        LambdaQueryWrapper<CmDemandDemand> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(CmDemandDemand::getActivityId, list);
        List<CmDemandDemand> list1 = demandDemandMapper.selectList(wrapper);
        if (!list1.isEmpty()) {
            return Result.error("活动已关联需求，无法删除");
        }
        this.removeByIds(list);
        return Result.ok("删除成功");
    }
}
