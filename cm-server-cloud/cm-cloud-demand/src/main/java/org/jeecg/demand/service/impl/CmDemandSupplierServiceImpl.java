package org.jeecg.demand.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.demand.entity.CmDemandSupplier;
import org.jeecg.demand.mapper.CmDemandSupplierMapper;
import org.jeecg.demand.service.ICmDemandSupplierService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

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
        LambdaQueryWrapper<CmDemandSupplier> queryWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(cmDemandSupplier.getSupplierName())) {
            queryWrapper.like(CmDemandSupplier::getSupplierName, cmDemandSupplier.getSupplierName());
        }
        Page<CmDemandSupplier> page = new Page<CmDemandSupplier>(pageNo, pageSize);
        IPage<CmDemandSupplier> pageList = page(page, queryWrapper);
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
        save(cmDemandSupplier);
        return Result.ok("添加成功");
    }
}
