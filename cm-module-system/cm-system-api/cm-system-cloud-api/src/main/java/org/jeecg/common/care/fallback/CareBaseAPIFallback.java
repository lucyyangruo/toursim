package org.jeecg.common.care.fallback;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.care.ICareBaseAPI;
import org.jeecg.common.help.api.IHelpBaseAPI;

import java.util.Map;


/**
 * 进入fallback的方法 检查是否token未设置
 * @author: jeecg-boot
 */
@Slf4j
public class CareBaseAPIFallback implements ICareBaseAPI {

    @Setter
    private Throwable cause;


    @Override
    public Result<String> queryBfActivityList(String mobile) {
        return null;
    }
}
