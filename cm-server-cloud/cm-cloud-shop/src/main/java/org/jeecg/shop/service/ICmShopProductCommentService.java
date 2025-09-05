package org.jeecg.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.entity.CmShopProductComment;

/**
 * @Description: cm_shop_product_comment
 * @Author: jeecg-boot
 * @Date:   2024-08-29
 * @Version: V1.0
 */
public interface ICmShopProductCommentService extends IService<CmShopProductComment> {

    IPage<CmShopProductComment> queryPageList(Page<CmShopProductComment> page, QueryWrapper<CmShopProductComment> queryWrapper);
}
