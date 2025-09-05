package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.mapper.CmShopSupplierMapper;
import org.jeecg.shop.mapper.CmShopTourismProductMapper;
import org.jeecg.shop.service.ICmShopTourismProductService;
import org.jeecg.shop.vo.ProductBuyVo;
import org.jeecg.shop.vo.SupplierBuyVo;
import org.jeecg.shop.vo.SupplierVo;
import org.jeecg.shop.vo.TourismParam;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @Description: 旅游产品表
 * @Author: jeecg-boot
 * @Date:   2024-11-04
 * @Version: V1.0
 */
@Service
public class CmShopTourismProductServiceImpl extends ServiceImpl<CmShopTourismProductMapper, CmShopTourismProduct> implements ICmShopTourismProductService {

    @Autowired
    private CmShopSupplierMapper supplierMapper;


    /**
     * 旅游产品下拉列表
     */
    @Override
    public List<CmShopTourismProduct> optionList(CmShopTourismProduct cmShopTourismProduct) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String currentUserId = user.getId();
        LambdaQueryWrapper<CmShopTourismProduct> wrapper = new LambdaQueryWrapper<CmShopTourismProduct>()
            .eq(CmShopTourismProduct::getAuditStatus, "1")
            .eq(CmShopTourismProduct::getDelFlag, CommonConstant.DEL_FLAG_0)
            .eq(CmShopTourismProduct::getSupplierId, currentUserId)
            .orderByAsc(CmShopTourismProduct::getProductSort)
            .orderByDesc(CmShopTourismProduct::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    @Transactional
    public Boolean addTourismProduct(JSONObject jsonObject) {
        CmShopTourismProduct TourismProduct = JSON.parseObject(jsonObject.toJSONString(), CmShopTourismProduct.class);
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<String> reservationTimeList = TourismProduct.getReservationTimeList();
        if (oConvertUtils.isEmpty(reservationTimeList)) {
            throw new RuntimeException("预定时间不能为空");
        }
        TourismProduct.setSupplierId(sysUser.getId());
        TourismProduct.setReservationTime(String.join("~", reservationTimeList));
        TourismProduct.setAuditStatus(ShopConstant.AUDIT_STATUS_DSH);
        TourismProduct.setDelFlag(CommonConstant.DEL_FLAG_0.toString());
        return SqlHelper.retBool(baseMapper.insert(TourismProduct));
    }

    @Override
    @Transactional
    public Boolean editTourismProduct(JSONObject jsonObject) {
        CmShopTourismProduct TourismProduct = JSON.parseObject(jsonObject.toJSONString(), CmShopTourismProduct.class);
        List<String> reservationTimeList = TourismProduct.getReservationTimeList();
        if (oConvertUtils.isEmpty(reservationTimeList)) {
            throw new RuntimeException("预定时间不能为空");
        }
        TourismProduct.setReservationTime(String.join("~", reservationTimeList));
        return SqlHelper.retBool(baseMapper.updateById(TourismProduct));
    }

    @Override
    public IPage<CmShopTourismProduct> queryPageList(CmShopTourismProduct cmShopTourismProduct, Integer pageNo, Integer pageSize) {
        QueryWrapper<CmShopTourismProduct> queryWrapper = new QueryWrapper<>();
        QueryGenerator.installAuthMplus(queryWrapper, CmShopTourismProduct.class);
        LambdaQueryWrapper<CmShopTourismProduct> wrapper = queryWrapper.lambda();
        Page<CmShopTourismProduct> scenicPage = new Page<>();

        if (oConvertUtils.isNotEmpty(cmShopTourismProduct.getProductName())){
            wrapper.like(CmShopTourismProduct::getProductName, cmShopTourismProduct.getProductName());
        }
        if (oConvertUtils.isNotEmpty(cmShopTourismProduct.getAuditStatus())){
            wrapper.eq(CmShopTourismProduct::getAuditStatus, cmShopTourismProduct.getAuditStatus());
        }
        wrapper.orderByAsc(CmShopTourismProduct::getProductSort);
        wrapper.orderByDesc(CmShopTourismProduct::getCreateTime);

        Page<CmShopTourismProduct> TourismProductPage = page(scenicPage, wrapper);
        List<CmShopTourismProduct> scenicList = TourismProductPage.getRecords();
        if (!CollectionUtils.isEmpty(scenicList)){
            for (CmShopTourismProduct TourismProduct : scenicList) {
                TourismProduct.setReservationTimeList(Arrays.asList(TourismProduct.getReservationTime().split("~")));
            }
        }
        return scenicPage;
    }

    @Override
    public List<SupplierBuyVo> queryOrderProductListByNow(TourismParam tourismParam) {
        if (oConvertUtils.isEmpty(tourismParam.getProductId())){
            throw new RuntimeException("商品id为空");
        }
        if (oConvertUtils.isEmpty(tourismParam.getProductNum())){
            throw new RuntimeException("商品数量为空");
        }
        if (oConvertUtils.isEmpty(tourismParam.getReservationTime())){
            throw new RuntimeException("预定时间为空");
        }

        ProductBuyVo vo = new ProductBuyVo();
        CmShopTourismProduct product = baseMapper.selectById(tourismParam.getProductId());
        if(oConvertUtils.isEmpty(product) || !ShopConstant.APPROVAL_STATUS_TY.equals(product.getAuditStatus())){
            throw new RuntimeException("商品不存在");
        }

        // 校验预约时间是否在允许的时间范围内
        String reservationTimeStr = tourismParam.getReservationTime();
        String[] rt = product.getReservationTime().split("~");
        if (rt.length == 2) {
            try {
                SimpleDateFormat parseFormat = new SimpleDateFormat("yyyy-M-d");
                Date reservationTime = parseFormat.parse(reservationTimeStr);
                Date startTime = parseFormat.parse(rt[0]);
                Date endTime = parseFormat.parse(rt[1]);
                if (reservationTime.before(startTime) || reservationTime.after(endTime)) {
                    throw new RuntimeException("预约时间不在允许的时间范围内");
                }
            } catch (ParseException e) {
                throw new RuntimeException("日期格式解析错误");
            }
        } else {
            throw new RuntimeException("旅游产品预约时间配置错误");
        }
        BeanUtils.copyProperties(product, vo);

        //购买信息
        vo.setProductImage(product.getProductPicture());
        vo.setTotalNum(tourismParam.getProductNum());
        vo.setProductPrice(product.getTicketPrice());
        vo.setTotalPrice(product.getTicketPrice().multiply(BigDecimal.valueOf(tourismParam.getProductNum())));
        List<ProductBuyVo> productList = new ArrayList<>();
        productList.add(vo);

        // 转list兼容购物车
        List<SupplierBuyVo> list = new ArrayList<>();
        SupplierBuyVo supplierBuyVo = new SupplierBuyVo();
        supplierBuyVo.setProductList(productList);
        CmShopSupplier supplier = supplierMapper.selectById(product.getSupplierId());
        if (oConvertUtils.isEmpty(supplier)){
            throw new RuntimeException("供应商不存在");
        }
        SupplierVo supplierVo = new SupplierVo();
        BeanUtils.copyProperties(supplier, supplierVo);
        supplierBuyVo.setSupplier(supplierVo);
        supplierBuyVo.setShopSupplierId(product.getSupplierId());
        list.add(supplierBuyVo);
        return list;
    }

    @Override
    public CmShopTourismProduct queryTourismInfoByIdForApp(String id) {
        CmShopTourismProduct tourismProduct = getById(id);
        if(oConvertUtils.isNotEmpty(tourismProduct)){
            tourismProduct.setReservationTimeList(Arrays.asList(tourismProduct.getReservationTime().split("~")));
        }
        CmShopSupplier supplier = supplierMapper.selectById(tourismProduct.getSupplierId());
        if (oConvertUtils.isNotEmpty(supplier)){
            tourismProduct.setSupplierInfo(supplier);
        }
        return tourismProduct;
    }

}
