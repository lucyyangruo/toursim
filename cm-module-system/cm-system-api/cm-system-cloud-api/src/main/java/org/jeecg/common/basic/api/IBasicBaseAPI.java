package org.jeecg.common.basic.api;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.basic.api.factory.BasicBaseAPIFallbackFactory;
import org.jeecg.common.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 基础服务
 * @author hanbin
 * @date 2024/9/19 15:33
 */
@Component
@FeignClient(contextId = "basicRemoteApi", value = ServiceNameConstants.SERVICE_BASIC, fallbackFactory = BasicBaseAPIFallbackFactory.class)
public interface IBasicBaseAPI {

    /**
     * 查询养老机构列表
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/basic/api/queryInstitutionList")
    Result queryInstitutionList(@RequestParam("pageNo") Integer pageNo, @RequestParam("pageSize") Integer pageSize);

    /**
     * 通过养老机构id查询详情
     * @param institutionId
     * @return
     */
    @GetMapping("/basic/api/queryInstitutionById")
    Result queryInstitutionById(@RequestParam("institutionId") String institutionId);

    /**
     * 查询政策列表
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/basic/api/queryPolicyList")
    Result queryPolicyList(@RequestParam("pageNo") Integer pageNo, @RequestParam("pageSize") Integer pageSize);

    /**
     * 通过政策id查询详情
     * @param policyId
     * @return
     */
    @GetMapping("/basic/api/queryPolicyInfoById")
    Result queryPolicyInfoById(@RequestParam("policyId") String policyId);

    /**
     * 通过病人id查询详细信息
     * @param patientId
     * @return
     */
    @GetMapping("/basic/api/queryPatientInfoById")
    List<JSONObject> queryPatientInfoById(@RequestParam("patientID") String patientId);

    /**
     * 通过病人id查询详细信息-new
     * @param patientId
     * @return
     */
    @GetMapping("/basic/api/queryNewPatientInfoById")
    List<JSONObject> queryNewPatientInfoById(@RequestParam("patientID") String patientId);

    /**
     * 通过身份证查询病人信息（中医体质）
     * @param jsonObject
     * @return
     */
    @PostMapping("/basic/api/queryZYPatientInfoById")
    JSONObject queryZYPatientInfoById(@RequestBody JSONObject jsonObject);

    /**
     * 通过用户id查询老人信息
     * @return
     */
    @GetMapping(value = "/basic/person/queryPersonInfoByUserId")
    JSONObject queryPersonInfoByUserId(@RequestParam("userId") String userId);

    @PostMapping(value = "/basic/person/addPersonInfo")
    void addPersonInfo(JSONObject jsonObject);

    /**
     * 通过用户id查询亲属信息
     * @return
     */
    @GetMapping(value = "/basic/relative/queryRelativeByUserId")
    JSONObject queryRelativeByUserId(@RequestParam("userId") String userId);

    /**
     * 同步老人信息到商诚用户表
     */
    @GetMapping(value = "/basic/person/syncPersonInfoToShopUser")
    void syncPersonInfoToShopUser();

    /**
     * 同步亲属信息到商诚用户表
     */
    @GetMapping(value = "/basic/relative/syncRelativeInfoToShopUser")
    void syncRelativeInfoToShopUser();

    /**
     * 通过老人id查询老人信息
     * @return
     */
    @GetMapping(value = "/basic/person/queryPersonInfoByPersonId")
    JSONObject queryPersonInfoByPersonId(@RequestParam("personId") String personId);

    /**
     * 通过身份证id查询老人信息
     * @return
     */
    @PostMapping(value = "/basic/person/queryPersonInfoByIdCard")
    JSONObject queryPersonInfoByIdCard(JSONObject jsonObject);

    /**
     * 校验老人信息
     * @param jsonObject
     * @return
     */
    @PostMapping(value = "/basic/person/checkPersonByPhoneOrIdCard")
    JSONObject checkPersonByPhoneOrIdCard(JSONObject jsonObject);

    /**
     * 通过姓名和身份证校验老人或者子女是否存在
     * @param realName
     * @param cert
     * @return
     */
    @GetMapping(value = "/basic/person/checkPersonOrRelative")
    Boolean checkPersonOrRelative(@RequestParam("realName") String realName, @RequestParam("cert") String cert);
}
