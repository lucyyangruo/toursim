package org.jeecg.common.point.api.fallback;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.point.api.IPointBaseAPI;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * 进入fallback的方法 检查是否token未设置
 * @author: jeecg-boot
 */
@Slf4j
public class PointBaseAPIFallback implements IPointBaseAPI {

    @Setter
    private Throwable cause;


    @Override
    public void addPersonPoint(String userId, String source) {

    }
}
