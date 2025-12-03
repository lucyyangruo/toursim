package org.jeecg.modules.system.controller;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.exceptions.ClientException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.text.StringEscapeUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.basic.api.IBasicBaseAPI;
import org.jeecg.common.care.ICareBaseAPI;
import org.jeecg.common.constant.CacheConstant;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.common.constant.enums.DySmsEnum;
import org.jeecg.common.shop.api.IShopBaseAPI;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.system.vo.*;
import org.jeecg.common.util.*;
import org.jeecg.common.util.encryption.EncryptedString;
import org.jeecg.config.JeecgBaseConfig;
import org.jeecg.modules.base.service.BaseCommonService;
import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.entity.SysRoleIndex;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.model.AppWxModel;
import org.jeecg.modules.system.model.SysLoginModel;
import org.jeecg.modules.system.service.*;
import org.jeecg.modules.system.service.impl.SysBaseApiImpl;
import org.jeecg.modules.system.util.AppWxUtils;
import org.jeecg.modules.system.util.RandImageUtil;
import org.jeecg.modules.system.util.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.Serializable;
import java.util.*;
import java.util.regex.Pattern;

import static org.jeecg.modules.cas.util.CasServiceUtil.createHttpClientWithNoSsl;
import static org.jeecg.modules.cas.util.CasServiceUtil.readResponse;

/**
 * @Author scott
 * @since 2018-12-17
 */
@RestController
@RequestMapping("/sys")
@Api(tags="用户登录")
@Slf4j
public class LoginController {
	@Autowired
	private ISysUserService sysUserService;
	@Autowired
	private ISysPermissionService sysPermissionService;
	@Autowired
	private SysBaseApiImpl sysBaseApi;
	@Autowired
	private ISysLogService logService;
	@Autowired
    private RedisUtil redisUtil;
	@Autowired
    private ISysDepartService sysDepartService;
	@Autowired
    private ISysDictService sysDictService;
	@Resource
	private BaseCommonService baseCommonService;
	@Autowired
	private JeecgBaseConfig jeecgBaseConfig;
	@Autowired
	private ISysBaseAPI sysBaseAPI;
	@Autowired
	private IShopBaseAPI shopBaseAPI;
	@Lazy
	@Autowired
	private WxMaService wxMaService;
	@Autowired
	private RedisTemplate redisTemplate;
	@Autowired
	private IBasicBaseAPI basicBaseAPI;
	@Autowired
	private ICareBaseAPI careBaseAPI;


	@Lazy
	@Autowired
	private AppWxUtils appWxUtils;

	private final String BASE_CHECK_CODES = "qwertyuiplkjhgfdsazxcvbnmQWERTYUPLKJHGFDSAZXCVBNM1234567890";

	@ApiOperation("登录接口")
	@RequestMapping(value = "/login", method = RequestMethod.POST)
	public Result<JSONObject> login(@RequestBody SysLoginModel sysLoginModel, HttpServletRequest request){
		Result<JSONObject> result = new Result<JSONObject>();
		String username = sysLoginModel.getUsername();
		String password = sysLoginModel.getPassword();
		if(isLoginFailOvertimes(username)){
			return result.error500("该用户登录失败次数过多，请于10分钟后再次登录！");
		}

//		// step.1 验证码check
//        String captcha = sysLoginModel.getCaptcha();
//        if(captcha==null){
//            result.error500("验证码无效");
//            return result;
//        }
//        String lowerCaseCaptcha = captcha.toLowerCase();
//		// 加入密钥作为混淆，避免简单的拼接，被外部利用，用户自定义该密钥即可
//        String origin = lowerCaseCaptcha+sysLoginModel.getCheckKey()+jeecgBaseConfig.getSignatureSecret();
//		String realKey = Md5Util.md5Encode(origin, "utf-8");
//		Object checkCode = redisUtil.get(realKey);
//		//当进入登录页时，有一定几率出现验证码错误 #1714
//		if(checkCode==null || !checkCode.toString().equals(lowerCaseCaptcha)) {
//            log.warn("验证码错误，key= {} , Ui checkCode= {}, Redis checkCode = {}", sysLoginModel.getCheckKey(), lowerCaseCaptcha, checkCode);
//			result.error500("验证码错误");
//			// 改成特殊的code 便于前端判断
//			result.setCode(HttpStatus.PRECONDITION_FAILED.value());
//			return result;
//		}

		// step.2 校验用户是否存在且有效
		LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(SysUser::getUsername,username);
		SysUser sysUser = sysUserService.getOne(queryWrapper);
		result = sysUserService.checkUserIsEffective(sysUser);
		if(!result.isSuccess()) {
			return result;
		}

		// step.3 校验用户名或密码是否正确
		String userpassword = PasswordUtil.encrypt(username, password, sysUser.getSalt());
		String syspassword = sysUser.getPassword();
		if (!syspassword.equals(userpassword)) {
			addLoginFailOvertimes(username);
			result.error500("用户名或密码错误");
			return result;
		}

		// step.4  登录成功获取用户信息
		userInfo(sysUser, result, request);

		// step.5  登录成功删除验证码
//		redisUtil.del(realKey);
		redisUtil.del(CommonConstant.LOGIN_FAIL + username);

		// step.6  记录用户登录日志
		LoginUser loginUser = new LoginUser();
		BeanUtils.copyProperties(sysUser, loginUser);
		baseCommonService.addLog("用户名: " + username + ",登录成功！", CommonConstant.LOG_TYPE_1, null,loginUser);
		return result;
	}


	/**
	 * 【vue3专用】获取用户信息
	 */
	@GetMapping("/user/getUserInfo")
	public Result<JSONObject> getUserInfo(HttpServletRequest request){
		long start = System.currentTimeMillis();
		Result<JSONObject> result = new Result<JSONObject>();
		String  username = JwtUtil.getUserNameByToken(request);
		if(oConvertUtils.isNotEmpty(username)) {
			// 根据用户名查询用户信息
			SysUser sysUser = sysUserService.getUserByName(username);
			JSONObject obj=new JSONObject();
			log.info("1 获取用户信息耗时（用户基础信息）" + (System.currentTimeMillis() - start) + "毫秒");

			//update-begin---author:scott ---date:2022-06-20  for：vue3前端，支持自定义首页-----------
			String vue3Version = request.getHeader(CommonConstant.VERSION);
			//update-begin---author:liusq ---date:2022-06-29  for：接口返回值修改，同步修改这里的判断逻辑-----------
			SysRoleIndex roleIndex = sysUserService.getDynamicIndexByUserRole(username, vue3Version);
			if (oConvertUtils.isNotEmpty(vue3Version) && roleIndex != null && oConvertUtils.isNotEmpty(roleIndex.getUrl())) {
				String homePath = roleIndex.getUrl();
				if (!homePath.startsWith(SymbolConstant.SINGLE_SLASH)) {
					homePath = SymbolConstant.SINGLE_SLASH + homePath;
				}
				sysUser.setHomePath(homePath);
			}
			List<String> roles = sysBaseAPI.getRolesByUserId(sysUser.getId());
			//如果是门店，则赋值商户id
			if(roles.contains("storeUser")){
				Result<CmLiveServeProviderModel> rs = shopBaseAPI.getSupplierIdById(sysUser.getId());
				if (oConvertUtils.isNotEmpty(rs.getResult())){
					sysUser.setSupplierId(rs.getResult().getSupplierId());
				}
			}else{
				sysUser.setSupplierId(sysUser.getId());
			}
			//update-begin---author:liusq ---date:2022-06-29  for：接口返回值修改，同步修改这里的判断逻辑-----------
			//update-end---author:scott ---date::2022-06-20  for：vue3前端，支持自定义首页--------------
			log.info("2 获取用户信息耗时 (首页面配置)" + (System.currentTimeMillis() - start) + "毫秒");

			obj.put("userInfo",sysUser);
			obj.put("sysAllDictItems", sysDictService.queryAllDictItems());
			log.info("3 获取用户信息耗时 (字典数据)" + (System.currentTimeMillis() - start) + "毫秒");

			result.setResult(obj);
			result.success("");
		}
		log.info("end 获取用户信息耗时 " + (System.currentTimeMillis() - start) + "毫秒");
		return result;

	}

	/**
	 * 退出登录
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value = "/logout")
	public Result<Object> logout(HttpServletRequest request,HttpServletResponse response) {
		//用户退出逻辑
	    String token = request.getHeader(CommonConstant.X_ACCESS_TOKEN);
	    if(oConvertUtils.isEmpty(token)) {
	    	return Result.error("退出登录失败！");
	    }
	    String username = JwtUtil.getUsername(token);
		LoginUser sysUser = sysBaseApi.getUserByName(username);
	    if(sysUser!=null) {
			//update-begin--Author:wangshuai  Date:20200714  for：登出日志没有记录人员
			baseCommonService.addLog("用户名: "+sysUser.getRealname()+",退出成功！", CommonConstant.LOG_TYPE_1, null,sysUser);
			//update-end--Author:wangshuai  Date:20200714  for：登出日志没有记录人员
	    	log.info(" 用户名:  "+sysUser.getRealname()+",退出成功！ ");
	    	//清空用户登录Token缓存
	    	redisUtil.del(CommonConstant.PREFIX_USER_TOKEN + token);
	    	//清空用户登录Shiro权限缓存
			redisUtil.del(CommonConstant.PREFIX_USER_SHIRO_CACHE + sysUser.getId());
			//清空用户的缓存信息（包括部门信息），例如sys:cache:user::<username>
			redisUtil.del(String.format("%s::%s", CacheConstant.SYS_USERS_CACHE, sysUser.getUsername()));
			//调用shiro的logout
			SecurityUtils.getSubject().logout();
	    	return Result.ok("退出登录成功！");
	    }else {
	    	return Result.error("Token无效!");
	    }
	}

	/**
	 * 获取访问量
	 * @return
	 */
	@GetMapping("loginfo")
	public Result<JSONObject> loginfo() {
		Result<JSONObject> result = new Result<JSONObject>();
		JSONObject obj = new JSONObject();
		//update-begin--Author:zhangweijian  Date:20190428 for：传入开始时间，结束时间参数
		// 获取一天的开始和结束时间
		Calendar calendar = new GregorianCalendar();
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		Date dayStart = calendar.getTime();
		calendar.add(Calendar.DATE, 1);
		Date dayEnd = calendar.getTime();
		// 获取系统访问记录
		Long totalVisitCount = logService.findTotalVisitCount();
		obj.put("totalVisitCount", totalVisitCount);
		Long todayVisitCount = logService.findTodayVisitCount(dayStart,dayEnd);
		obj.put("todayVisitCount", todayVisitCount);
		Long todayIp = logService.findTodayIp(dayStart,dayEnd);
		//update-end--Author:zhangweijian  Date:20190428 for：传入开始时间，结束时间参数
		obj.put("todayIp", todayIp);
		result.setResult(obj);
		result.success("登录成功");
		return result;
	}

	/**
	 * 获取访问量
	 * @return
	 */
	@GetMapping("/visitInfo")
	public Result<List<Map<String,Object>>> visitInfo() {
		Result<List<Map<String,Object>>> result = new Result<List<Map<String,Object>>>();
		Calendar calendar = new GregorianCalendar();
		calendar.set(Calendar.HOUR_OF_DAY,0);
        calendar.set(Calendar.MINUTE,0);
        calendar.set(Calendar.SECOND,0);
        calendar.set(Calendar.MILLISECOND,0);
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        Date dayEnd = calendar.getTime();
        calendar.add(Calendar.DAY_OF_MONTH, -7);
        Date dayStart = calendar.getTime();
        List<Map<String,Object>> list = logService.findVisitCount(dayStart, dayEnd);
		result.setResult(oConvertUtils.toLowerCasePageList(list));
		return result;
	}


	/**
	 * 登陆成功选择用户当前部门
	 * @param user
	 * @return
	 */
	@RequestMapping(value = "/selectDepart", method = RequestMethod.PUT)
	public Result<JSONObject> selectDepart(@RequestBody SysUser user) {
		Result<JSONObject> result = new Result<JSONObject>();
		String username = user.getUsername();
		if(oConvertUtils.isEmpty(username)) {
			LoginUser sysUser = (LoginUser)SecurityUtils.getSubject().getPrincipal();
			username = sysUser.getUsername();
		}

		//获取登录部门
		String orgCode= user.getOrgCode();
		//获取登录租户
		Integer tenantId = user.getLoginTenantId();
		//设置用户登录部门和登录租户
		this.sysUserService.updateUserDepart(username, orgCode,tenantId);
		SysUser sysUser = sysUserService.getUserByName(username);
		JSONObject obj = new JSONObject();
		obj.put("userInfo", sysUser);
		result.setResult(obj);
		return result;
	}

	/**
	 * 短信登录接口
	 *
	 * @param jsonObject
	 * @return
	 */
	@PostMapping(value = "/sms")
	public Result<String> sms(@RequestBody JSONObject jsonObject,HttpServletRequest request) {
		Result<String> result = new Result<String>();
		String clientIp = IpUtils.getIpAddr(request);
		String mobile = jsonObject.get("mobile").toString();
		//手机号模式 登录模式: "2"  注册模式: "1"
		String smsmode=jsonObject.get("smsmode").toString();
		log.info("-------- IP:{}, 手机号：{}，获取绑定验证码", clientIp, mobile);

		if(oConvertUtils.isEmpty(mobile)){
			result.setMessage("手机号不允许为空！");
			result.setSuccess(false);
			return result;
		}

		//update-begin-author:taoyan date:2022-9-13 for: VUEN-2245 【漏洞】发现新漏洞待处理20220906
		String redisKey = CommonConstant.PHONE_REDIS_KEY_PRE+mobile;
		Object object = redisUtil.get(redisKey);
		//update-end-author:taoyan date:2022-9-13 for: VUEN-2245 【漏洞】发现新漏洞待处理20220906

		if (object != null) {
			result.setMessage("验证码10分钟内，仍然有效！");
			result.setSuccess(false);
			return result;
		}

		//-------------------------------------------------------------------------------------
		//增加 check防止恶意刷短信接口
		if(!DySmsLimit.canSendSms(clientIp)){
			log.warn("--------[警告] IP地址:{}, 短信接口请求太多-------", clientIp);
			result.setMessage("短信接口请求太多，请稍后再试！");
			result.setCode(CommonConstant.PHONE_SMS_FAIL_CODE);
			result.setSuccess(false);
			return result;
		}
		//-------------------------------------------------------------------------------------

		//随机数
		String captcha = RandomUtil.randomNumbers(6);
		JSONObject obj = new JSONObject();
    	obj.put("code", captcha);
		try {
			boolean b = false;
			//注册模板
			if (CommonConstant.SMS_TPL_TYPE_1.equals(smsmode)) {
				SysUser sysUser = sysUserService.getUserByPhone(mobile);
				if(sysUser!=null) {
					result.error500(" 手机号已经注册，请直接登录！");
					baseCommonService.addLog("手机号已经注册，请直接登录！", CommonConstant.LOG_TYPE_1, null);
					return result;
				}
				b = DySmsHelper.sendSms(mobile, obj, DySmsEnum.REGISTER_TEMPLATE_CODE);
			}else {
				//登录模式，校验用户有效性
				SysUser sysUser = sysUserService.getUserByPhone(mobile);
				result = sysUserService.checkUserIsEffective(sysUser);
				if(!result.isSuccess()) {
					String message = result.getMessage();
					String userNotExist="该用户不存在，请注册";
					if(userNotExist.equals(message)){
						result.error500("该用户不存在或未绑定手机号");
					}
					return result;
				}

				/**
				 * smsmode 短信模板方式  0 .登录模板、1.注册模板、2.忘记密码模板
				 */
				if (CommonConstant.SMS_TPL_TYPE_0.equals(smsmode)) {
					//登录模板
					b = DySmsHelper.sendSms(mobile, obj, DySmsEnum.LOGIN_TEMPLATE_CODE);
				} else if(CommonConstant.SMS_TPL_TYPE_2.equals(smsmode)) {
					//忘记密码模板
					b = DySmsHelper.sendSms(mobile, obj, DySmsEnum.FORGET_PASSWORD_TEMPLATE_CODE);
				}
			}

			if (b == false) {
				result.setMessage("短信验证码发送失败,请稍后重试");
				result.setSuccess(false);
				return result;
			}

			//update-begin-author:taoyan date:2022-9-13 for: VUEN-2245 【漏洞】发现新漏洞待处理20220906
			//验证码10分钟内有效
			redisUtil.set(redisKey, captcha, 600);
			//update-end-author:taoyan date:2022-9-13 for: VUEN-2245 【漏洞】发现新漏洞待处理20220906

			//update-begin--Author:scott  Date:20190812 for：issues#391
			//result.setResult(captcha);
			//update-end--Author:scott  Date:20190812 for：issues#391
			result.setSuccess(true);

		} catch (ClientException e) {
			e.printStackTrace();
			result.error500(" 短信接口未配置，请联系管理员！");
			return result;
		}
		return result;
	}


	/**
	 * 手机号登录接口
	 *
	 * @param jsonObject
	 * @return
	 */
	@ApiOperation("手机号登录接口")
	@PostMapping("/phoneLogin")
	public Result<JSONObject> phoneLogin(@RequestBody JSONObject jsonObject, HttpServletRequest request) {
		Result<JSONObject> result = new Result<JSONObject>();
		String phone = jsonObject.getString("mobile");
		//update-begin-author:taoyan date:2022-11-7 for: issues/4109 平台用户登录失败锁定用户
		if(isLoginFailOvertimes(phone)){
			return result.error500("该用户登录失败次数过多，请于10分钟后再次登录！");
		}
		//update-end-author:taoyan date:2022-11-7 for: issues/4109 平台用户登录失败锁定用户
		//校验用户有效性
		SysUser sysUser = sysUserService.getUserByPhone(phone);
		result = sysUserService.checkUserIsEffective(sysUser);
		if(!result.isSuccess()) {
			return result;
		}

		String smscode = jsonObject.getString("captcha");

		//update-begin-author:taoyan date:2022-9-13 for: VUEN-2245 【漏洞】发现新漏洞待处理20220906
		String redisKey = CommonConstant.PHONE_REDIS_KEY_PRE+phone;
		Object code = redisUtil.get(redisKey);
		//update-end-author:taoyan date:2022-9-13 for: VUEN-2245 【漏洞】发现新漏洞待处理20220906

		if (!smscode.equals(code)) {
			//update-begin-author:taoyan date:2022-11-7 for: issues/4109 平台用户登录失败锁定用户
			addLoginFailOvertimes(phone);
			//update-end-author:taoyan date:2022-11-7 for: issues/4109 平台用户登录失败锁定用户
			return Result.error("手机验证码错误");
		}
		//用户信息
		userInfo(sysUser, result, request);
		//添加日志
		baseCommonService.addLog("用户名: " + sysUser.getUsername() + ",登录成功！", CommonConstant.LOG_TYPE_1, null);

		return result;
	}


	/**
	 * 用户信息
	 *
	 * @param sysUser
	 * @param result
	 * @return
	 */
	private Result<JSONObject> userInfo(SysUser sysUser, Result<JSONObject> result, HttpServletRequest request) {
		String username = sysUser.getUsername();
		String syspassword = sysUser.getPassword();
		// 获取用户部门信息
		JSONObject obj = new JSONObject(new LinkedHashMap<>());

		//1.生成token
		String token = JwtUtil.sign(username, syspassword);
		// 设置token缓存有效时间
		redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token);
		redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN + token, JwtUtil.EXPIRE_TIME * 2 / 1000);
		obj.put("token", token);

		//2.设置登录租户
		Result<JSONObject> loginTenantError = sysUserService.setLoginTenant(sysUser, obj, username,result);
		if (loginTenantError != null) {
			return loginTenantError;
		}

		sysUserService.setLoginRole(sysUser,obj);

		//3.设置登录用户信息
		obj.put("userInfo", sysUser);

		//4.设置登录部门
		List<SysDepart> departs = sysDepartService.queryUserDeparts(sysUser.getId());
		obj.put("departs", departs);
		if (departs == null || departs.size() == 0) {
			obj.put("multi_depart", 0);
		} else if (departs.size() == 1) {
			sysUserService.updateUserDepart(username, departs.get(0).getOrgCode(),null);
			obj.put("multi_depart", 1);
		} else {
			//查询当前是否有登录部门
			// update-begin--Author:wangshuai Date:20200805 for：如果用戶为选择部门，数据库为存在上一次登录部门，则取一条存进去
			SysUser sysUserById = sysUserService.getById(sysUser.getId());
			if(oConvertUtils.isEmpty(sysUserById.getOrgCode())){
				sysUserService.updateUserDepart(username, departs.get(0).getOrgCode(),null);
			}
			// update-end--Author:wangshuai Date:20200805 for：如果用戶为选择部门，数据库为存在上一次登录部门，则取一条存进去
			obj.put("multi_depart", 2);
		}

		//update-begin---author:scott ---date:2024-01-05  for：【QQYUN-7802】前端在登录时加载了两次数据字典，建议优化下，避免数据字典太多时可能产生的性能问题 #956---
		// login接口，在vue3前端下不加载字典数据，vue2下加载字典
		String vue3Version = request.getHeader(CommonConstant.VERSION);
		if(oConvertUtils.isEmpty(vue3Version)){
			obj.put("sysAllDictItems", sysDictService.queryAllDictItems());
		}
		//end-begin---author:scott ---date:2024-01-05  for：【QQYUN-7802】前端在登录时加载了两次数据字典，建议优化下，避免数据字典太多时可能产生的性能问题 #956---

		result.setResult(obj);
		result.success("登录成功");
		return result;
	}

	/**
	 * 获取加密字符串
	 * @return
	 */
	@GetMapping(value = "/getEncryptedString")
	public Result<Map<String,String>> getEncryptedString(){
		Result<Map<String,String>> result = new Result<Map<String,String>>();
		Map<String,String> map = new HashMap(5);
		map.put("key", EncryptedString.key);
		map.put("iv",EncryptedString.iv);
		result.setResult(map);
		return result;
	}

	/**
	 * 后台生成图形验证码 ：有效
	 * @param response
	 * @param key
	 */
	@ApiOperation("获取验证码")
	@GetMapping(value = "/randomImage/{key}")
	public Result<String> randomImage(HttpServletResponse response,@PathVariable("key") String key){
		Result<String> res = new Result<String>();
		try {
			//生成验证码
			String code = RandomUtil.randomString(BASE_CHECK_CODES,4);
			//存到redis中
			String lowerCaseCode = code.toLowerCase();

			//update-begin-author:taoyan date:2022-9-13 for: VUEN-2245 【漏洞】发现新漏洞待处理20220906
			// 加入密钥作为混淆，避免简单的拼接，被外部利用，用户自定义该密钥即可
			String origin = lowerCaseCode+key+jeecgBaseConfig.getSignatureSecret();
			String realKey = Md5Util.md5Encode(origin, "utf-8");
			//update-end-author:taoyan date:2022-9-13 for: VUEN-2245 【漏洞】发现新漏洞待处理20220906

			redisUtil.set(realKey, lowerCaseCode, 60);
			log.info("获取验证码，Redis key = {}，checkCode = {}", realKey, code);
			//返回前端
			String base64 = RandImageUtil.generate(code);
			res.setSuccess(true);
			res.setResult(base64);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			res.error500("获取验证码失败,请检查redis配置!");
			return res;
		}
		return res;
	}

	/**
	 * 切换菜单表为vue3的表
	 */
	@RequiresRoles({"admin"})
	@GetMapping(value = "/switchVue3Menu")
	public Result<String> switchVue3Menu(HttpServletResponse response) {
		Result<String> res = new Result<String>();
		sysPermissionService.switchVue3Menu();
		return res;
	}

	/**
	 * app登录
	 * @param sysLoginModel
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value = "/mLogin", method = RequestMethod.POST)
	public Result<JSONObject> mLogin(@RequestBody SysLoginModel sysLoginModel) throws Exception {
		Result<JSONObject> result = new Result<JSONObject>();
		String username = sysLoginModel.getUsername();
		String password = sysLoginModel.getPassword();
		JSONObject obj = new JSONObject();

		//update-begin-author:taoyan date:2022-11-7 for: issues/4109 平台用户登录失败锁定用户
		if(isLoginFailOvertimes(username)){
			return result.error500("该用户登录失败次数过多，请于10分钟后再次登录！");
		}
		//update-end-author:taoyan date:2022-11-7 for: issues/4109 平台用户登录失败锁定用户
		//1. 校验用户是否有效
		SysUser sysUser = sysUserService.getUserByName(username);
		result = sysUserService.checkUserIsEffective(sysUser);
		if(!result.isSuccess()) {
			return result;
		}

		//2. 校验用户名或密码是否正确
		String userpassword = PasswordUtil.encrypt(username, password, sysUser.getSalt());
		String syspassword = sysUser.getPassword();
		if (!syspassword.equals(userpassword)) {
			//update-begin-author:taoyan date:2022-11-7 for: issues/4109 平台用户登录失败锁定用户
			addLoginFailOvertimes(username);
			//update-end-author:taoyan date:2022-11-7 for: issues/4109 平台用户登录失败锁定用户
			result.error500("用户名或密码错误");
			return result;
		}

		//3.设置登录部门
		String orgCode = sysUser.getOrgCode();
		if(oConvertUtils.isEmpty(orgCode)) {
			//如果当前用户无选择部门 查看部门关联信息

			List<SysDepart> departs = sysDepartService.queryUserDeparts(sysUser.getId());
			//update-begin-author:taoyan date:20220117 for: JTC-1068【app】新建用户，没有设置部门及角色，点击登录提示暂未归属部，一直在登录页面 使用手机号登录 可正常
			if (departs == null || departs.size() == 0) {
				/*result.error500("用户暂未归属部门,不可登录!");

				return result;*/
			}else{
				orgCode = departs.get(0).getOrgCode();
				sysUser.setOrgCode(orgCode);
				this.sysUserService.updateUserDepart(username, orgCode,null);
			}
			//update-end-author:taoyan date:20220117 for: JTC-1068【app】新建用户，没有设置部门及角色，点击登录提示暂未归属部，一直在登录页面 使用手机号登录 可正常
		}

		//4. 设置登录租户
		Result<JSONObject> loginTenantError = sysUserService.setLoginTenant(sysUser, obj, username, result);
		if (loginTenantError != null) {
			return loginTenantError;
		}

		//5. 设置登录用户信息
		obj.put("userInfo", sysUser);

		//6. 生成token
		String token = JwtUtil.sign(username, syspassword);
		// 设置超时时间
		redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token);
		redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN + token, JwtUtil.EXPIRE_TIME*2 / 1000);

		//token 信息
		obj.put("token", token);
		result.setResult(obj);
		result.setSuccess(true);
		result.setCode(200);
		baseCommonService.addLog("用户名: " + username + ",登录成功[移动端]！", CommonConstant.LOG_TYPE_1, null);
		return result;
	}

	/**
	 * 图形验证码
	 * @param sysLoginModel
	 * @return
	 */
	@RequestMapping(value = "/checkCaptcha", method = RequestMethod.POST)
	public Result<?> checkCaptcha(@RequestBody SysLoginModel sysLoginModel){
		String captcha = sysLoginModel.getCaptcha();
		String checkKey = sysLoginModel.getCheckKey();
		if(captcha==null){
			return Result.error("验证码无效");
		}
		String lowerCaseCaptcha = captcha.toLowerCase();
		String realKey = Md5Util.md5Encode(lowerCaseCaptcha+checkKey, "utf-8");
		Object checkCode = redisUtil.get(realKey);
		if(checkCode==null || !checkCode.equals(lowerCaseCaptcha)) {
			return Result.error("验证码错误");
		}
		return Result.ok();
	}
	/**
	 * 登录二维码
	 */
	@ApiOperation(value = "登录二维码", notes = "登录二维码")
	@GetMapping("/getLoginQrcode")
	public Result<?>  getLoginQrcode() {
		String qrcodeId = CommonConstant.LOGIN_QRCODE_PRE+IdWorker.getIdStr();
		//定义二维码参数
		Map params = new HashMap(5);
		params.put("qrcodeId", qrcodeId);
		//存放二维码唯一标识30秒有效
		redisUtil.set(CommonConstant.LOGIN_QRCODE + qrcodeId, qrcodeId, 30);
		return Result.OK(params);
	}
	/**
	 * 扫码二维码
	 */
	@ApiOperation(value = "扫码登录二维码", notes = "扫码登录二维码")
	@PostMapping("/scanLoginQrcode")
	public Result<?> scanLoginQrcode(@RequestParam String qrcodeId, @RequestParam String token) {
		Object check = redisUtil.get(CommonConstant.LOGIN_QRCODE + qrcodeId);
		if (oConvertUtils.isNotEmpty(check)) {
			//存放token给前台读取
			redisUtil.set(CommonConstant.LOGIN_QRCODE_TOKEN+qrcodeId, token, 60);
		} else {
			return Result.error("二维码已过期,请刷新后重试");
		}
		return Result.OK("扫码成功");
	}


	/**
	 * 获取用户扫码后保存的token
	 */
	@ApiOperation(value = "获取用户扫码后保存的token", notes = "获取用户扫码后保存的token")
	@GetMapping("/getQrcodeToken")
	public Result getQrcodeToken(@RequestParam String qrcodeId) {
		Object token = redisUtil.get(CommonConstant.LOGIN_QRCODE_TOKEN + qrcodeId);
		Map result = new HashMap(5);
		Object qrcodeIdExpire = redisUtil.get(CommonConstant.LOGIN_QRCODE + qrcodeId);
		if (oConvertUtils.isEmpty(qrcodeIdExpire)) {
			//二维码过期通知前台刷新
			result.put("token", "-2");
			return Result.OK(result);
		}
		if (oConvertUtils.isNotEmpty(token)) {
			result.put("success", true);
			result.put("token", token);
		} else {
			result.put("token", "-1");
		}
		return Result.OK(result);
	}

	/**
	 * 登录失败超出次数5 返回true
	 * @param username
	 * @return
	 */
	private boolean isLoginFailOvertimes(String username){
		String key = CommonConstant.LOGIN_FAIL + username;
		Object failTime = redisUtil.get(key);
		if(failTime!=null){
			Integer val = Integer.parseInt(failTime.toString());
			if(val>5){
				return true;
			}
		}
		return false;
	}

	/**
	 * 记录登录失败次数
	 * @param username
	 */
	private void addLoginFailOvertimes(String username){
		String key = CommonConstant.LOGIN_FAIL + username;
		Object failTime = redisUtil.get(key);
		Integer val = 0;
		if(failTime!=null){
			val = Integer.parseInt(failTime.toString());
		}
		// 10分钟，一分钟为60s
		redisUtil.set(key, ++val, 600);
	}

	/**
	 * 发送短信验证码接口(修改密码)
	 *
	 * @param jsonObject
	 * @return
	 */
	@PostMapping(value = "/sendChangePwdSms")
	public Result<String> sendSms(@RequestBody JSONObject jsonObject) {
		Result<String> result = new Result<>();
		String mobile = jsonObject.get("mobile").toString();
		if (oConvertUtils.isEmpty(mobile)) {
			result.setMessage("手机号不允许为空！");
			result.setSuccess(false);
			return result;
		}
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String username = sysUser.getUsername();
		LambdaQueryWrapper<SysUser> query = new LambdaQueryWrapper<>();
		query.eq(SysUser::getUsername, username).eq(SysUser::getPhone, mobile);
		SysUser user = sysUserService.getOne(query);
		if (null == user) {
			return Result.error("当前登录用户和绑定的手机号不匹配，无法修改密码！");
		}
		String redisKey = CommonConstant.PHONE_REDIS_KEY_PRE + mobile;
		Object object = redisUtil.get(redisKey);
		if (object != null) {
			result.setMessage("验证码10分钟内，仍然有效！");
			result.setSuccess(false);
			return result;
		}
		//随机数
		String captcha = RandomUtil.randomNumbers(6);
		JSONObject obj = new JSONObject();
		obj.put("code", captcha);
		try {
			boolean b = DySmsHelper.sendSms(mobile, obj, DySmsEnum.CHANGE_PASSWORD_TEMPLATE_CODE);
			if (!b) {
				result.setMessage("短信验证码发送失败,请稍后重试");
				result.setSuccess(false);
				return result;
			}
			//验证码5分钟内有效
			redisUtil.set(redisKey, captcha, 300);
			result.setSuccess(true);
		} catch (ClientException e) {
			e.printStackTrace();
			result.error500(" 短信接口未配置，请联系管理员！");
			return result;
		}
		return result;
	}


	/**
	 * 图形验证码
	 * @param sysLoginModel
	 * @return
	 */
	@RequestMapping(value = "/smsCheckCaptcha", method = RequestMethod.POST)
	public Result<?> smsCheckCaptcha(@RequestBody SysLoginModel sysLoginModel, HttpServletRequest request){
		String captcha = sysLoginModel.getCaptcha();
		String checkKey = sysLoginModel.getCheckKey();
		if(captcha==null){
			return Result.error("验证码无效");
		}
		String lowerCaseCaptcha = captcha.toLowerCase();
		String realKey = Md5Util.md5Encode(lowerCaseCaptcha+checkKey+jeecgBaseConfig.getSignatureSecret(), "utf-8");
		Object checkCode = redisUtil.get(realKey);
		if(checkCode==null || !checkCode.equals(lowerCaseCaptcha)) {
			return Result.error("验证码错误");
		}
		String clientIp = IpUtils.getIpAddr(request);
		//清空短信记录数量
		DySmsLimit.clearSendSmsCount(clientIp);
		redisUtil.removeAll(realKey);
		return Result.ok();
	}


	@PostMapping(value = "/wxLogin")
	@Transactional
	public Result<JSONObject> wxLogin(@RequestBody AppWxModel appWxModel){
		Result<JSONObject> resultJson= new Result<JSONObject>();
		JSONObject obj = new JSONObject();
		CmShopAppWxModel config = appWxUtils.getConfig(wxMaService);
		String accessToken = getAccessToken(config.getWxappId(),config.getWxappSecret());
		String phone = getUserPhoneNumber(accessToken, appWxModel.getCode());
		try {
			SysUser sysUser = sysUserService.getUserByPhone(phone);
			if(sysUser != null) {
				String token = generateToken(sysUser);
				setTokenToRedis(token);
				obj.put("token", token);
				obj.put("userInfo", sysUser);
				sysUserService.setLoginRole(sysUser, obj);
				baseCommonService.addLog("微信用户: " + sysUser.getRealname() + ",快捷登录成功[移动端]！", CommonConstant.LOG_TYPE_1, null);
			} else {
				String userId = sysBaseAPI.createDefaultRoleUser("tourist", phone, phone, "A01A06");
				SysUser user = JSON.parseObject(sysBaseAPI.queryUserById(userId).toJSONString(), SysUser.class);
				String token = generateToken(user);
				setTokenToRedis(token);
				CmShopUserModel um = new CmShopUserModel();
				um.setId(user.getId());
				um.setNickname(phone);
				um.setMobile(phone);
				shopBaseAPI.addShopUser(um);
				obj.put("token", token);
				obj.put("userInfo", user);
				sysUserService.setLoginRole(user, obj);
				baseCommonService.addLog("微信用户: " + phone + ",快捷登录成功[移动端]！", CommonConstant.LOG_TYPE_1, null);
			}
		} catch (Exception e) {
			log.info("微信小程序登录异常：", e.getMessage());
			throw new RuntimeException("微信小程序登录失败:" + e.getMessage());
		}
		resultJson.setResult(obj);
		resultJson.setSuccess(true);
		resultJson.setCode(200);
		return resultJson;
	}

	/**
	 * 获取微信小程序access_token
	 * @param appId 小程序appid
	 * @param secret 小程序密钥
	 * @return access_token
	 */
	public String getAccessToken(String appId, String secret) {
		try {
			String url = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=" + appId + "&secret=" + secret;
			CloseableHttpClient httpclient = createHttpClientWithNoSsl();
			HttpGet get = new HttpGet(url);
			HttpResponse response = httpclient.execute(get);
			String res = readResponse(response);
			JSONObject jsonObject = JSONObject.parseObject(res);
			if (jsonObject.containsKey("access_token")) {
				return jsonObject.getString("access_token");
			} else {
				throw new RuntimeException("获取access_token失败: " + jsonObject.getString("errmsg"));
			}
		} catch (Exception e) {
			log.error("获取access_token异常:", e);
			throw new RuntimeException("获取access_token异常:" + e.getMessage());
		}
	}

	/**
	 * 通过微信接口获取用户手机号
	 * @param accessToken 微信access_token
	 * @param code 前端获取的code
	 * @return 手机号信息
	 */
	public String getUserPhoneNumber(String accessToken, String code) {
		try {
			String url = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" + accessToken;

			// 构造请求参数
			JSONObject param = new JSONObject();
			param.put("code", code);

			CloseableHttpClient httpclient = createHttpClientWithNoSsl();
			HttpPost post = new HttpPost(url);
			post.setEntity(new StringEntity(param.toJSONString(), "UTF-8"));
			post.setHeader("Content-Type", "application/json");

			HttpResponse response = httpclient.execute(post);
			String res = readResponse(response);

			JSONObject jsonObject = JSONObject.parseObject(res);
			if (jsonObject.containsKey("phone_info")) {
				JSONObject phoneInfo = jsonObject.getJSONObject("phone_info");
				return phoneInfo.getString("phoneNumber");
			} else {
				throw new RuntimeException("获取手机号失败: " + jsonObject.getString("errmsg"));
			}
		} catch (Exception e) {
			log.error("获取手机号异常:", e);
			throw new RuntimeException("获取手机号异常:" + e.getMessage());
		}
	}



	/**
	 * 商户获取验证码
	 * @param mobile
	 * @return
	 */
	@RequestMapping(value = "/shWxSms", method = RequestMethod.GET)
	public Result<JSONObject> shWxSms(@RequestParam("mobile") String mobile) {
		AppWxModel appWxModel = new AppWxModel();
		appWxModel.setMobile(mobile);
		return handleObtainCode(appWxModel);
	}

	/**
	 * 商户登录接口
	 * @param sysLoginModel
	 * @return
	 */
	@RequestMapping(value = "/shWxLogin", method = RequestMethod.POST)
	public Result<JSONObject> shWxLogin(@RequestBody SysLoginModel sysLoginModel) {
		Result<JSONObject> result = new Result<>();

		// 检查登录失败次数是否过多
		if (isLoginFailOvertimes(sysLoginModel.getUsername())) {
			return result.error500("该用户登录失败次数过多，请于10分钟后再次登录！");
		}

		// 查询用户是否存在
		SysUser sysUser = sysUserService.getUserByName(sysLoginModel.getUsername());
		if (sysUser == null) {
			return result.error500("账号未注册,请联系管理员!");
		}

		// 校验用户名或密码是否正确
		if (!checkShPassword(sysLoginModel, sysUser)) {
			addLoginFailOvertimes(sysLoginModel.getUsername());
			return result.error500("用户名或密码错误");
		}

		// 设置默认头像
		setShDefaultAvatar(sysUser);

		//校验是否为商户角色
		JSONObject edit = new JSONObject();
		edit.put("id", sysUser.getId());
		List<String> roleList = sysBaseApi.getRolesByUserId(sysUser.getId());
		if (CollectionUtils.isEmpty(roleList)){
			return result.error500("该用户没有分配角色，请联系管理员!");
		}
		boolean isSupplierRole = false;
		for (String role : roleList) {
			if (CommonConstant.ROLE_SUPPLIER.equals(role) || CommonConstant.ROLE_CY_SUPPLIER.equals(role)
					|| CommonConstant.ROLE_SHFW_SUPPLIER.equals(role) || CommonConstant.ROLE_DEFAULT_USER.equals(role)
			        || CommonConstant.ROLE_LY_SUPPLIER.equals(role)) {
				isSupplierRole = true;
				break;
			}
		}
		if (!isSupplierRole) {
			return result.error500("该用户不是商户角色");
		}

		// 生成 token 并设置到 Redis
		String salt = oConvertUtils.randomGen(8);
		String password = PasswordUtil.encrypt(sysUser.getUsername(), sysUser.getPassword(), salt);
		String token = JwtUtil.sign(sysUser.getUsername(), password);
		setTokenToRedis(token);

		// 清除验证码和登录失败记录
		redisUtil.del(CommonConstant.LOGIN_FAIL + sysLoginModel.getUsername());
		redisTemplate.delete(String.format(CommonConstant.WX_CAPTCHA_DATA,sysLoginModel.getUsername()));

		// 设置登录用户信息
		JSONObject obj = new JSONObject();
		obj.put("userInfo", sysUser);
		obj.put("token", token);

		result.setResult(obj);
		result.setSuccess(true);
		result.setCode(200);
		baseCommonService.addLog("微信用户: " + sysLoginModel.getUsername() + ",登录成功[商家移动端]！", CommonConstant.LOG_TYPE_1, null);
		return result;
	}

	private boolean checkShPassword(SysLoginModel sysLoginModel, SysUser sysUser) {
		String password = sysLoginModel.getPassword();
		String userpassword = PasswordUtil.encrypt(sysLoginModel.getUsername(), password, sysUser.getSalt());
		return sysUser.getPassword().equals(userpassword);
	}

//	@RequestMapping(value = "/wxLogin", method = RequestMethod.POST)
//	@Transactional
//	public Result<JSONObject> wxLogin(@RequestBody AppWxModel appWxModel) {
//		Result<JSONObject> resultJson = new Result<>();
//		String openId = appWxModel.getOpenId();
//		if (oConvertUtils.isEmpty(openId)) {
//			if (!CommonConstant.WX_LOGIN_TYPE_MOBILE.equals(appWxModel.getLoginType()) && !CommonConstant.WX_LOGIN_TYPE_OBTAIN.equals(appWxModel.getLoginType())) {
//				openId = getOpenId(appWxModel.getCode());
//				return Result.ok(openId);
//			}
//		}
//
//		// 通过openId从Redis查询微信用户信息
//		String openIdKey = String.format(CommonConstant.WX_USER_DATA, openId);
//
//		String loginType = appWxModel.getLoginType();
//		if (CommonConstant.WX_LOGIN_TYPE_MOBILE.equals(loginType)) {
//			// 手机号登录
//			return handleMobileLogin(appWxModel, openIdKey);
//		} else if (CommonConstant.WX_LOGIN_TYPE_OBTAIN.equals(loginType)) {
//			// 发送验证码
//			return handleObtainCode(appWxModel);
//		} if (CommonConstant.WX_LOGIN_TYPE_NORMAL.equals(loginType)) {
//			// 账号密码登录
//			return handleNormalLogin(appWxModel);
//		}
//		Object object = redisTemplate.opsForValue().get(openIdKey);
//		if (object == null){
//			return handleQuickLogin(openId);
//		}else{
//			Result<JSONObject> result = new Result();
//			result.setResult((JSONObject) object);
//			result.success("登录成功");
//			return result;
//		}
//
//
//		// 快捷登录
//	//	return handleQuickLogin(object);
//	}

	private Result<JSONObject> handleNormalLogin(AppWxModel appWxModel) {
		Result<JSONObject> result = new Result<JSONObject>();
		String username = appWxModel.getUsername();
		String password = appWxModel.getPassword();
		String openId = appWxModel.getOpenId();
		if(isLoginFailOvertimes(username)){
			return result.error500("该用户登录失败次数过多，请于10分钟后再次登录！");
		}

//		// step.1 验证码check
//        String captcha = sysLoginModel.getCaptcha();
//        if(captcha==null){
//            result.error500("验证码无效");
//            return result;
//        }
//        String lowerCaseCaptcha = captcha.toLowerCase();
//		// 加入密钥作为混淆，避免简单的拼接，被外部利用，用户自定义该密钥即可
//        String origin = lowerCaseCaptcha+sysLoginModel.getCheckKey()+jeecgBaseConfig.getSignatureSecret();
//		String realKey = Md5Util.md5Encode(origin, "utf-8");
//		Object checkCode = redisUtil.get(realKey);
//		//当进入登录页时，有一定几率出现验证码错误 #1714
//		if(checkCode==null || !checkCode.toString().equals(lowerCaseCaptcha)) {
//            log.warn("验证码错误，key= {} , Ui checkCode= {}, Redis checkCode = {}", sysLoginModel.getCheckKey(), lowerCaseCaptcha, checkCode);
//			result.error500("验证码错误");
//			// 改成特殊的code 便于前端判断
//			result.setCode(HttpStatus.PRECONDITION_FAILED.value());
//			return result;
//		}

		// step.2 校验用户是否存在且有效
		LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(SysUser::getUsername,username);
		SysUser sysUser = sysUserService.getOne(queryWrapper);
		result = sysUserService.checkUserIsEffective(sysUser);
		if(!result.isSuccess()) {
			return result;
		}

		// step.3 校验用户名或密码是否正确
		String userpassword = PasswordUtil.encrypt(username, password, sysUser.getSalt());
		String syspassword = sysUser.getPassword();
		if (!syspassword.equals(userpassword)) {
			addLoginFailOvertimes(username);
			result.error500("用户名或密码错误");
			return result;
		}

		// 获取用户部门信息
		JSONObject obj = new JSONObject(new LinkedHashMap<>());

		//1.生成token
		String token = JwtUtil.sign(username, syspassword);
		// 设置token缓存有效时间
		redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token);
		redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN + token, JwtUtil.EXPIRE_TIME * 2 / 1000);
		obj.put("token", token);

		//2.设置登录租户
		Result<JSONObject> loginTenantError = sysUserService.setLoginTenant(sysUser, obj, username,result);
		if (loginTenantError != null) {
			return loginTenantError;
		}

		sysUserService.setLoginRole(sysUser,obj);

		//3.设置登录用户信息
		obj.put("userInfo", sysUser);

		//4.设置登录部门
		List<SysDepart> departs = sysDepartService.queryUserDeparts(sysUser.getId());
		obj.put("departs", departs);
		if (departs == null || departs.size() == 0) {
			obj.put("multi_depart", 0);
		} else if (departs.size() == 1) {
			sysUserService.updateUserDepart(username, departs.get(0).getOrgCode(),null);
			obj.put("multi_depart", 1);
		} else {
			//查询当前是否有登录部门
			// update-begin--Author:wangshuai Date:20200805 for：如果用戶为选择部门，数据库为存在上一次登录部门，则取一条存进去
			SysUser sysUserById = sysUserService.getById(sysUser.getId());
			if(oConvertUtils.isEmpty(sysUserById.getOrgCode())){
				sysUserService.updateUserDepart(username, departs.get(0).getOrgCode(),null);
			}
			// update-end--Author:wangshuai Date:20200805 for：如果用戶为选择部门，数据库为存在上一次登录部门，则取一条存进去
			obj.put("multi_depart", 2);
		}

		result.setResult(obj);
		result.success("登录成功");


		CmShopUserModel cmShopUserModel = new CmShopUserModel();
		cmShopUserModel.setId(sysUser.getId());
		cmShopUserModel.setOpenId(appWxModel.getOpenId());
		cmShopUserModel.setNickname(sysUser.getRealname());
		cmShopUserModel.setMobile(sysUser.getPhone());
		AppWxUtils.addShopUser(cmShopUserModel);

		// step.6  记录用户登录日志
		LoginUser loginUser = new LoginUser();
		BeanUtils.copyProperties(sysUser, loginUser);
		baseCommonService.addLog("用户名: " + username + ",登录成功！", CommonConstant.LOG_TYPE_1, null,loginUser);
		String openIdKey = String.format(CommonConstant.WX_USER_DATA, appWxModel.getOpenId());
		redisTemplate.opsForValue().set(openIdKey, obj);
		return result;
	}

	private String getOpenId(String code) {
		try {
			String openid = "";
			WxMaUserService userService = wxMaService.getUserService();
			WxMaJscode2SessionResult sessionInfo = wxMaService.getUserService().getSessionInfo(code);
			log.info("========================获取openId start==================");
			log.info("code：" + code);
			log.info("openid：" + sessionInfo.getOpenid());
			log.info("========================获取openId end==================");

			if (sessionInfo != null) {
				openid = sessionInfo.getOpenid();
				if (openid == null){
					openid = sessionInfo.getUnionid();
				}
			}
			return openid;
		} catch (WxErrorException e) {
			e.printStackTrace();
			return null;
		}
	}

	private Result<JSONObject> handleMobileLogin(AppWxModel appWxModel, String openIdKey) {
		Result<JSONObject> resultJson = new Result<>();
		JSONObject obj = new JSONObject();

		if (!isMobileValid(appWxModel.getMobile())) {
			return resultJson.error500("手机号格式不正确");
		}
		if (oConvertUtils.isEmpty(appWxModel.getCaptcha())) {
			return resultJson.error500("验证码不能为空");
		}
		if (oConvertUtils.isEmpty(appWxModel.getOpenId())) {
			return resultJson.error500("openId不能为空");
		}
		if (oConvertUtils.isEmpty(appWxModel.getRealName())) {
			return resultJson.error500("姓名不能为空");
		}
		if (oConvertUtils.isEmpty(appWxModel.getCert())) {
			return resultJson.error500("身份证号码不能为空");
		}

		//获取redis验证吗
		String captchaKey = String.format(CommonConstant.WX_CAPTCHA_DATA, appWxModel.getMobile());
		Object captchaLogin = redisTemplate.opsForValue().get(captchaKey);

		if (captchaLogin == null) {
			return resultJson.error500("验证码已过期");
		}
		if (!appWxModel.getCaptcha().equals(captchaLogin.toString())) {
			return resultJson.error500("验证码错误");
		}

		//通过姓名和身份证校验老人或者子女是否存在
		if (!basicBaseAPI.checkPersonOrRelative(appWxModel.getRealName(), appWxModel.getCert())){
			return resultJson.error500("账号未注册,请联系管理员!");
		}

		//查找用户是否存在
		SysUser sysUser = sysUserService.getUserByPhone(appWxModel.getMobile());
		if (sysUser == null) {
			//用户不存在则注册
//			return registerNewUser(mobile, openIdKey, obj);
			return resultJson.error500("账号未注册,请联系管理员!");
		} else {
			return loginUser(sysUser, openIdKey, obj);
		}
	}

	private Result<JSONObject> handleQuickLogin(String openId) {

		JSONObject obj = new JSONObject(new LinkedHashMap<>());

		CmShopUserModel userModel = AppWxUtils.getUserByOpenId(openId);
		if (userModel == null){
			return Result.error("没有对应的用户");
		}
		SysUser sysUser = sysUserService.getById((Serializable) userModel.getId());
		if (sysUser == null){
			return Result.error("没有对应的用户");
		}
		Result result = sysUserService.checkUserIsEffective(sysUser);
		if(!result.isSuccess()) {
			return result;
		}
		sysUserService.setLoginRole(sysUser,obj);
		//生成token
		String token = JwtUtil.sign(sysUser.getUsername(), sysUser.getPassword());
		// 设置超时时间
		setTokenToRedis(token);

		obj.put("token", token);
		baseCommonService.addLog("微信用户: " + sysUser.getUsername() + ",快捷登录成功[移动端]！", CommonConstant.LOG_TYPE_1, null);

		obj.put("userInfo", sysUser);
		obj.put("token", token);
		//4.设置登录部门
		List<SysDepart> departs = sysDepartService.queryUserDeparts(sysUser.getId());
		obj.put("departs", departs);
		if (departs == null || departs.size() == 0) {
			obj.put("multi_depart", 0);
		} else if (departs.size() == 1) {
			sysUserService.updateUserDepart(sysUser.getUsername(), departs.get(0).getOrgCode(),null);
			obj.put("multi_depart", 1);
		} else {
			//查询当前是否有登录部门
			// update-begin--Author:wangshuai Date:20200805 for：如果用戶为选择部门，数据库为存在上一次登录部门，则取一条存进去
			SysUser sysUserById = sysUserService.getById(sysUser.getId());
			if(oConvertUtils.isEmpty(sysUserById.getOrgCode())){
				sysUserService.updateUserDepart(sysUser.getUsername(), departs.get(0).getOrgCode(),null);
			}
			// update-end--Author:wangshuai Date:20200805 for：如果用戶为选择部门，数据库为存在上一次登录部门，则取一条存进去
			obj.put("multi_depart", 2);
		}


		result.setResult(obj);
		result.success("登录成功");
		return result;
	}

	private Result<JSONObject> registerNewUser(String mobile, String openIdKey, JSONObject obj) {
		Result<JSONObject> resultJson = new Result<>();

		String userId = sysBaseAPI.createDefaultRoleUser("elder", mobile, mobile, "A01A06");
		SysUser sysUser = JSON.parseObject(sysBaseAPI.queryUserById(userId).toJSONString(), SysUser.class);

		//同步到人员信息表
		JSONObject person = new JSONObject();
		person.put("userId", userId);
		person.put("name", mobile);
		person.put("mobilePhone", mobile);
		basicBaseAPI.addPersonInfo(person);

		//设置默认头像
		setDefaultAvatar(sysUser);
		//生成token
		String token = generateToken(sysUser);
		// 设置超时时间
		setTokenToRedis(token);

		CmPersonModel userModel = JSON.parseObject(basicBaseAPI.queryPersonInfoByUserId(userId).toJSONString(), CmPersonModel.class);
		userModel.setMobile(mobile);
		redisTemplate.opsForValue().set(openIdKey, userModel);
		baseCommonService.addLog("微信用户: " + sysUser.getUsername() + ",注册成功[移动端]！", CommonConstant.LOG_TYPE_2, null);

		//清空redis验证码
		String captchaKey = String.format(CommonConstant.WX_CAPTCHA_DATA,mobile);
		redisTemplate.delete(captchaKey);

		//设置登录用户信息
		obj.put("token", token);
		obj.put("userInfo", sysUser);
		obj.put("appUserInfo", userModel);

		resultJson.setResult(obj);
		resultJson.setSuccess(true);
		resultJson.setCode(200);
		return resultJson;
	}

	private Result<JSONObject> loginUser(SysUser sysUser, String openIdKey, JSONObject obj) {
		log.info("========================登录成功 start==================");
		log.info("openIdKey：" + openIdKey);
		log.info("========================登录成功 end==================");
		Result<JSONObject> resultJson = new Result<>();
		CmPersonModel userModel = new CmPersonModel();
		userModel.setMobile(sysUser.getPhone());
		redisTemplate.opsForValue().set(openIdKey, userModel);

		//设置默认头像
		setDefaultAvatar(sysUser);
		//生成token
		String token = generateToken(sysUser);
		// 设置超时时间
		setTokenToRedis(token);
		baseCommonService.addLog("微信用户: " + sysUser.getUsername() + ",手机号登录成功[移动端]！", CommonConstant.LOG_TYPE_1, null);

		//清空redis验证码
		String captchaKey = String.format(CommonConstant.WX_CAPTCHA_DATA,sysUser.getPhone());
		redisTemplate.delete(captchaKey);

		//设置登录用户信息
		obj.put("userInfo", sysUser);
		obj.put("appUserInfo", userModel);
		obj.put("token", token);

		resultJson.setResult(obj);
		resultJson.setSuccess(true);
		resultJson.setCode(200);
		return resultJson;
	}

	private Result<JSONObject> handleObtainCode(AppWxModel appWxModel) {
		Result<JSONObject> resultJson = new Result<>();
		String mobile = appWxModel.getMobile();
		String captchaKey = String.format(CommonConstant.WX_CAPTCHA_DATA,mobile);
		Object captcha = redisTemplate.opsForValue().get(captchaKey);
		if (oConvertUtils.isEmpty(mobile)) {
			return resultJson.error500("手机号不能为空");
		}
		if (!isMobileValid(mobile)) {
			return resultJson.error500("手机号格式不正确");
		}
		if (captcha != null){
			resultJson.setCode(200);
			resultJson.setMessage(captcha.toString());
			resultJson.setSuccess(true);
			return resultJson;
		}
		Result<String> result = careBaseAPI.queryBfActivityList(mobile);
		resultJson.setCode(200);
		resultJson.setMessage(result.getMessage());
		resultJson.setSuccess(true);
		return resultJson;
	}


	private void setDefaultAvatar(SysUser sysUser) {
		if (oConvertUtils.isEmpty(sysUser.getAvatar())) {
            JSONObject edit = new JSONObject();
            edit.put("id", sysUser.getId());
            List<String> roleList = sysBaseApi.getRolesByUserId(sysUser.getId());
			if (!CollectionUtils.isEmpty(roleList)){
				for (String role : roleList) {
					if (CommonConstant.ROLE_ELDER.equals(role)) {
						edit.put("avatar", "https://www.wtxczx.com/uploadApi/zhylfiles/app/avatar/man.png");
						sysBaseApi.editUser(edit);
					}
				}
			}
		}
	}

	private void setShDefaultAvatar(SysUser sysUser) {
		if (oConvertUtils.isEmpty(sysUser.getAvatar())) {
			JSONObject edit = new JSONObject();
			edit.put("id", sysUser.getId());
			List<String> roleList = sysBaseApi.getRolesByUserId(sysUser.getId());
			if (!CollectionUtils.isEmpty(roleList)){
				for (String role : roleList) {
					if (CommonConstant.ROLE_SUPPLIER.equals(role)) {
						//商诚商户默认头像
						edit.put("avatar", "https://www.wtxczx.com/uploadApi/zhylfiles/temp/sh_1747386863610.png");
					} else if (CommonConstant.ROLE_CY_SUPPLIER.equals(role)) {
						//餐饮商户默认头像
						edit.put("avatar", "https://www.wtxczx.com/uploadApi/zhylfiles/temp/sh_1747386863610.png");
					}else if (CommonConstant.ROLE_SHFW_SUPPLIER.equals(role)) {
						//生活服务商户默认头像
						edit.put("avatar", "https://www.wtxczx.com/uploadApi/zhylfiles/temp/sh_1747386863610.png");
					}else {
						edit.put("avatar", "https://www.wtxczx.com/uploadApi/zhylfiles/temp/sh_1747386863610.png");
					}
					sysBaseApi.editUser(edit);
				}
			}
		}
	}

	private String generateToken(SysUser sysUser) {
		String salt = oConvertUtils.randomGen(8);
		String password = PasswordUtil.encrypt(sysUser.getUsername(), sysUser.getPassword(), salt);
		return JwtUtil.sign(sysUser.getUsername(), password);
	}

	private void setTokenToRedis(String token) {
		redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token);
		redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN + token, JwtUtil.EXPIRE_TIME * 2 / 1000);
	}

	private boolean isMobileValid(String mobile) {
		return Pattern.matches("^1[3-9]\\d{9}$", mobile);
	}

}
