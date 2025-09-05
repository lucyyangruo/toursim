package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.entity.CmShopUserAddress;
import org.jeecg.shop.mapper.CmShopUserAddressMapper;
import org.jeecg.shop.service.ICmShopUserAddressService;
import org.jeecg.shop.service.ICmShopUserService;
import org.jeecg.shop.vo.CmShopUserAddressParam;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @Description: 用户收货地址信息
 * @Author: jeecg-boot
 * @Date:   2024-09-18
 * @Version: V1.0
 */
@Service
public class CmShopUserAddressServiceImpl extends ServiceImpl<CmShopUserAddressMapper, CmShopUserAddress> implements ICmShopUserAddressService {

    @Autowired
    private ICmShopUserService cmShopUserService;

    @Override
    public List<CmShopUserAddress> queryUserAddressList() {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(user)){
            throw new RuntimeException("用户不存在");
        }
        LambdaQueryWrapper<CmShopUserAddress> wrapper = new LambdaQueryWrapper<CmShopUserAddress>();
        wrapper.eq(CmShopUserAddress::getUserId, user.getId());
        wrapper.eq(CmShopUserAddress::getDelFlag, CommonConstant.DEL_FLAG_0);
        wrapper.orderByDesc(CmShopUserAddress::getCreateTime);
        List<CmShopUserAddress> addressPage = this.list(wrapper);
        if (!CollectionUtils.isEmpty(addressPage)){
            for (CmShopUserAddress record : addressPage) {
                CmShopUser shopUser = cmShopUserService.getOne(new LambdaQueryWrapper<CmShopUser>().eq(CmShopUser::getAddressId, record.getId()).eq(CmShopUser::getDelFlag,CommonConstant.DEL_FLAG_0));
                if (oConvertUtils.isNotEmpty(shopUser)){
                    record.setIsAddress(true);
                }
            }
        }
        return addressPage;
    }

    @Override
    @Transactional
    public Result<String> addOrEditUserAddress(JSONObject jsonObject) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(user)) {
            throw new RuntimeException("用户不存在");
        }

        CmShopUserAddressParam addressParam = JSONObject.parseObject(jsonObject.toJSONString(), CmShopUserAddressParam.class);
        CmShopUserAddress userAddress = this.getById(addressParam.getId());

        CmShopUserAddress address = new CmShopUserAddress();
        BeanUtils.copyProperties(addressParam, address);
        address.setUserId(user.getId());

        boolean isAddressSet = addressParam.getIsAddress();
        String resultMessage = "";

        if (oConvertUtils.isNotEmpty(userAddress)) {
            boolean isUpdated = this.updateById(address);
            if (!isUpdated) {
                return Result.error("修改失败");
            }
            resultMessage = "修改成功";
        } else {
            boolean isSaved = this.save(address);
            if (!isSaved) {
                return Result.error("添加失败");
            }
            resultMessage = "添加成功";
        }

        if (isAddressSet) {
            user.setAddressId(address.getId());
            cmShopUserService.updateById(user);
        }

        return Result.ok(resultMessage);
    }

    @Override
    public CmShopUserAddress queryUserAddressById(String id) {
        CmShopUserAddress userAddress = this.getById(id);
        if (oConvertUtils.isNotEmpty(userAddress)){
            CmShopUser shopUser = cmShopUserService.getOne(new LambdaQueryWrapper<CmShopUser>().eq(CmShopUser::getAddressId, userAddress.getId()));
            if (oConvertUtils.isNotEmpty(shopUser)){
                userAddress.setIsAddress(true);
            }
        }
        return userAddress;
    }
}
