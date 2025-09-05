package org.jeecg.shop.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.jeecg.shop.entity.CmShopGroupMember;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.shop.entity.CmShopProduct;
import org.jeecg.shop.vo.CmShopGroupMemberVo;

/**
 * @Description: 拼单成员信息
 * @Author: jeecg-boot
 * @Date:   2025-04-24
 * @Version: V1.0
 */
public interface CmShopGroupMemberMapper extends BaseMapper<CmShopGroupMember> {

    /**
     * 参团成员
     */
    List<CmShopGroupMemberVo> getmemberByOrderId(@Param("orderId") String orderId);

    /**
     * 获取商品信息
     */
    CmShopProduct getProductByMemberId(@Param("memberId") String memberId);

    /**
     * 更新订单信息
     */
    int updateByOutTradeNo(CmShopGroupMember member);
}
