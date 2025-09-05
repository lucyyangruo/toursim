package org.jeecg.shop.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.jeecg.shop.entity.CmLiveServeItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.shop.vo.CmServeItem;

/**
 * @Description: cm_live_serve_item
 * @Author: jeecg-boot
 * @Date:   2024-09-05
 * @Version: V1.0
 */
public interface CmLiveServeItemMapper extends BaseMapper<CmLiveServeItem> {

    List<CmServeItem> queryLiveServeList(@Param("storeId") String storeId,@Param("supplierId") String supplierId);

    List<CmServeItem> queryLiveTwoServeList(@Param("storeId") String storeId,@Param("supplierId") String supplierId);
}
