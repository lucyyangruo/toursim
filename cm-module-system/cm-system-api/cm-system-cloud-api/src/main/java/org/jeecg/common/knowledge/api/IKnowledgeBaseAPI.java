package org.jeecg.common.knowledge.api;

import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.ServiceNameConstants;
import org.jeecg.common.knowledge.api.factory.KnowledgeBaseAPIFallbackFactory;
import org.jeecg.common.system.vo.CmShopAppWxModel;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 知识共享服务
 * @author hanbin
 * @date 2024/9/19 15:33
 */
@Component
@FeignClient(contextId = "knowledgeRemoteApi", value = ServiceNameConstants.SERVICE_KNOWLEDGE, fallbackFactory = KnowledgeBaseAPIFallbackFactory.class)
public interface IKnowledgeBaseAPI {


    /**
     * 查询微课分类树形数据
     * @return
     */
    @GetMapping("/knowledgeApi/queryCourseCategoryTreeList")
    Result queryCourseCategoryTreeList();

    /**
     * 查询微课列表
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/knowledgeApi/queryCourseList")
    Result queryCourseList(@RequestParam("pageNo") Integer pageNo, @RequestParam("pageSize") Integer pageSize);


}
