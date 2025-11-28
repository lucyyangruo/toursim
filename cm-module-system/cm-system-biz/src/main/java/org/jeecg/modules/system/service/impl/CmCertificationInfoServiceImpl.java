package org.jeecg.modules.system.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.shop.api.IShopBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.system.entity.CmCertificationInfo;
import org.jeecg.modules.system.entity.SysRole;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.entity.SysUserRole;
import org.jeecg.modules.system.mapper.CmCertificationInfoMapper;
import org.jeecg.modules.system.service.ICmCertificationInfoService;
import org.jeecg.modules.system.service.ISysRoleService;
import org.jeecg.modules.system.service.ISysUserRoleService;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.system.vo.OpenAccountNotifyVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.transaction.Transactional;

/**
 * @Description: cm_certification_info
 * @Author: jeecg-boot
 * @Date:   2025-09-12
 * @Version: V1.0
 */
@Service
public class CmCertificationInfoServiceImpl extends ServiceImpl<CmCertificationInfoMapper, CmCertificationInfo> implements ICmCertificationInfoService {

    @Autowired
    private CmCertificationInfoMapper cmCertificationInfoMapper;

    @Autowired
    private IShopBaseAPI shopBaseAPI;

    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private ISysUserRoleService sysUserRoleService;
    @Autowired
    private ISysRoleService sysRoleService;

    @Override
    @Transactional
    public void approve(CmCertificationInfo cmCertificationInfo) {
        if (CommonConstant.STATE_PASS.equals(cmCertificationInfo.getState())) {
            cmCertificationInfo.setRejectReason(null);

            CmCertificationInfo certificationInfo = cmCertificationInfoMapper.selectById(cmCertificationInfo.getId());
            SysUser user = sysUserService.getUserByName(certificationInfo.getCreateBy());
            SysUserRole sysUserRole  = new SysUserRole();
            sysUserRole.setUserId(user.getId());

            if ("store".equals(certificationInfo.getCertificationType())){
                CmCertificationInfo updateCertification = new CmCertificationInfo();
                updateCertification.setId(certificationInfo.getId());
                updateCertification.setOpenAccountState(CommonConstant.OPEN_ACCOUNT_AUDIT_DTJ);
                cmCertificationInfoMapper.updateById(updateCertification);
                sysUserRole.setRoleId(sysRoleService.getOne(new QueryWrapper<SysRole>().eq("role_code","merchant")).getId());
            }else{
                sysUserRole.setRoleId(sysRoleService.getOne(new QueryWrapper<SysRole>().eq("role_code","company")).getId());
            }
            sysUserRoleService.save(sysUserRole);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("id", user.getId());
            jsonObject.put("name", certificationInfo.getName());
            jsonObject.put("realName", certificationInfo.getContacts());
            jsonObject.put("linkName", certificationInfo.getContacts());
            jsonObject.put("linkPhone", certificationInfo.getTelephone());
            jsonObject.put("logo", certificationInfo.getLogo());
            jsonObject.put("address", certificationInfo.getContactAddress());
            jsonObject.put("businessId", certificationInfo.getBusinessLicense());
            jsonObject.put("description", certificationInfo.getIntroduction());
            jsonObject.put("storeType", certificationInfo.getStoreType());
            jsonObject.put("username", certificationInfo.getCreateBy());
            jsonObject.put("revenueSplit", certificationInfo.getRevenueSplit());
            jsonObject.put("signNum", certificationInfo.getId());

            shopBaseAPI.addSupplier(jsonObject);
        }
        this.updateById(cmCertificationInfo);


    }

    @Override
    public void saveInfo(CmCertificationInfo cmCertificationInfo) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmCertificationInfo ci = cmCertificationInfoMapper.selectOne(new LambdaQueryWrapper<CmCertificationInfo>().eq(CmCertificationInfo::getStoreType, 3));
        if (null != ci){
            if (ci.getStoreType().equals(cmCertificationInfo.getStoreType()))
            throw new RuntimeException("系统中已存在该平台数据");
        }
        CmCertificationInfo certificationInfo = cmCertificationInfoMapper.selectOne(new LambdaQueryWrapper<CmCertificationInfo>()
                .eq(CmCertificationInfo::getStoreType, cmCertificationInfo.getStoreType())
                .eq(CmCertificationInfo::getCreateBy, user.getUsername())
                .ne(CmCertificationInfo::getState, 20));
        if (null != certificationInfo){
            if ("01".equals(certificationInfo.getState()) || "10".equals(certificationInfo.getState())){
                throw new RuntimeException("已存在认证信息，不可重复提交");
            }
        }
        cmCertificationInfo.setId(IdWorker.getIdStr());
        cmCertificationInfo.setDelFlag(CommonConstant.DEL_FLAG_0);
        cmCertificationInfo.setState(CommonConstant.STATE_DEFAULT);
        cmCertificationInfo.setCreateBy(user.getUsername());
        cmCertificationInfoMapper.saveInfo(cmCertificationInfo);
    }

    /**
     * 已认证企业列表
     */
    @Override
    public Result<IPage<CmCertificationInfo>> certifiedEnterpriseList(CmCertificationInfo certificationInfo, Integer pageNo, Integer pageSize) {
        Page<CmCertificationInfo> page = new Page<>(pageNo, pageSize);
        IPage<CmCertificationInfo> pageList = this.baseMapper.certifiedEnterpriseList(page, certificationInfo);
        return Result.OK(pageList);
    }

}
