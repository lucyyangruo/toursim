package org.jeecg.exterior.service;

import org.jeecg.exterior.params.*;
import org.jeecg.exterior.vo.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 会员API
 */
public interface ICmMemberApi {
    //企业会员实名开户
    CmEnterpriseMemberVo openAnAccount(CmEnterpriseRealNameParam param);
    //文件上传接口
    CmMemberUploadVo payUpload(MultipartFile file, String fileType);
    //会员资料补录
    CmEnterpriseMemberVo memberInfoSupplement(CmMemberInfoSupplementParam param);
    //线上协议签约
    CmProtocolSignVo protocolSign(CmProtocolSignParam param);
    //会员信息查询
    CmMemberInfoVo queryMemberInfo(CmMemberInfoParam param);
    //会员绑定手机号申请
    CmApplyBindPhoneVo applyBindPhone(CmApplyBindPhoneParam param);
    //确认绑定/解绑手机号
    CmConfirmPhoneBindingVo confirmPhoneBinding(CmConfirmPhoneBindingParam param);
    //会员解绑手机号申请
    CmApplyUnBindPhoneVo applyUnbindPhone(CmApplyUnBindPhoneParam param);
}
