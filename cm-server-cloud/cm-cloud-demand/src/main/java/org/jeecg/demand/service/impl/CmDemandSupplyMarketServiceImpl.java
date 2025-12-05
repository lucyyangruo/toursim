package org.jeecg.demand.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.config.mqtoken.UserTokenContext;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.TokenUtils;
import org.jeecg.demand.entity.CmDemandDemandMarket;
import org.jeecg.demand.entity.CmDemandSupplyMarket;
import org.jeecg.demand.mapper.CmDemandSupplyMarketMapper;
import org.jeecg.demand.params.CmDemandSupplyMaketParam;
import org.jeecg.demand.service.ICmDemandSupplyMarketService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Description: 供应市场
 * @Author: jeecg-boot
 * @Date:   2025-09-10
 * @Version: V1.0
 */
@Service
public class CmDemandSupplyMarketServiceImpl extends ServiceImpl<CmDemandSupplyMarketMapper, CmDemandSupplyMarket> implements ICmDemandSupplyMarketService {

    @Resource
    private CmDemandSupplyMarketMapper supplyMarketMapper;
    @Resource
    private ISysBaseAPI sysBaseAPI;

    /**
     * 新增供应
     */
    @Override
    public Result<String> saveSupply(CmDemandSupplyMarket cmDemandSupplyMarket) {
        cmDemandSupplyMarket.setDelFlag(CommonConstant.DEL_FLAG_0);
        cmDemandSupplyMarket.setSupplyState("1");
        save(cmDemandSupplyMarket);
        return Result.ok("新增成功！");
    }

    /**
     * 列表查询
     */
    @Override
    public Result<IPage<CmDemandSupplyMarket>> selectList(CmDemandSupplyMarket cmDemandSupplyMarket, Integer pageNo, Integer pageSize) {
        // QueryWrapper<CmDemandSupplyMarket> queryWrapper = QueryGenerator.initQueryWrapper(cmDemandSupplyMarket, req.getParameterMap());
        // LambdaQueryWrapper<CmDemandSupplyMarket> queryWrapper = new LambdaQueryWrapper<>();
        // if (StrUtil.isNotBlank(cmDemandSupplyMarket.getTitle())) {
        //     queryWrapper.like(CmDemandSupplyMarket::getTitle, cmDemandSupplyMarket.getTitle());
        // }
        Page<CmDemandSupplyMarket> page = new Page<>(pageNo, pageSize);
        IPage<CmDemandSupplyMarket> pageList = supplyMarketMapper.getPage(page, cmDemandSupplyMarket);
        return Result.OK(pageList);
    }

    /**
     * 新增供应（app）
     */
    @Override
    public Result<String> appSaveSupply(CmDemandSupplyMarket cmDemandSupplyMarket) {
        cmDemandSupplyMarket.setSupplyState("1");
        cmDemandSupplyMarket.setDelFlag(CommonConstant.DEL_FLAG_0);
        save(cmDemandSupplyMarket);
        return Result.ok("新增成功！");
    }

    /**
     * app供应列表
     */
    @Override
    public Result<IPage<CmDemandSupplyMarket>> getSupplyList(CmDemandSupplyMarket cmDemandSupplyMarket, Integer pageNo, Integer pageSize, String supplyType) {
        UserTokenContext.setToken(TokenUtils.getTemporaryToken());
        Page<CmDemandSupplyMarket> page = new Page<>(pageNo, pageSize);
        IPage<CmDemandSupplyMarket> pageList = this.baseMapper.getSupplyList(page, cmDemandSupplyMarket, supplyType);
        return Result.ok(pageList);
    }

    /**
     * 供应审批
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> approval(CmDemandSupplyMarket cmDemandSupplyMarket) {
        String id = cmDemandSupplyMarket.getId();
        CmDemandSupplyMarket supplyMarket = getById(id);
        if(!supplyMarket.getSupplyState().equals("1")){
            throw new RuntimeException("已经审批完成");
        }
        this.updateById(cmDemandSupplyMarket);
        return Result.ok("审批成功");
    }

    /**
     * 详情
     */
    @Override
    public CmDemandSupplyMarket getSupplyDetail(String id) {
        CmDemandSupplyMarket supplyMarket = getById(id);
        List<DictModel> models = sysBaseAPI.queryDictItemsByCode("industry_type");
        String category = "";
        for (DictModel model : models) {
            if (model.getValue().equals(supplyMarket.getCategory())) {
                category = model.getText();
            }
        }
        supplyMarket.setCategory(category);
        return supplyMarket;
    }

    /**
     * 个人中心-供应市场
     */
    @Override
    public IPage<CmDemandSupplyMarket> getMineSupplyMarket(CmDemandSupplyMarket supplyMarket, Integer pageNo, Integer pageSize) {
        UserTokenContext.setToken(TokenUtils.getTemporaryToken());
        Page<CmDemandSupplyMarket> page = new Page<>(pageNo, pageSize);
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        page = this.baseMapper.getMineSupplyMarket(page, supplyMarket,user.getUsername());
        return page;
    }


}
