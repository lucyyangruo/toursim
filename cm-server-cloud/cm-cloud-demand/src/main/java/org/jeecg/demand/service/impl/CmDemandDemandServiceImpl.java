package org.jeecg.demand.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.config.mqtoken.UserTokenContext;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.TokenUtils;
import org.jeecg.demand.entity.CmDemandActivity;
import org.jeecg.demand.entity.CmDemandDemand;
import org.jeecg.demand.entity.CmDemandSupplyMarket;
import org.jeecg.demand.mapper.CmDemandActivityMapper;
import org.jeecg.demand.mapper.CmDemandDemandMapper;
import org.jeecg.demand.params.CmDemandDemandParam;
import org.jeecg.demand.service.ICmDemandDemandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Description: 需求
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Service
public class CmDemandDemandServiceImpl extends ServiceImpl<CmDemandDemandMapper, CmDemandDemand> implements ICmDemandDemandService {

    @Resource
    private CmDemandActivityMapper activityMapper;

    /**
     * 审批
     */
    @Override
    public Result<String> approval(CmDemandDemand cmDemandDemand) {
        cmDemandDemand.setDemandState("1"); // 需求状态：招募中
        this.updateById(cmDemandDemand);
        return Result.ok("审批成功");
    }

    /**
     * 需求列表
     */
    @Override
    public Result<IPage<CmDemandDemandParam>> selectList(CmDemandDemand cmDemandDemand, Integer pageNo, Integer pageSize) {
//        LambdaQueryWrapper<CmDemandDemand> queryWrapper = new LambdaQueryWrapper<>();
//        if (StrUtil.isNotBlank(cmDemandDemand.getDemandTitle())) {
//            queryWrapper.like(CmDemandDemand::getDemandTitle, cmDemandDemand.getDemandTitle());
//        }
        Page<CmDemandDemand> page = new Page<>(pageNo, pageSize);
        IPage<CmDemandDemandParam> pageList = this.baseMapper.getList(page, cmDemandDemand);
        return Result.OK(pageList);
    }

    /**
     * 活动列表
     */
    @Override
    public Result<List<CmDemandActivity>> getActivityList() {
        return Result.ok(activityMapper.appActivityList());
    }

    /**
     * app获取需求列表
     */
    @Override
    public IPage<CmDemandDemand> appGetDemandList(CmDemandDemand cmDemandDemand, Integer pageNo, Integer pageSize) {
        UserTokenContext.setToken(TokenUtils.getTemporaryToken());
        Page<CmDemandSupplyMarket> page = new Page<>(pageNo, pageSize);
        return this.baseMapper.appGetDemandList(page, cmDemandDemand);
    }
}
