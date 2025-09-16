package org.jeecg.demand.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.demand.entity.CmDemandActivity;
import org.jeecg.demand.mapper.CmDemandActivityMapper;
import org.jeecg.demand.service.ICmDemandActivityService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 活动
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Service
public class CmDemandActivityServiceImpl extends ServiceImpl<CmDemandActivityMapper, CmDemandActivity> implements ICmDemandActivityService {

    /**
     * 活动列表
     */
    @Override
    public Result<IPage<CmDemandActivity>> selectList(CmDemandActivity cmDemandActivity, Integer pageNo, Integer pageSize) {
        LambdaQueryWrapper<CmDemandActivity> queryWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(cmDemandActivity.getActivityTitle())) {
            queryWrapper.like(CmDemandActivity::getActivityTitle, cmDemandActivity.getActivityTitle());
        }
        Page<CmDemandActivity> page = new Page<CmDemandActivity>(pageNo, pageSize);
        IPage<CmDemandActivity> pageList = page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * app活动列表
     */
    @Override
    public List<CmDemandActivity> appActivityList() {
        return this.baseMapper.appActivityList();
    }
}
