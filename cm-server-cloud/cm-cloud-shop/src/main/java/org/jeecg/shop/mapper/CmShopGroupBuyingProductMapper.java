package org.jeecg.shop.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.shop.entity.CmShopGroupBuyingProduct;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.shop.vo.CmShopGroupBuyingProductVo;

/**
 * @Description: 团购商品记录
 * @Author: jeecg-boot
 * @Date:   2025-04-18
 * @Version: V1.0
 */
public interface CmShopGroupBuyingProductMapper extends BaseMapper<CmShopGroupBuyingProduct> {

    IPage<CmShopGroupBuyingProductVo> list(@Param("page") Page<CmShopGroupBuyingProductVo> page, @Param("param") CmShopGroupBuyingProductVo vo);
}
