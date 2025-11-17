package org.jeecg.shop.service;

import org.jeecg.shop.entity.ShopUserGrade;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

/**
 * @Description: 会员等级信息
 * @Author: jeecg-boot
 * @Date:   2024-08-27
 * @Version: V1.0
 */
public interface IShopUserGradeService extends IService<ShopUserGrade> {

    /**
     * 获取会员等级的Map<key是id,Value是name> 都是字符串
     */
   Map<String,String> getUserGradeMap();

}
