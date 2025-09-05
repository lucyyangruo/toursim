package org.jeecg.common.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.constant.CommonConstant;

import java.util.List;

public class IPageUtil {

    public static <T> IPage<T> conversionPage(int pageNo, int pageSize, long count, List<T> list) {
        if (pageNo < 1) {
            pageNo = 1;
        }
        if (pageSize < 1) {
            pageSize = 10;
        }

        IPage<T> page = new Page<>(pageNo, pageSize);
        page.setTotal(count);
        page.setRecords(list);
        return page;
    }

    public static <T> IPage<T> conversionPageFromJson(JSONObject jsonObject, Class<T> clazz) {
        try {
            Integer pageNo = jsonObject.getInteger(CommonConstant.PAGE_NO);
            Integer pageSize = jsonObject.getInteger(CommonConstant.PAGE_SIZE);
            Long count = jsonObject.getLong(CommonConstant.COUNT);
            JSONArray ja = jsonObject.getJSONArray(CommonConstant.COLLECT);

            if (pageNo == null || pageSize == null || count == null || ja == null) {
                throw new IllegalArgumentException("JSON 数据中缺少必要的分页字段");
            }

            List<T> list = JSON.parseArray(ja.toJSONString(), clazz);
            return conversionPage(pageNo, pageSize, count, list);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JSON format for conversionPageFromJson: " + e.getMessage(), e);
        }
    }
}

