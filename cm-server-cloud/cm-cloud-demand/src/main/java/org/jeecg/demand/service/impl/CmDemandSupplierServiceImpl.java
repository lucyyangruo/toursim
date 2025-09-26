package org.jeecg.demand.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.demand.entity.CmDemandDemand;
import org.jeecg.demand.entity.CmDemandSupplier;
import org.jeecg.demand.mapper.CmDemandSupplierMapper;
import org.jeecg.demand.service.ICmDemandSupplierService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 供应
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Service
public class CmDemandSupplierServiceImpl extends ServiceImpl<CmDemandSupplierMapper, CmDemandSupplier> implements ICmDemandSupplierService {

    /**
     * 供应列表
     */
    @Override
    public Result<IPage<CmDemandSupplier>> selectList(CmDemandSupplier cmDemandSupplier, Integer pageNo, Integer pageSize) {
        // LambdaQueryWrapper<CmDemandSupplier> queryWrapper = new LambdaQueryWrapper<>();
        // if (StrUtil.isNotBlank(cmDemandSupplier.getSupplierName())) {
        //     queryWrapper.like(CmDemandSupplier::getSupplierName, cmDemandSupplier.getSupplierName());
        // }
        Page<CmDemandSupplier> page = new Page<>(pageNo, pageSize);
        IPage<CmDemandSupplier> pageList = this.baseMapper.page(page, cmDemandSupplier);
        return Result.OK(pageList);
    }

    /**
     * 申请供应
     */
    @Override
    public Result<String> appApply(CmDemandSupplier cmDemandSupplier) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        cmDemandSupplier.setApplicant(user.getId());
        cmDemandSupplier.setListedFlag("1");    // 待确认
        cmDemandSupplier.setDelFlag(CommonConstant.DEL_FLAG_0);
        save(cmDemandSupplier);
        return Result.ok("添加成功");
    }

    @Override
    public Map<String, Object> isApply(String id) {
        Map<String, Object> result = new HashMap<>();
        // todo userId
        String userId = ((LoginUser) SecurityUtils.getSubject().getPrincipal()).getId();
        LambdaQueryWrapper<CmDemandSupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CmDemandSupplier::getApplicant, userId);
        wrapper.eq(CmDemandSupplier::getDemandId, id);
        long count = this.count(wrapper);
        if (count > 0) {
            result.put("isApply", true);
            result.put("msg", "您已申请过供应，请勿重复申请");
        } else {
            result.put("isApply", false);
            result.put("msg", "未申请");
        }
        return result;
    }

    /**
     * 确认中选列表
     */
    @Override
    public Result<IPage<CmDemandSupplier>> selectedList(CmDemandSupplier cmDemandSupplier, Integer pageNo, Integer pageSize) {
        Page<CmDemandSupplier> page = new Page<>(pageNo, pageSize);
        IPage<CmDemandSupplier> result = baseMapper.selectedList(cmDemandSupplier, page);
        return Result.ok(result);
    }

    /**
     * 合同-供应列表
     */
    /*@Override
    public Result<CmDemandSupplier> querySupplierList(String demandId) {
        if (StringUtils.isBlank(demandId)) {

        }
        return Result.ok();
    }*/

}
