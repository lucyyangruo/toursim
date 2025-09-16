package org.jeecg.demand.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.demand.entity.CmDemandContract;
import org.jeecg.demand.mapper.CmDemandContractMapper;
import org.jeecg.demand.service.ICmDemandContractService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 合同
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Service
public class CmDemandContractServiceImpl extends ServiceImpl<CmDemandContractMapper, CmDemandContract> implements ICmDemandContractService {

    /**
     * 合同列表
     */
    @Override
    public Result<IPage<CmDemandContract>> selectList(CmDemandContract cmDemandContract, Integer pageNo, Integer pageSize) {
        LambdaQueryWrapper<CmDemandContract> queryWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(cmDemandContract.getContractNo())) {
            queryWrapper.like(CmDemandContract::getContractNo, cmDemandContract.getContractNo());
        }
        Page<CmDemandContract> page = new Page<>(pageNo, pageSize);
        IPage<CmDemandContract> pageList = page(page, queryWrapper);
        return Result.OK(pageList);
    }
}
