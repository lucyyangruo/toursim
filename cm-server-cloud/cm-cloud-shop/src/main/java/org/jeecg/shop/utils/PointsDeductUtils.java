package org.jeecg.shop.utils;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.vo.PointsVo;
import org.jeecg.shop.vo.ProductBuyVo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Objects;

public class PointsDeductUtils {
    public static void setProductPoints(List<ProductBuyVo> productList, int maxPointsNumCount, int actualPointsNum, JSONObject jfVo)
    {
        // 计算实际积分抵扣数量
        setProductListPointsNum(productList, maxPointsNumCount, actualPointsNum);
        // 计算实际积分抵扣金额
        setProductListPointsMoney(productList, jfVo);
    }

    /**
     * 计算实际积分抵扣数量
     */
    private static void setProductListPointsNum(List<ProductBuyVo> productList, int maxPointsNumCount, int actualPointsNum)
    {
        DecimalFormat df = new DecimalFormat("0.00");
        double percent = Double.parseDouble(df.format((double)actualPointsNum/maxPointsNumCount));
        int totalNum = 0;
        for (int i=0;i<productList.size();i++) {
            if(i == productList.size() - 1){
                productList.get(i).setPointsNum(actualPointsNum - totalNum);
            }else{
                productList.get(i).setPointsNum((int)percent * productList.get(i).getMaxPointsNum());
                totalNum += productList.get(i).getPointsNum();
            }
        }
    }

    /**
     * 计算实际积分抵扣金额
     */
    private static void setProductListPointsMoney(List<ProductBuyVo> productList, JSONObject jfVo) {
        for (ProductBuyVo product:productList) {
            product.setPointsMoney(BigDecimal.valueOf(product.getPointsNum() * jfVo.getDoubleValue(ShopConstant.DISCOUNT_RATIO)).setScale(2, RoundingMode.DOWN));
        }
    }
}
