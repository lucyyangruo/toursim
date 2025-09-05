package org.jeecg.common.knowledge.api.fallback;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.knowledge.api.IKnowledgeBaseAPI;


/**
 * 进入fallback的方法 检查是否token未设置
 * @author: jeecg-boot
 */
@Slf4j
public class KnowledgeBaseAPIFallback implements IKnowledgeBaseAPI {

    @Setter
    private Throwable cause;


    @Override
    public Result queryCourseCategoryTreeList() {
        return null;
    }

    @Override
    public Result queryCourseList(Integer pageNo, Integer pageSize) {
        return null;
    }
}
