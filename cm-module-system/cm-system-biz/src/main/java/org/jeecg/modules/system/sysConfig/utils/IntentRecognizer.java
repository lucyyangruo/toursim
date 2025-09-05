package org.jeecg.modules.system.sysConfig.utils;

import org.jeecg.common.util.JieBaUtil;
import org.jeecg.modules.system.sysConfig.entity.Services;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class IntentRecognizer {
    // 定义服务列表
    private static final List<Services> services = new ArrayList<>() {{
        add(new Services(
            "健康监测",
            Arrays.asList("老人", "健康", "体检", "医生", "监测", "老年人", "护理"),
            "/pages/health_records/health_records",
                "xcx"
        ));
        add(new Services(
            "助餐服务",
            Arrays.asList("订餐", "外卖", "点餐", "吃饭", "菜单", "餐厅"),
            "https://www.wtxczx.com/shfw/#/onlineOrder",
                "h5"
        ));
        add(new Services(
            "生活服务",
            Arrays.asList("清洁", "打扫", "打扫卫生", "维修", "修", "保姆", "家政", "保洁"),
            "https://www.wtxczx.com/shfw/#/lifeService",
                "h5"
        ));
        add(new Services(
            "购物",
            Arrays.asList("购物", "商城", "购买", "商品", "下单", "买"),
            "https://www.wtxczx.com/h5/#/index",
                "h5"
        ));
    }};

    /**
     * 识别
     */
    public static HashMap<String, Object> getMatchingUrl(String text) {
        List<String> words = JieBaUtil.getSignaleWord(text);
        Services bestMatch = null;
        int maxMatches = 0;

        // 遍历所有服务，统计关键词匹配数
        for (Services service : services) {
            int matches = 0;
            for (String keyword : service.getKeywords()) {
                if (words.contains(keyword)) matches++;
            }

            // 选择匹配最多的服务
            if (matches > maxMatches) {
                maxMatches = matches;
                bestMatch = service;
            }
        }

        // 返回匹配结果或默认链接
        if (bestMatch != null) {
            HashMap<String, Object> map = new HashMap<>();
            map.put("urlLink", bestMatch.getUrl());
            map.put("urlType", bestMatch.getUrlType());
            map.put("info",  String.format("好的，为您切换到%s页面", bestMatch.getName()));
            return map;
        } else {
            return null;
        }
        // return (bestMatch != null) ? bestMatch.getUrl() : null;
    }

}
