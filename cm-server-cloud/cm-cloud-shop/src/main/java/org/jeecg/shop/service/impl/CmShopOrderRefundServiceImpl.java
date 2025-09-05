package org.jeecg.shop.service.impl;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.domain.Shop;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import io.netty.handler.timeout.ReadTimeoutException;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.IPageUtil;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.enums.OrderPayTypeEnum;
import org.jeecg.shop.enums.SendExpressEnum;
import org.jeecg.shop.enums.SettingEnum;
import org.jeecg.shop.mapper.CmShopOrderRefundMapper;
import org.jeecg.shop.params.CmUserDeliveryParam;
import org.jeecg.shop.service.*;
import org.jeecg.shop.utils.SettingUtils;
import org.jeecg.shop.vo.*;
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
 * @Description: 售后单记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-25
 * @Version: V1.0
 */
@Service
public class CmShopOrderRefundServiceImpl extends ServiceImpl<CmShopOrderRefundMapper, CmShopOrderRefund> implements ICmShopOrderRefundService {

    @Autowired
    private ICmShopOrderProductService orderProductService;
    @Autowired
    private ICmShopOrderService orderService;
    @Autowired
    private ICmShopUserService shopUserService;
    @Autowired
    private ICmShopOrderRefundAddressService refundAddressService;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private ICmShopSupplierService supplierService;
    @Autowired
    private ICmShopProductCategoryService productCategoryService;
    @Autowired
    private SettingUtils settingUtils;

    @Override
    public JSONArray queryOrderRefundStatusType(String orderRefundFlag) {
        JSONArray ja = new JSONArray();
        List<String> orderIdList = new ArrayList<>();
        if(oConvertUtils.isNotEmpty(orderRefundFlag)){
            List<String> categoryIdList = new ArrayList<>();
            List<CategoryTree> categoryTreeList = productCategoryService.queryCategoryTreeList(orderRefundFlag);

            if (!CollectionUtils.isEmpty(categoryTreeList)) {
                for (CategoryTree tree : categoryTreeList) {
                    List<String> idList = productCategoryService.queryCategoryIdList(tree);
                    categoryIdList.addAll(idList);
                }
            }else {
                categoryIdList.add("null");
            }

            List<String> list = orderService.queryOrderIdbyCategoryIdList(categoryIdList);
            if (CollectionUtils.isEmpty(list)){
                orderIdList.add("null");
            }else {
                orderIdList.addAll(list);
            }
        }
        Map<String, String> orderTypeMap = baseMapper.queryOrderRefundStatusType(QueryGenerator.installAuthJdbc(CmShopOrderRefund.class),orderIdList);
        for (int i = 0; i < ShopConstant.ORDER_REFUND_TYPE_KEYS.length; i++) {
            JSONObject jo = new JSONObject();
            String key = ShopConstant.ORDER_REFUND_TYPE_KEYS[i];
            String label = ShopConstant.ORDER_REFUND_TYPE_BABELS[i];
            String num = String.valueOf(orderTypeMap.getOrDefault(key, "0"));
            jo.put(ShopConstant.KEY, key);
            jo.put(ShopConstant.LABEL, label);
            jo.put(ShopConstant.NUM, num);
            ja.add(jo);
        }
        return ja;
    }

    @Override
    @Transactional
    public Boolean applyOrderRefund(JSONObject jsonObject) {
        OrderRefundParam orderRefundParam = JSON.parseObject(jsonObject.toJSONString(), OrderRefundParam.class);
        CmShopOrderProduct shopOrderProduct = orderProductService.getById(orderRefundParam.getOrderProductId());
        if (this.count(new LambdaQueryWrapper<CmShopOrderRefund>().ne(CmShopOrderRefund::getStatus, ShopConstant.REFUND_STATUS_YQX)
                .eq(CmShopOrderRefund::getOrderProductId, orderRefundParam.getOrderProductId())) > 0) {
            throw new RuntimeException("该订单商品已经申请过售后,不能重复申请");
        }
        if(oConvertUtils.isEmpty(shopOrderProduct)){
            return false;
        }
        CmShopOrderRefund orderRefund = new CmShopOrderRefund();
        CmShopOrder order = orderService.getById(shopOrderProduct.getOrderId());
        if (oConvertUtils.isEmpty(order)){
            throw new RuntimeException("该订单不存在");
        }
        if (!ShopConstant.ORDER_STATUS_YWC.equals(order.getOrderStatus())){
            throw new RuntimeException("该订单不合法");
        }
        orderRefund.setShopSupplierId(order.getSupplierId());
        orderRefund.setOrderProductId(shopOrderProduct.getId());
        orderRefund.setOrderId(shopOrderProduct.getOrderId());
        orderRefund.setUserId(shopOrderProduct.getUserId());
        orderRefund.setType(orderRefundParam.getType());
        orderRefund.setApplyDesc(orderRefundParam.getContent());
        orderRefund.setDelFlag(CommonConstant.DEL_FLAG_0);
        return SqlHelper.retBool(baseMapper.insert(orderRefund));
    }

    @Override
    public IPage<OrderRefundVo> queryPageList(Integer pageNo, Integer pageSize, CmShopOrderRefund cmShopOrderRefund) {

        QueryWrapper<CmShopOrderRefund> queryWrapper = new QueryWrapper<>();
        QueryGenerator.installAuthMplus(queryWrapper, CmShopOrderRefund.class);
        LambdaQueryWrapper<CmShopOrderRefund> wrapper = queryWrapper.lambda();
        wrapper.eq(CmShopOrderRefund::getDelFlag, CommonConstant.DEL_FLAG_0);

        if (oConvertUtils.isNotEmpty(cmShopOrderRefund.getRefundTime())) {
            String[] refundTimeArr = cmShopOrderRefund.getRefundTime().split(",");
            wrapper.between(CmShopOrderRefund::getCreateTime, refundTimeArr[0], refundTimeArr[1]);
        }

        if (oConvertUtils.isNotEmpty(cmShopOrderRefund.getOrderNo())) {
            CmShopOrder orderInfo = orderService.getOne(new LambdaQueryWrapper<CmShopOrder>().eq(CmShopOrder::getOrderNo, cmShopOrderRefund.getOrderNo()).eq(CmShopOrder::getDelFlag, CommonConstant.DEL_FLAG_0));
            if (oConvertUtils.isNotEmpty(orderInfo)) {
                wrapper.eq(CmShopOrderRefund::getOrderId, orderInfo.getId());
            }
        }

        if (oConvertUtils.isNotEmpty(cmShopOrderRefund.getType())) {
            wrapper.eq(CmShopOrderRefund::getType, cmShopOrderRefund.getType());
        }

        if (oConvertUtils.isNotEmpty(cmShopOrderRefund.getStatus())){
            wrapper.eq(CmShopOrderRefund::getStatus, cmShopOrderRefund.getStatus());
        }

        if (cmShopOrderRefund.getIsOrderRefundApp()) {
            LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            wrapper.eq(CmShopOrderRefund::getUserId, sysUser.getId());
        }

        if(oConvertUtils.isNotEmpty(cmShopOrderRefund.getOrderRefundFlag())){
            List<String> categoryIdList = new ArrayList<>();
            List<CategoryTree> categoryTreeList = productCategoryService.queryCategoryTreeList(cmShopOrderRefund.getOrderRefundFlag());

            if (!CollectionUtils.isEmpty(categoryTreeList)) {
                for (CategoryTree tree : categoryTreeList) {
                    List<String> idList = productCategoryService.queryCategoryIdList(tree);
                    categoryIdList.addAll(idList);
                }
            }else {
                categoryIdList.add("null");
            }

            List<String> orderIdList = orderService.queryOrderIdbyCategoryIdList(categoryIdList);
            if (CollectionUtils.isEmpty(orderIdList)){
                wrapper.eq(CmShopOrderRefund::getOrderId,"null");
            }else {
                wrapper.in(CmShopOrderRefund::getOrderId,orderIdList);
            }
        }

        Page<CmShopOrderRefund> orderRefundPage = page(new Page<>(pageNo,pageSize), wrapper);
        long count = count(wrapper);

        List<OrderRefundVo> collect = orderRefundPage.getRecords().stream().map(orderRefund -> {
            CmShopOrderProduct shopOrderProduct = orderProductService.getById(orderRefund.getOrderProductId());
            CmShopOrder orderInfo = orderService.getById(shopOrderProduct.getOrderId());
            CmShopUser shopUser = shopUserService.getById(orderRefund.getUserId());
            OrderRefundVo refundVo = new OrderRefundVo();
            BeanUtils.copyProperties(orderRefund, refundVo);
            return orderRefundVo(refundVo,shopOrderProduct,orderInfo,shopUser);
        }).collect(Collectors.toList());

        JSONObject jo = new JSONObject();
        jo.put(CommonConstant.PAGE_NO, pageNo);
        jo.put(CommonConstant.PAGE_SIZE, pageSize);
        jo.put(CommonConstant.COUNT, count);
        jo.put(CommonConstant.COLLECT, collect);
        return IPageUtil.conversionPageFromJson(jo, OrderRefundVo.class);
    }

    @Override
    public OrderRefundDetail queryOrderRefundById(String id) {

        OrderRefundDetail orderRefundDetail = new OrderRefundDetail();
        CmShopOrderProduct orderProduct = new CmShopOrderProduct();
        CmShopOrderRefundAddress orderRefundAddress = new CmShopOrderRefundAddress();
        CmShopOrderRefund orderRefund = getById(id);

        if (oConvertUtils.isEmpty(orderRefund)){
            return orderRefundDetail;
        }

        CmShopOrderProduct shopOrderProduct = orderProductService.getById(orderRefund.getOrderProductId());
        CmShopOrder orderInfo = orderService.getById(shopOrderProduct.getOrderId());
        CmShopUser shopUser = shopUserService.getById(orderRefund.getUserId());
        orderRefundAddress = refundAddressService.getOne(new LambdaQueryWrapper<CmShopOrderRefundAddress>().eq(CmShopOrderRefundAddress::getOrderRefundId, orderRefund.getId()).eq(CmShopOrderRefundAddress::getDelFlag, CommonConstant.DEL_FLAG_0));
        BeanUtils.copyProperties(orderRefund,orderRefundDetail);

        Map<String, String> refundTypeMap = sysBaseAPI.queryDictItemsByCode("refund_type").stream().collect(Collectors.toMap(DictModel::getValue, DictModel::getText));
        Map<String, String> refundStatusMap = sysBaseAPI.queryDictItemsByCode("refund_status").stream().collect(Collectors.toMap(DictModel::getValue, DictModel::getText));
        Map<String, String> isAgreeMap = sysBaseAPI.queryDictItemsByCode("is_agree").stream().collect(Collectors.toMap(DictModel::getValue, DictModel::getText));
        Map<String, String> isReceiptMap = sysBaseAPI.queryDictItemsByCode("is_receipt").stream().collect(Collectors.toMap(DictModel::getValue, DictModel::getText));
        Map<String, String> isUserSendMap = sysBaseAPI.queryDictItemsByCode("is_user_send").stream().collect(Collectors.toMap(DictModel::getValue, DictModel::getText));


        if (oConvertUtils.isNotEmpty(shopOrderProduct)){
            BeanUtils.copyProperties(shopOrderProduct,orderProduct);
        }

        if (oConvertUtils.isNotEmpty(orderInfo)){
            if (oConvertUtils.isNotEmpty(orderInfo.getSupplierId())){
                orderRefundDetail.setSupplierInfo(supplierService.getById(orderInfo.getSupplierId()));
            }
            orderRefundDetail.setOrderId(orderInfo.getId());
            orderRefundDetail.setOrderNo(orderInfo.getOrderNo());
        }

        if (oConvertUtils.isNotEmpty(shopUser)){
            orderRefundDetail.setNickName(shopUser.getNickname());
        }

        SendExpressEnum sendExpressInfo = SendExpressEnum.getSendExpressInfo(orderRefund.getExpressId());
        if (oConvertUtils.isNotEmpty(sendExpressInfo)) {
            orderRefundDetail.setExpressName(sendExpressInfo.getExpressName());
        }

        orderRefundDetail.setAddress(orderRefundAddress);
        orderRefundDetail.setOrderProduct(orderProduct);
        orderRefundDetail.setType_dictText(refundTypeMap.get(orderRefund.getType()));
        orderRefundDetail.setStatus_dictText(refundStatusMap.get(orderRefund.getStatus()));
        orderRefundDetail.setIsAgree_dictText(isAgreeMap.get(orderRefund.getIsAgree()));
        orderRefundDetail.setIsReceipt_dictText(isReceiptMap.get(orderRefund.getIsReceipt()));
        orderRefundDetail.setIsUserSend_dictText(isUserSendMap.get(orderRefund.getIsUserSend()));
        return orderRefundDetail;
    }

    @Override
    public Boolean audit(RefundApprovalParam approvalParam) {
        CmShopOrderRefund orderRefund = getById(approvalParam.getOrderRefundId());
        if (oConvertUtils.isEmpty(orderRefund)){
            throw new RuntimeException("售后单信息不存在");
        }
        if (ShopConstant.REFUND_IS_AGREE_YJJ.equals(approvalParam.getIsAgree()) && oConvertUtils.isNotEmpty(approvalParam.getRefuseDesc())) {
            orderRefund.setStatus(ShopConstant.REFUND_STATUS_YJJ);
            orderRefund.setRefuseDesc(approvalParam.getRefuseDesc());
        }
        orderRefund.setIsAgree(approvalParam.getIsAgree());
        //如果同意退货设置退货地址
        if (ShopConstant.REFUND_IS_AGREE_YTY.equals(approvalParam.getIsAgree()) && !ShopConstant.REFUND_TYPE_JTK.equals(orderRefund.getType())) {
            CmShopOrderRefundAddress cmShopOrderRefundAddress = refundAddressService.getOne(new LambdaQueryWrapper<CmShopOrderRefundAddress>().eq(CmShopOrderRefundAddress::getOrderRefundId, approvalParam.getOrderRefundId()));
            if (oConvertUtils.isNotEmpty(cmShopOrderRefundAddress)) {
                throw new RuntimeException("售后单退货地址已存在");
            }else {
                CmShopSupplier supplierInfo = supplierService.getById(approvalParam.getSupplierId());
                CmShopOrderRefundAddress orderRefundAddress = new CmShopOrderRefundAddress();
                orderRefundAddress.setOrderRefundId(approvalParam.getOrderRefundId());
                orderRefundAddress.setName(supplierInfo.getLinkName());
                orderRefundAddress.setPhone(supplierInfo.getLinkPhone());
                orderRefundAddress.setDetail(supplierInfo.getAddress());
                orderRefundAddress.setDelFlag(CommonConstant.DEL_FLAG_0);
                refundAddressService.save(orderRefundAddress);
            }
        }
        //如果是仅退款
        if (ShopConstant.REFUND_IS_AGREE_YTY.equals(approvalParam.getIsAgree()) && ShopConstant.REFUND_TYPE_JTK.equals(orderRefund.getType())) {
            if (ShopConstant.REFUND_STATUS_YWC.equals(orderRefund.getStatus())){
                throw new RuntimeException("该售后单已退款");
            }
            CmShopOrderProduct shopOrderProduct = orderProductService.getById(orderRefund.getOrderProductId());
            BigDecimal totalPayPrice = shopOrderProduct.getTotalPayPrice();
            if (totalPayPrice.compareTo(approvalParam.getRefundMoney()) < 0) {
                throw new RuntimeException("退款金额不能大于实际支付金额");
            }
            CmShopOrder order = orderService.getById(orderRefund.getOrderId());
            orderRefund.setIsReceipt(ShopConstant.REFUND_IS_RECEIPT_YSH);
            orderRefund.setStatus(ShopConstant.REFUND_STATUS_YWC);
            if (ShopConstant.REFUND_STATUS_YWC.equals(orderRefund.getType())) {
                orderRefund.setDeliverTime(DateUtils.now());
                orderRefund.setIsPlateSend(ShopConstant.REFUND_IS_PLATE_SEND_YFH);
            }
            if (approvalParam.getRefundMoney().compareTo(BigDecimal.ZERO) > 0) {
                orderRefund.setRefundMoney(approvalParam.getRefundMoney());
            }
            updateById(orderRefund);
            if (ShopConstant.ORDER_IS_SETTLED_YJS.equals(order.getIsSettled())) {
                //消减用户的消费金额
                CmShopUser shopUser = shopUserService.getById(orderRefund.getUserId());
                shopUserService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, shopUser.getId()).set(CmShopUser::getExpendMoney, shopUser.getExpendMoney().subtract(approvalParam.getRefundMoney())));
            }
            if (approvalParam.getRefundMoney().compareTo(BigDecimal.ZERO) > 0) {
                // 执行退款
                CmShopUser user = shopUserService.getById(order.getUserId());
                orderService.refundEvaluate(order,approvalParam.getRefundMoney(),user);
                order.setRefundMoney(order.getRefundMoney().add(approvalParam.getRefundMoney()));
                orderService.updateById(order);
            }
        }
        return SqlHelper.retBool(baseMapper.updateById(orderRefund));
    }

    @Override
    public Boolean delivery(CmUserDeliveryParam userDeliveryParam) {
        CmShopOrderRefund orderRefund = getById(userDeliveryParam.getRefundId());
        if (oConvertUtils.isEmpty(orderRefund)) {
            throw new RuntimeException("售后单不存在");
        }
        SendExpressEnum sendExpressInfo = SendExpressEnum.getSendExpressInfo(oConvertUtils.isEmpty(userDeliveryParam.getExpressId())?"0":userDeliveryParam.getExpressId());
        if (oConvertUtils.isEmpty(sendExpressInfo)) {
            throw new RuntimeException("快递信息不存在");
        }
        if (ShopConstant.REFUND_IS_RECEIPT_WSH.equals(orderRefund.getIsReceipt()) && ShopConstant.IS_USER_SEND_YFH.equals(orderRefund.getIsUserSend())){
            throw new ReadTimeoutException("用户已发货");
        }
        orderRefund.setExpressId(oConvertUtils.isEmpty(userDeliveryParam.getExpressId())?"0":userDeliveryParam.getExpressId());
        orderRefund.setSendTime(DateUtils.now());
        if (oConvertUtils.isNotEmpty(userDeliveryParam.getExpressNo())){
            orderRefund.setExpressNo(userDeliveryParam.getExpressNo());
        }
        orderRefund.setIsReceipt(ShopConstant.REFUND_IS_RECEIPT_WSH);
        orderRefund.setIsUserSend(ShopConstant.IS_USER_SEND_YFH);
        return SqlHelper.retBool(baseMapper.updateById(orderRefund));
    }

    @Override
    public Result receipt(RefundApprovalParam refundApprovalParam) {
        Boolean refundTypeFlag = false;
        CmShopOrderRefund orderRefund = getById(refundApprovalParam.getOrderRefundId());
        if (oConvertUtils.isEmpty(orderRefund)) {
            return Result.error("售后单不存在");
        }
        if (ShopConstant.REFUND_STATUS_YWC.equals(orderRefund.getStatus())){
            return Result.error("售后单已处理");
        }
        CmShopOrderProduct orderProduct = orderProductService.getById(orderRefund.getOrderProductId());
        if (ShopConstant.REFUND_TYPE_HH.equals(orderRefund.getType())) {
            orderRefund.setSendExpressId(oConvertUtils.isEmpty(refundApprovalParam.getSendExpressId())?"0":refundApprovalParam.getSendExpressId());
            if (oConvertUtils.isNotEmpty(refundApprovalParam.getSendExpressNo())){
                orderRefund.setSendExpressNo(refundApprovalParam.getSendExpressNo());
            }
            orderRefund.setDeliverTime(DateUtils.now());
            orderRefund.setIsPlateSend(ShopConstant.REFUND_IS_PLATE_SEND_YFH);
        }else if (ShopConstant.REFUND_TYPE_THTK.equals(orderRefund.getType())){
            BigDecimal refundMoney = new BigDecimal(0);
            BigDecimal totalPayPrice = orderProduct.getTotalPayPrice();
            if (oConvertUtils.isNotEmpty(refundApprovalParam.getRefundMoney()) && refundApprovalParam.getRefundMoney().compareTo(BigDecimal.ZERO) != 0){
                if (totalPayPrice.compareTo(refundApprovalParam.getRefundMoney()) < 0) {
                    return Result.error("退款金额不能大于实际支付金额");
                }
                refundMoney = refundApprovalParam.getRefundMoney();
            }else {
                refundMoney = totalPayPrice;
            }
            CmShopOrder order = orderService.getById(orderRefund.getOrderId());
            // 执行退款
            CmShopUser user = shopUserService.getById(order.getUserId());
            orderService.refundEvaluate(order,refundMoney,user);
            if (refundMoney.compareTo(BigDecimal.ZERO) > 0) {
                orderRefund.setRefundMoney(refundMoney);
            }
            refundTypeFlag = true;
        }else {
            return Result.error("售后单类型错误");
        }
        orderRefund.setStatus(ShopConstant.REFUND_STATUS_YWC);
        orderRefund.setIsReceipt(ShopConstant.REFUND_IS_RECEIPT_YSH);
        boolean update = updateById(orderRefund);
        if (!update) {
            return refundTypeFlag ? Result.error("订单退款失败！") : Result.error("收货失败！");
        }
        return refundTypeFlag ? Result.OK("订单退款成功！") : Result.OK("收货成功！");
    }

    @Override
    public BigDecimal getRefundMoney(String supplierId) {
        QueryWrapper<CmShopOrderRefund> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(CmShopOrderRefund::getIsAgree, ShopConstant.REFUND_IS_AGREE_YTY);
        wrapper.lambda().eq(CmShopOrderRefund::getShopSupplierId, supplierId);
        Map<String, Object> result = null;
        wrapper.select("IFNULL(sum(refund_money),0) AS totalMoney");
        result = getMap(wrapper);
        return (BigDecimal) result.get("totalMoney");
    }

    @Override
    public Boolean cancelApply(String refundId) {
        CmShopOrderRefund orderRefund = this.getById(refundId);
        if (oConvertUtils.isEmpty(orderRefund)) {
            throw new RuntimeException("售后单不存在");
        }
        if (ShopConstant.REFUND_TYPE_JTK.equals(orderRefund.getType())){
            if (!ShopConstant.REFUND_STATUS_JXZ.equals(orderRefund.getStatus()) || !ShopConstant.REFUND_IS_AGREE_DSH.equals(orderRefund.getIsAgree())){
                throw new RuntimeException("该售后单状态不合法");
            }
        }else {
            if (!ShopConstant.REFUND_STATUS_JXZ.equals(orderRefund.getStatus()) || ShopConstant.REFUND_IS_USER_SEND_YFH.equals(orderRefund.getIsUserSend())){
                throw new RuntimeException("该售后单状态不合法");
            }
        }
        orderRefund.setStatus(ShopConstant.REFUND_STATUS_YQX);
        return updateById(orderRefund);
    }

    @Override
    public Integer querySupplierRefundOrderStatusType(String supplierId) {
        return baseMapper.querySupplierRefundOrderStatusType(supplierId);
    }

    private OrderRefundVo orderRefundVo(OrderRefundVo refundVo, CmShopOrderProduct shopOrderProduct, CmShopOrder orderInfo, CmShopUser shopUser) {
        if (oConvertUtils.isNotEmpty(shopOrderProduct)){
            refundVo.setImageId(shopOrderProduct.getImageId());
            refundVo.setProductName(shopOrderProduct.getProductName());
            refundVo.setUserId(shopOrderProduct.getUserId());
            refundVo.setOrderCreateTime(shopOrderProduct.getCreateTime());
            refundVo.setTotalPayPrice(shopOrderProduct.getTotalPayPrice());
            refundVo.setTotalNum(shopOrderProduct.getTotalNum());
        }
        if (oConvertUtils.isNotEmpty(orderInfo)){
            refundVo.setOrderId(orderInfo.getId());
            refundVo.setOrderNo(orderInfo.getOrderNo());
        }
        if (oConvertUtils.isNotEmpty(shopUser)){
            refundVo.setNickName(shopUser.getNickname());
        }
        return refundVo;
    }

}
