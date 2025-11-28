package org.jeecg.modules.system.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.json.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.shop.api.IShopBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.ChannelParamInfoVO;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.system.vo.RechargeNotifyBizVO;
import org.jeecg.common.util.oConvertUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.modules.system.entity.CmCertificationInfo;
import org.jeecg.modules.system.service.ICmCertificationInfoService;
import org.jeecg.modules.system.service.ISysDictService;
import org.jeecg.modules.system.vo.OpenAccountNotifyVo;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: cm_certification_info
 * @Author: jeecg-boot
 * @Date:   2025-09-12
 * @Version: V1.0
 */
@Api(tags="cm_certification_info")
@RestController
@RequestMapping("/sys/system/cmCertificationInfo")
@Slf4j
public class CmCertificationInfoController extends JeecgController<CmCertificationInfo, ICmCertificationInfoService> {
	@Autowired
	private ICmCertificationInfoService cmCertificationInfoService;
	@Autowired
	private ISysDictService sysDictService;

	String[] roleCodes = {"tourist","merchant", "company"};
	@Autowired
	private List list;

	 /**
	 * 分页列表查询
	 *
	 * @param cmCertificationInfo
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_certification_info-分页列表查询")
	@ApiOperation(value="cm_certification_info-分页列表查询", notes="cm_certification_info-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmCertificationInfo>> queryPageList(CmCertificationInfo cmCertificationInfo,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmCertificationInfo> queryWrapper = QueryGenerator.initQueryWrapper(cmCertificationInfo, req.getParameterMap());
		LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		if (Arrays.asList(roleCodes).contains(user.getRoleCode())) {
			queryWrapper.lambda().eq(CmCertificationInfo::getCreateBy, user.getUsername());
		}
		Page<CmCertificationInfo> page = new Page<CmCertificationInfo>(pageNo, pageSize);
		IPage<CmCertificationInfo> pageList = cmCertificationInfoService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmCertificationInfo
	 * @return
	 */
	@AutoLog(value = "cm_certification_info-添加")
	@ApiOperation(value="cm_certification_info-添加", notes="cm_certification_info-添加")
	@RequiresPermissions("system:cm_certification_info:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmCertificationInfo cmCertificationInfo) {
		cmCertificationInfoService.saveInfo(cmCertificationInfo);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmCertificationInfo
	 * @return
	 */
	@AutoLog(value = "cm_certification_info-编辑")
	@ApiOperation(value="cm_certification_info-编辑", notes="cm_certification_info-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmCertificationInfo cmCertificationInfo) {
		cmCertificationInfoService.updateById(cmCertificationInfo);
		return Result.OK("编辑成功!");
	}

	/**
	 *  审批
	 *
	 * @param cmCertificationInfo
	 * @return
	 */
	@AutoLog(value = "cm_certification_info-审批")
	@ApiOperation(value="cm_certification_info-审批", notes="cm_certification_info-审批")
	@RequiresPermissions("system:cm_certification_info:approve")
	@RequestMapping(value = "/approve", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> approve(@RequestBody CmCertificationInfo cmCertificationInfo) {
		cmCertificationInfoService.approve(cmCertificationInfo);
		return Result.OK("审批成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_certification_info-通过id删除")
	@ApiOperation(value="cm_certification_info-通过id删除", notes="cm_certification_info-通过id删除")
	@RequiresPermissions("system:cm_certification_info:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmCertificationInfoService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_certification_info-批量删除")
	@ApiOperation(value="cm_certification_info-批量删除", notes="cm_certification_info-批量删除")
	@RequiresPermissions("system:cm_certification_info:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmCertificationInfoService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_certification_info-通过id查询")
	@ApiOperation(value="cm_certification_info-通过id查询", notes="cm_certification_info-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmCertificationInfo> queryById(@RequestParam(name="id",required=true) String id) {
		CmCertificationInfo cmCertificationInfo = cmCertificationInfoService.getById(id);
		if(cmCertificationInfo==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmCertificationInfo);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmCertificationInfo
    */
    @RequiresPermissions("system:cm_certification_info:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmCertificationInfo cmCertificationInfo) {
        return super.exportXls(request, cmCertificationInfo, CmCertificationInfo.class, "cm_certification_info");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("system:cm_certification_info:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmCertificationInfo.class);
    }

	 /**
	  * 已认证企业列表
	  */
	 @IgnoreAuth
	 @ApiOperation(value="已认证企业列表", notes="已认证企业列表")
	 @GetMapping(value = "/certifiedEnterpriseList")
	 public Result<IPage<CmCertificationInfo>> certifiedEnterpriseList(CmCertificationInfo certificationInfo,
											  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
											  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
		 return cmCertificationInfoService.certifiedEnterpriseList(certificationInfo, pageNo, pageSize);
	 }

	 /**
	  * 企业会员实名开户结果通知
	  * @return
	  */
	@PostMapping(value = "/openAccountNotify")
	public void openAccountNotify(@RequestBody String messageBody){
		JSONObject param = JSON.parseObject(messageBody);
		JSONObject bizData = param.getJSONObject("bizData");
		OpenAccountNotifyVo openAccountNotifyVo = JSON.parseObject(bizData.toJSONString(), OpenAccountNotifyVo.class);
		CmCertificationInfo certificationInfo = cmCertificationInfoService.getById(openAccountNotifyVo.getSignNum());
		CmCertificationInfo updateCertification = new CmCertificationInfo();
		if (oConvertUtils.isNotEmpty(certificationInfo)) {
			try {
				DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
				LocalDateTime dateTime = LocalDateTime.parse(openAccountNotifyVo.getAuditTime(), inputFormatter);
				DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
				updateCertification.setOpenAccountAuditTime(dateTime.format(outputFormatter));
			} catch (Exception e) {
				updateCertification.setOpenAccountAuditTime(openAccountNotifyVo.getAuditTime());
			}
			updateCertification.setId(certificationInfo.getId());
			if ("3".equals(openAccountNotifyVo.getAuditResult()) && oConvertUtils.isNotEmpty(openAccountNotifyVo.getRemark())) {
				updateCertification.setOpenAccountState(CommonConstant.OPEN_ACCOUNT_AUDIT_BH);
				updateCertification.setOpenAccountAuditResult(openAccountNotifyVo.getAuditResultMsg());
				updateCertification.setRemark(openAccountNotifyVo.getRemark());
			} else if ("2".equals(openAccountNotifyVo.getAuditResult())){
				updateCertification.setOpenAccountState(CommonConstant.OPEN_ACCOUNT_AUDIT_DBD);
			}
			cmCertificationInfoService.updateById(updateCertification);
		}
	}

	/**
	  * 企业会员实名开户结果通知
	  * @return
	  */
	@PostMapping(value = "/protocolSignCabllk")
	public void protocolSignCabllk(@RequestBody String messageBody){
		JSONObject param = JSON.parseObject(messageBody);
		String status = param.getJSONObject("bizData").get("withdrawAgreeStatus").toString();
		if("1".equals( status)){
			String signNum = param.getJSONObject("bizData").get("signNum").toString();
			CmCertificationInfo c = new CmCertificationInfo();
			c.setId(signNum);
			c.setOpenAccountState(CommonConstant.OPEN_ACCOUNT_AUDIT_SUCCESS);
			cmCertificationInfoService.updateById(c);
		}
	}


	 @GetMapping(value = "/querySysSignNum")
	 public String querySysSignNum() {
		 String signNum = "";
		 CmCertificationInfo cmCertificationInfo = cmCertificationInfoService.getOne(new LambdaQueryWrapper<CmCertificationInfo>()
				 .eq(CmCertificationInfo::getStoreType, 3)
				 .eq(CmCertificationInfo::getState, 10));
		 if (oConvertUtils.isNotEmpty(cmCertificationInfo)){
			 signNum = cmCertificationInfo.getId();
		 }
		 return signNum;
	 }

	 @GetMapping(value = "/queryMemberInfoByOpenAccountState")
	 public JSONObject queryMemberInfoByOpenAccountState(@RequestParam("certificationId")String certificationId){
		 CmCertificationInfo certificationInfo = cmCertificationInfoService.getById(certificationId);
		 JSONObject param = new JSONObject();
		 param.put("signNum", certificationId);
		 param.put("infoType", "1,4,5");
		 return param;
	 }

	 /**
	  * 资料补录结果通知
	  * @return
	  */
	 @PostMapping(value = "/memberInfoSupplementCallback")
	 public void memberInfoSupplementCallback(@RequestBody String messageBody){
		 JSONObject param = JSON.parseObject(messageBody);
		 String enterpriseCompareStatus = "";
		 String legalPersonCompareStatus = "";
		 JSONObject bizData = param.getJSONObject("bizData");
		 if (oConvertUtils.isNotEmpty(bizData)) {
			 Object enterpriseObj = bizData.get("enterpriseCompareResult");
			 Object legalPersonObj = bizData.get("legalPersonCompareResult");
			 if (oConvertUtils.isNotEmpty(enterpriseObj)) {
				 enterpriseCompareStatus = enterpriseObj.toString();
			 }
			 if (oConvertUtils.isNotEmpty(legalPersonObj)) {
				 legalPersonCompareStatus = legalPersonObj.toString();
			 }
		 }
		 if("1".equals( enterpriseCompareStatus) || "1".equals( legalPersonCompareStatus)){
			 String signNum = bizData.get("signNum").toString();
			 CmCertificationInfo c = new CmCertificationInfo();
			 c.setId(signNum);
			 c.setOpenAccountState(CommonConstant.OPEN_ACCOUNT_AUDIT_DBD);
			 cmCertificationInfoService.updateById(c);
		 }
	 }

	 /**
	  * 入驻审核进度
	  * @return
	  */
	 @GetMapping(value = "/entryProgress")
	 public Result<List<JSONObject>> entryProgress() {
		 List<JSONObject> result = new ArrayList<>();
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 List<CmCertificationInfo> certificationInfoList = cmCertificationInfoService.list(new LambdaQueryWrapper<CmCertificationInfo>().eq(CmCertificationInfo::getCreateBy,sysUser.getUsername()).orderByDesc(CmCertificationInfo::getCreateTime));
		 if (CollectionUtils.isEmpty(certificationInfoList)) {
			 return Result.error("未申请入驻");
		 }
		 for (CmCertificationInfo certificationInfo : certificationInfoList) {
			 JSONObject jsonObject = new JSONObject();
			 Map<String, String> statusTypeMap = sysDictService.queryDictItemsByCode("state").stream().collect(Collectors.toMap(DictModel::getValue, DictModel::getText));
			 Map<String, String> storeTypeMap = sysDictService.queryDictItemsByCode("store_type").stream().collect(Collectors.toMap(DictModel::getValue, DictModel::getText));
			 jsonObject = (JSONObject) JSON.toJSON(certificationInfo);
			 jsonObject.put("status_dictText", statusTypeMap.get(certificationInfo.getState()));
			 jsonObject.put("storeType_dictText", storeTypeMap.get(certificationInfo.getStoreType()));
			 result.add(jsonObject);
		 }
		 return Result.OK(result);
	 }

 }
