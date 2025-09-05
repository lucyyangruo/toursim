package org.jeecg.common.help.api.fallback;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.help.api.IHelpBaseAPI;

import java.util.Map;


/**
 * 进入fallback的方法 检查是否token未设置
 * @author: jeecg-boot
 */
@Slf4j
public class HelpBaseAPIFallback implements IHelpBaseAPI {

    @Setter
    private Throwable cause;

    @Override
    public Result queryBfActivityList(Integer pageNo, Integer pageSize) {
        return null;
    }

    @Override
    public Result queryBfActivityById(Map<String, Object> paramMap) {
        return null;
    }
}
