package org.jeecg.shop.api;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.basic.api.IBasicBaseAPI;
import org.jeecg.common.help.api.IHelpBaseAPI;
import org.jeecg.common.knowledge.api.IKnowledgeBaseAPI;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;


@RestController
@Api(tags="8. 门户API")
@RequestMapping("/portalApi")
public class PortalApi {

    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private IBasicBaseAPI basicBaseAPI;
    @Autowired
    private IHelpBaseAPI helpBaseAPI;
    @Autowired
    private IKnowledgeBaseAPI knowledgeBaseAPI;

    @GetMapping(value = "/queryAnnouncementList")
    @ApiOperation(value="分页查询通知公告列表", notes="分页查询通知公告列表")
    public Result queryAnnouncementList(@RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize){
        return sysBaseAPI.queryAnnouncementList(pageNo,pageSize);
    }

    @GetMapping(value = "/queryInstitutionList")
    @ApiOperation(value="分页查询养老机构列表", notes="分页查询养老机构列表")
    public Result queryInstitutionList(@RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize){
        return basicBaseAPI.queryInstitutionList(pageNo,pageSize);
    }

    @GetMapping(value = "/queryInstitutionById")
    @ApiOperation(value="通过养老机构id查询详情", notes="通过养老机构id查询详情")
    public Result queryInstitutionById(@RequestParam("institutionId") String institutionId){
        return basicBaseAPI.queryInstitutionById(institutionId);
    }

    @GetMapping(value = "/queryPolicyList")
    @ApiOperation(value="分页查询政策列表", notes="分页查询政策列表")
    public Result queryPolicyList(@RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize){
        return basicBaseAPI.queryPolicyList(pageNo,pageSize);
    }

    @GetMapping(value = "/queryPolicyInfoById")
    @ApiOperation(value="通过政策id查询详情", notes="通过政策id查询详情")
    public Result queryPolicyInfoById(@RequestParam("policyId") String policyId){
        return basicBaseAPI.queryPolicyInfoById(policyId);
    }

    @GetMapping(value = "/queryBfActivityList")
    @ApiOperation(value="分页查询帮扶活动列表", notes="分页查询帮扶活动列表")
    public Result queryBfActivityList(@RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize){
        return helpBaseAPI.queryBfActivityList(pageNo,pageSize);
    }

    @GetMapping(value = "/queryBfActivityById")
    @ApiOperation(value="通过活动Id查询详情", notes="通过活动Id查询详情")
    public Result queryBfActivityById(@RequestParam Map<String, Object> paramMap){
        return helpBaseAPI.queryBfActivityById(paramMap);
    }

    @GetMapping(value = "/queryCourseCategoryTreeList")
    @ApiOperation(value="查询微课分类树形数据", notes="查询微课分类树形数据")
    public Result queryCourseCategoryTreeList(){
        return knowledgeBaseAPI.queryCourseCategoryTreeList();
    }

    @GetMapping(value = "/queryCourseList")
    @ApiOperation(value="分页查询微课列表", notes="分页查询微课列表")
    public Result queryCourseList(@RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize){
        return knowledgeBaseAPI.queryCourseList(pageNo,pageSize);
    }

}
