package org.jeecg.shop.service.impl;

import cn.hutool.core.util.ObjectUtil;
import org.jeecg.shop.entity.ShopUserGrade;
import org.jeecg.shop.mapper.ShopUserGradeMapper;
import org.jeecg.shop.service.IShopUserGradeService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 会员等级信息
 * @Author: jeecg-boot
 * @Date:   2024-08-27
 * @Version: V1.0
 */
@Service
public class ShopUserGradeServiceImpl extends ServiceImpl<ShopUserGradeMapper, ShopUserGrade> implements IShopUserGradeService {

    /**
     * 获取会员等级的Map<key是id,Value是name> 都是字符串
     */
    @Override
    public Map<String, String> getUserGradeMap() {
        List<ShopUserGrade> userGradeList = this.list();
        // 初始化返回的Map，避免空指针
        Map<String, String> gradeMap = new HashMap<>();
        // 列表为空时直接返回空Map
        if (ObjectUtil.isEmpty(userGradeList)) {
            return gradeMap;
        }
        // 遍历列表，封装id和name到Map
        for (ShopUserGrade grade : userGradeList) {
            // 确保id和name不为null（根据实际业务场景决定是否需要非空判断）
            String id = grade.getId();
            String name = grade.getName();
            if (id != null && name != null) {
                gradeMap.put(id, name);
            }
        }
        return gradeMap;
    }
}
