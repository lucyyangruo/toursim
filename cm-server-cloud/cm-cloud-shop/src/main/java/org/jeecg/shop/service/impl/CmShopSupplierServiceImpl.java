package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.IPageUtil;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.enums.ServeItemEnum;
import org.jeecg.shop.enums.ServeTypeEnum;
import org.jeecg.shop.mapper.CmShopSupplierMapper;
import org.jeecg.shop.params.CmShopSupplierParam;
import org.jeecg.shop.params.CmSupplierParam;
import org.jeecg.shop.service.*;
import org.jeecg.common.util.GeoDistanceUtils;
import org.jeecg.shop.vo.CmServeItem;
import org.jeecg.shop.vo.CmStoreClerk;
import org.jeecg.shop.vo.CmSupplierRestaurantVo;
import org.jeecg.shop.vo.CmSupplierVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 商户基本信息
 * @Author: jeecg-boot
 * @Date:   2024-08-28
 * @Version: V1.0
 */
@Service
public class CmShopSupplierServiceImpl extends ServiceImpl<CmShopSupplierMapper, CmShopSupplier> implements ICmShopSupplierService {

    @Autowired
    private ISysBaseAPI sysBaseAPI;

    @Autowired
    private CmShopSupplierMapper cmShopSupplierMapper;
    @Autowired
    private ICmLiveServeItemService liveServeItemService;
    @Autowired
    private ICmLiveStoreClerkService cmLiveStoreClerkService;
    @Autowired
    private ICmLiveServeProviderService cmLiveServeProviderService;
    @Autowired
    private ICmLiveStoreService cmLiveStoreService;
    @Autowired
    private ICmShopProductCategoryService cmShopProductCategoryService;
    @Autowired
    private ICmShopProductService productService;
    @Autowired
    private ICmShopProductCommentService productCommentService;

    /**
     * 商户添加
     * @param jsonObject
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean add(JSONObject jsonObject) {
        CmShopSupplier supplier = JSON.parseObject(jsonObject.toJSONString(), CmShopSupplier.class);
        // 1、判断用户是否已存在
        String userIdByName = sysBaseAPI.getUserIdByName(supplier.getUsername());
        if (StringUtils.isNotBlank(userIdByName)) {
           throw new RuntimeException("用户已存在");
        }
        // 2、更新用户信息
        String s = sysBaseAPI.addUser(jsonObject);
        if (StringUtils.isBlank(s)) {
            throw new RuntimeException("用户创建失败");
        }
        supplier.setId(s);
        // 3、新增商户信息
        cmShopSupplierMapper.insert(supplier);
        return true;
    }

    /**
     * 提现驳回：解冻资金
     */
    @Override
    public Boolean backFreezeMoney(String supplierId, BigDecimal money) {
        CmShopSupplier cmShopSupplier = cmShopSupplierMapper.selectById(supplierId);
        cmShopSupplier.setFreezeMoney(cmShopSupplier.getFreezeMoney().subtract(money));
        cmShopSupplier.setMoney(cmShopSupplier.getMoney().add(money));
        return this.updateById(cmShopSupplier);
    }


    /**
     * 提现打款成功：累积提现金额
     */
    @Override
    public Boolean totalMoney(String supplierId, BigDecimal money) {
        CmShopSupplier supplier = this.getById(supplierId);
        supplier.setFreezeMoney(supplier.getFreezeMoney().subtract(money));
        supplier.setCashMoney(supplier.getCashMoney().add(money));
        return this.updateById(supplier);
    }

    @Override
    public Boolean freezeMoney(String supplierId, BigDecimal money) {
        CmShopSupplier supplier = getById(supplierId);
        supplier.setMoney(supplier.getMoney().subtract(money));
        supplier.setFreezeMoney(supplier.getFreezeMoney().add(money));
        return SqlHelper.retBool(baseMapper.updateById(supplier));
    }

    @Override
    public Boolean addShopSupplierApp(CmShopSupplierParam supplierParam) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopSupplier supplier = new CmShopSupplier();
        BeanUtils.copyProperties(supplierParam,supplier);
        supplier.setId(sysUser.getId());
        supplier.setDelFlag(CommonConstant.DEL_FLAG_0);
        supplier.setStatus("1");
        supplier.setUsername(sysUser.getUsername());
        return SqlHelper.retBool(cmShopSupplierMapper.insert(supplier));
    }
    @Override
    public Boolean addSupplier(JSONObject jsonObject) {
        CmShopSupplier supplier = JSON.parseObject(jsonObject.toJSONString(), CmShopSupplier.class);
        cmShopSupplierMapper.insert(supplier);
        return true;
    }

    @Override
    public IPage<CmSupplierVo> queryLifeCircleSupplierList(CmSupplierParam supplierParam) {
        IPage<CmSupplierVo> supplier = baseMapper.queryLifeCircleSupplierList(new Page<>(supplierParam.getPageNo(), supplierParam.getPageSize()),supplierParam);
        if (!CollectionUtils.isEmpty(supplier.getRecords())){
            for (CmSupplierVo vo : supplier.getRecords()) {
                List<CmShopProduct> list = productService.queryProductListBySupplierId(vo.getId(),2);
                vo.setProductList(list);
            }
        }
        return supplier;
    }

    @Override
    public CmSupplierVo queryLifeCircleSupplierById(CmSupplierParam supplierParam) {
        CmSupplierVo supplier =  baseMapper.queryLifeCircleSupplierById(supplierParam);
        if (oConvertUtils.isNotEmpty(supplier)){
            Map<String, String> storeTypeMap = sysBaseAPI.queryEnableDictItemsByCode("store_type").stream().collect(Collectors.toMap(DictModel::getValue, DictModel::getText));
            supplier.setStoreType_dictText(storeTypeMap.get(supplier.getStoreType()));
            List<CmShopProduct> list = productService.queryProductListBySupplierId(supplier.getId(),null);
            if (!CollectionUtils.isEmpty(list)){
                for (CmShopProduct product : list) {
                    product.setPagePath("https://www.xxxxxx.com/wl/#/xxx");
                }
            }
            supplier.setProductList(list);
        }
        return supplier;
    }
}
