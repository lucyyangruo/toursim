package org.jeecg.shop.utils;

import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.Date;
import java.util.Random;

@Slf4j
@Component
public class OrderUtils {

    public static String geneOrderNo(String userId){
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        Random random = new Random();
        int rannum = (int) (random.nextDouble() * (9999 - 1000 + 1)) + 1000;
        int subStrLength = 8;
        int length = userId.length();
        String str;
        if (length >= subStrLength) {
            str = userId.substring(length - subStrLength, length);
        } else {
            str = String.format("%-" + subStrLength + "s", userId).replace(' ', '0');
        }
        return date + str + rannum;
    }
}
