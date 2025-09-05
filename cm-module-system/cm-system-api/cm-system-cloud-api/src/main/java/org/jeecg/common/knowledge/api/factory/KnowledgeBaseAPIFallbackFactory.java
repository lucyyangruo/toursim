package org.jeecg.common.knowledge.api.factory;

import org.jeecg.common.knowledge.api.IKnowledgeBaseAPI;
import org.jeecg.common.knowledge.api.fallback.KnowledgeBaseAPIFallback;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: SysBaseAPIFallbackFactory
 * @author: jeecg-boot
 */
@Component
public class KnowledgeBaseAPIFallbackFactory implements FallbackFactory<IKnowledgeBaseAPI> {

    @Override
    public IKnowledgeBaseAPI create(Throwable throwable) {
        KnowledgeBaseAPIFallback fallback = new KnowledgeBaseAPIFallback();
        fallback.setCause(throwable);
        return fallback;
    }
}
