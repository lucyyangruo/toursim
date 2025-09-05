package org.jeecg.shop.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.shop.entity.CmLiveOrdersServe;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 服务单信息
 * @Author: jeecg-boot
 * @Date:   2024-09-14
 * @Version: V1.0
 */
public interface CmLiveOrdersServeMapper extends BaseMapper<CmLiveOrdersServe> {

    IPage<CmLiveOrdersServe> pageList(Page page, @Param("os") CmLiveOrdersServe cmLiveOrdersServe, @Param("shopSupplierId") String userId);
}
