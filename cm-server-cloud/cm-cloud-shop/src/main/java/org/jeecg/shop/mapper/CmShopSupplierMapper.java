package org.jeecg.shop.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.shop.entity.CmLiveOrders;
import org.jeecg.shop.entity.CmShopSupplier;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.shop.params.CmSupplierParam;
import org.jeecg.shop.vo.CmSupplierVo;

/**
 * @Description: 商户基本信息
 * @Author: jeecg-boot
 * @Date:   2024-08-28
 * @Version: V1.0
 */
public interface CmShopSupplierMapper extends BaseMapper<CmShopSupplier> {

    List<CmSupplierVo> querySupplierListByType(@Param("param") CmSupplierParam supplierParam);

    Integer querySupplierCountByType(@Param("param")CmSupplierParam supplierParam);

    IPage<CmSupplierVo> queryLifeCircleSupplierList(Page page, @Param("param") CmSupplierParam supplierParam);

    CmSupplierVo queryLifeCircleSupplierById(@Param("param") CmSupplierParam supplierParam);
}
