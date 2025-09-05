package org.jeecg.common.basic.api.fallback;

import com.alibaba.fastjson.JSONObject;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.basic.api.IBasicBaseAPI;

import java.util.List;


/**
 * 进入fallback的方法 检查是否token未设置
 * @author: jeecg-boot
 */
@Slf4j
public class BasicBaseAPIFallback implements IBasicBaseAPI {

    @Setter
    private Throwable cause;


    @Override
    public Result queryInstitutionList(Integer pageNo, Integer pageSize) {
        return null;
    }

    @Override
    public Result queryInstitutionById(String institutionId) {
        return null;
    }

    @Override
    public Result queryPolicyList(Integer pageNo, Integer pageSize) {
        return null;
    }

    @Override
    public Result queryPolicyInfoById(String policyId) {
        return null;
    }

    @Override
    public List<JSONObject> queryPatientInfoById(String patientId) {
        return null;
    }

    @Override
    public List<JSONObject> queryNewPatientInfoById(String patientId) {
        return null;
    }

    @Override
    public JSONObject queryZYPatientInfoById(JSONObject jsonObject) {
        return null;
    }

    @Override
    public JSONObject queryPersonInfoByUserId(String userId) {
        return null;
    }

    @Override
    public void addPersonInfo(JSONObject jsonObject) {

    }

    @Override
    public JSONObject queryRelativeByUserId(String userId) {
        return null;
    }

    @Override
    public void syncPersonInfoToShopUser() {

    }

    @Override
    public void syncRelativeInfoToShopUser() {

    }

    @Override
    public JSONObject queryPersonInfoByPersonId(String personId) {
        return null;
    }

    @Override
    public JSONObject queryPersonInfoByIdCard(JSONObject jsonObject) {
        return null;
    }

    @Override
    public JSONObject checkPersonByPhoneOrIdCard(JSONObject jsonObject) {
        return null;
    }

    @Override
    public Boolean checkPersonOrRelative(String realName, String cert) {
        return null;
    }
}
