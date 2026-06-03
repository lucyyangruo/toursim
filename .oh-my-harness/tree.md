# Tree

Use this file for navigation only. Verify implementation details by reading source files directly.

- Source: `git ls-files --cached --others --exclude-standard`
- Entries: 2372

```text
./
├── .agents/
│   └── skills/
│       ├── harness/
│       │   ├── agents/
│       │   │   └── openai.yaml
│       │   ├── refs/
│       │   │   ├── local-review.md
│       │   │   ├── visual-display.md
│       │   │   └── writing-plan.md
│       │   └── SKILL.md
│       ├── receiving-code-review/
│       │   └── SKILL.md
│       ├── systematic-debugging/
│       │   ├── condition-based-waiting-example.ts
│       │   ├── condition-based-waiting.md
│       │   ├── CREATION-LOG.md
│       │   ├── defense-in-depth.md
│       │   ├── find-polluter.sh
│       │   ├── LICENSE.upstream
│       │   ├── root-cause-tracing.md
│       │   ├── SKILL.md
│       │   ├── test-academic.md
│       │   ├── test-pressure-1.md
│       │   ├── test-pressure-2.md
│       │   └── test-pressure-3.md
│       └── tdd/
│           ├── LICENSE.upstream
│           ├── mocking.md
│           ├── SKILL.md
│           └── tests.md
├── .codex/
│   ├── hooks/
│   │   └── tree.mjs
│   └── hooks.json
├── .github/
│   ├── PULL_REQUEST_TEMPLATE/
│   │   ├── implementation.md
│   │   └── research.md
│   ├── codex-review-comment.md
│   └── writing-plan.md
├── cm-boot-base-core/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── org/
│   │       │       └── jeecg/
│   │       │           ├── common/
│   │       │           │   ├── api/
│   │       │           │   │   ├── dto/
│   │       │           │   │   │   ├── message/
│   │       │           │   │   │   │   ├── BusMessageDTO.java
│   │       │           │   │   │   │   ├── BusTemplateMessageDTO.java
│   │       │           │   │   │   │   ├── MessageDTO.java
│   │       │           │   │   │   │   ├── TemplateDTO.java
│   │       │           │   │   │   │   └── TemplateMessageDTO.java
│   │       │           │   │   │   ├── DataLogDTO.java
│   │       │           │   │   │   ├── FileDownDTO.java
│   │       │           │   │   │   ├── FileUploadDTO.java
│   │       │           │   │   │   ├── LogDTO.java
│   │       │           │   │   │   └── OnlineAuthDTO.java
│   │       │           │   │   ├── vo/
│   │       │           │   │   │   └── Result.java
│   │       │           │   │   └── CommonAPI.java
│   │       │           │   ├── aspect/
│   │       │           │   │   ├── annotation/
│   │       │           │   │   │   ├── AutoDict.java
│   │       │           │   │   │   ├── AutoLog.java
│   │       │           │   │   │   ├── Dict.java
│   │       │           │   │   │   ├── DynamicTable.java
│   │       │           │   │   │   ├── OnlineAuth.java
│   │       │           │   │   │   ├── PermissionData.java
│   │       │           │   │   │   └── Treeable.java
│   │       │           │   │   ├── AutoLogAspect.java
│   │       │           │   │   ├── DictAspect.java
│   │       │           │   │   ├── PermissionDataAspect.java
│   │       │           │   │   ├── TreeableAspect.java
│   │       │           │   │   └── UrlMatchEnum.java
│   │       │           │   ├── constant/
│   │       │           │   │   ├── enums/
│   │       │           │   │   │   ├── CgformEnum.java
│   │       │           │   │   │   ├── ClientTerminalTypeEnum.java
│   │       │           │   │   │   ├── DateRangeEnum.java
│   │       │           │   │   │   ├── DySmsEnum.java
│   │       │           │   │   │   ├── EmailTemplateEnum.java
│   │       │           │   │   │   ├── FileTypeEnum.java
│   │       │           │   │   │   ├── MessageTypeEnum.java
│   │       │           │   │   │   ├── ModuleType.java
│   │       │           │   │   │   ├── OperateTypeEnum.java
│   │       │           │   │   │   ├── RoleIndexConfigEnum.java
│   │       │           │   │   │   ├── SysAnnmentTypeEnum.java
│   │       │           │   │   │   └── Vue3MessageHrefEnum.java
│   │       │           │   │   ├── CommonConstant.java
│   │       │           │   │   ├── CommonSendStatus.java
│   │       │           │   │   ├── DataBaseConstant.java
│   │       │           │   │   ├── DynamicTableConstant.java
│   │       │           │   │   ├── FillRuleConstant.java
│   │       │           │   │   ├── ProvinceCityArea.java
│   │       │           │   │   ├── ServiceNameConstants.java
│   │       │           │   │   ├── SymbolConstant.java
│   │       │           │   │   ├── TenantConstant.java
│   │       │           │   │   ├── VxeSocketConst.java
│   │       │           │   │   └── WebsocketConst.java
│   │       │           │   ├── desensitization/
│   │       │           │   │   ├── annotation/
│   │       │           │   │   │   ├── Sensitive.java
│   │       │           │   │   │   ├── SensitiveDecode.java
│   │       │           │   │   │   ├── SensitiveEncode.java
│   │       │           │   │   │   └── SensitiveField.java
│   │       │           │   │   ├── aspect/
│   │       │           │   │   │   └── SensitiveDataAspect.java
│   │       │           │   │   ├── enums/
│   │       │           │   │   │   └── SensitiveEnum.java
│   │       │           │   │   ├── util/
│   │       │           │   │   │   └── SensitiveInfoUtil.java
│   │       │           │   │   └── SensitiveSerialize.java
│   │       │           │   ├── es/
│   │       │           │   │   ├── JeecgElasticsearchTemplate.java
│   │       │           │   │   └── QueryStringBuilder.java
│   │       │           │   ├── exception/
│   │       │           │   │   ├── JeecgBoot401Exception.java
│   │       │           │   │   ├── JeecgBootBizTipException.java
│   │       │           │   │   ├── JeecgBootException.java
│   │       │           │   │   ├── JeecgBootExceptionHandler.java
│   │       │           │   │   └── JeecgSqlInjectionException.java
│   │       │           │   ├── handler/
│   │       │           │   │   └── IFillRuleHandler.java
│   │       │           │   ├── system/
│   │       │           │   │   ├── annotation/
│   │       │           │   │   │   └── EnumDict.java
│   │       │           │   │   ├── base/
│   │       │           │   │   │   ├── controller/
│   │       │           │   │   │   │   └── JeecgController.java
│   │       │           │   │   │   ├── entity/
│   │       │           │   │   │   │   └── JeecgEntity.java
│   │       │           │   │   │   └── service/
│   │       │           │   │   │       ├── impl/
│   │       │           │   │   │       │   └── JeecgServiceImpl.java
│   │       │           │   │   │       └── JeecgService.java
│   │       │           │   │   ├── enhance/
│   │       │           │   │   │   └── UserFilterEnhance.java
│   │       │           │   │   ├── query/
│   │       │           │   │   │   ├── MatchTypeEnum.java
│   │       │           │   │   │   ├── QueryCondition.java
│   │       │           │   │   │   ├── QueryGenerator.java
│   │       │           │   │   │   └── QueryRuleEnum.java
│   │       │           │   │   ├── util/
│   │       │           │   │   │   ├── JeecgDataAutorUtils.java
│   │       │           │   │   │   ├── JwtUtil.java
│   │       │           │   │   │   ├── ResourceUtil.java
│   │       │           │   │   │   └── SqlConcatUtil.java
│   │       │           │   │   └── vo/
│   │       │           │   │       ├── ChannelParamInfoVO.java
│   │       │           │   │       ├── CmLiveServeProviderModel.java
│   │       │           │   │       ├── CmPersonModel.java
│   │       │           │   │       ├── CmShopAppWxModel.java
│   │       │           │   │       ├── CmShopUserModel.java
│   │       │           │   │       ├── ComboModel.java
│   │       │           │   │       ├── DictModel.java
│   │       │           │   │       ├── DictModelMany.java
│   │       │           │   │       ├── DictQuery.java
│   │       │           │   │       ├── DynamicDataSourceModel.java
│   │       │           │   │       ├── LoginUser.java
│   │       │           │   │       ├── PointsVo.java
│   │       │           │   │       ├── PrepaidCardPayResultVo.java
│   │       │           │   │       ├── RechargeInfoVo.java
│   │       │           │   │       ├── RechargeNotifyBizVO.java
│   │       │           │   │       ├── SelectTreeModel.java
│   │       │           │   │       ├── SysCategoryModel.java
│   │       │           │   │       ├── SysDepartModel.java
│   │       │           │   │       ├── SysFilesModel.java
│   │       │           │   │       ├── SysPermissionDataRuleModel.java
│   │       │           │   │       ├── SysUserCacheInfo.java
│   │       │           │   │       └── UserAccountInfo.java
│   │       │           │   └── util/
│   │       │           │       ├── dynamic/
│   │       │           │       │   └── db/
│   │       │           │       │       ├── DataSourceCachePool.java
│   │       │           │       │       ├── DbTypeUtils.java
│   │       │           │       │       ├── DynamicDBUtil.java
│   │       │           │       │       └── FreemarkerParseFactory.java
│   │       │           │       ├── encryption/
│   │       │           │       │   ├── AesEncryptUtil.java
│   │       │           │       │   └── EncryptedString.java
│   │       │           │       ├── filter/
│   │       │           │       │   ├── SsrfFileTypeFilter.java
│   │       │           │       │   └── StrAttackFilter.java
│   │       │           │       ├── oss/
│   │       │           │       │   └── OssBootUtil.java
│   │       │           │       ├── security/
│   │       │           │       │   ├── entity/
│   │       │           │       │   │   ├── MyKeyPair.java
│   │       │           │       │   │   ├── SecurityReq.java
│   │       │           │       │   │   ├── SecurityResp.java
│   │       │           │       │   │   ├── SecuritySignReq.java
│   │       │           │       │   │   └── SecuritySignResp.java
│   │       │           │       │   ├── AbstractQueryBlackListHandler.java
│   │       │           │       │   ├── JdbcSecurityUtil.java
│   │       │           │       │   └── SecurityTools.java
│   │       │           │       ├── sqlInjection/
│   │       │           │       │   ├── parse/
│   │       │           │       │   │   ├── ConstAnalyzer.java
│   │       │           │       │   │   ├── ParserSupport.java
│   │       │           │       │   │   └── SqlSyntaxNormalizer.java
│   │       │           │       │   ├── InjectionAstNodeVisitor.java
│   │       │           │       │   ├── InjectionSyntaxObjectAnalyzer.java
│   │       │           │       │   └── SqlInjectionAnalyzer.java
│   │       │           │       ├── sqlparse/
│   │       │           │       │   ├── vo/
│   │       │           │       │   │   └── SelectSqlInfo.java
│   │       │           │       │   ├── JSqlParserAllTableManager.java
│   │       │           │       │   └── JSqlParserUtils.java
│   │       │           │       ├── superSearch/
│   │       │           │       │   ├── ObjectParseUtil.java
│   │       │           │       │   ├── QueryRuleEnum.java
│   │       │           │       │   └── QueryRuleVo.java
│   │       │           │       ├── AES.java
│   │       │           │       ├── BrowserType.java
│   │       │           │       ├── BrowserUtils.java
│   │       │           │       ├── CommonUtils.java
│   │       │           │       ├── DateRangeUtils.java
│   │       │           │       ├── DateUtils.java
│   │       │           │       ├── DySmsHelper.java
│   │       │           │       ├── DySmsLimit.java
│   │       │           │       ├── FillRuleUtil.java
│   │       │           │       ├── GeoDistanceUtils.java
│   │       │           │       ├── HTMLUtils.java
│   │       │           │       ├── ImportExcelUtil.java
│   │       │           │       ├── IPageUtil.java
│   │       │           │       ├── IpUtils.java
│   │       │           │       ├── JieBaUtil.java
│   │       │           │       ├── Md5Util.java
│   │       │           │       ├── MinioUtil.java
│   │       │           │       ├── MyClassLoader.java
│   │       │           │       ├── oConvertUtils.java
│   │       │           │       ├── PasswordUtil.java
│   │       │           │       ├── PmsUtil.java
│   │       │           │       ├── ReflectHelper.java
│   │       │           │       ├── RestDesformUtil.java
│   │       │           │       ├── RestUtil.java
│   │       │           │       ├── SpringContextUtils.java
│   │       │           │       ├── SqlInjectionUtil.java
│   │       │           │       ├── TokenUtils.java
│   │       │           │       ├── UUIDGenerator.java
│   │       │           │       └── YouBianCodeUtil.java
│   │       │           ├── config/
│   │       │           │   ├── filter/
│   │       │           │   │   ├── RequestBodyReserveFilter.java
│   │       │           │   │   └── WebsocketFilter.java
│   │       │           │   ├── firewall/
│   │       │           │   │   ├── interceptor/
│   │       │           │   │   │   ├── enums/
│   │       │           │   │   │   │   └── LowCodeUrlsEnum.java
│   │       │           │   │   │   ├── LowCodeModeConfiguration.java
│   │       │           │   │   │   └── LowCodeModeInterceptor.java
│   │       │           │   │   └── SqlInjection/
│   │       │           │   │       ├── IDictTableWhiteListHandler.java
│   │       │           │   │       └── SysDictTableWhite.java
│   │       │           │   ├── mybatis/
│   │       │           │   │   ├── aspect/
│   │       │           │   │   │   └── DynamicTableAspect.java
│   │       │           │   │   ├── interceptor/
│   │       │           │   │   │   └── DynamicDatasourceInterceptor.java
│   │       │           │   │   ├── JeecgTenantParser.java
│   │       │           │   │   ├── MybatisInterceptor.java
│   │       │           │   │   ├── MybatisPlusSaasConfig.java
│   │       │           │   │   ├── TenantContext.java
│   │       │           │   │   └── ThreadLocalDataHelper.java
│   │       │           │   ├── oss/
│   │       │           │   │   ├── MinioConfig.java
│   │       │           │   │   └── OssConfiguration.java
│   │       │           │   ├── shiro/
│   │       │           │   │   ├── filters/
│   │       │           │   │   │   ├── CustomShiroFilterFactoryBean.java
│   │       │           │   │   │   ├── JwtFilter.java
│   │       │           │   │   │   └── ResourceCheckFilter.java
│   │       │           │   │   ├── ignore/
│   │       │           │   │   │   ├── IgnoreAuthPostProcessor.java
│   │       │           │   │   │   └── InMemoryIgnoreAuth.java
│   │       │           │   │   ├── IgnoreAuth.java
│   │       │           │   │   ├── JwtToken.java
│   │       │           │   │   ├── ShiroConfig.java
│   │       │           │   │   └── ShiroRealm.java
│   │       │           │   ├── sign/
│   │       │           │   │   ├── interceptor/
│   │       │           │   │   │   ├── SignAuthConfiguration.java
│   │       │           │   │   │   └── SignAuthInterceptor.java
│   │       │           │   │   └── util/
│   │       │           │   │       ├── BodyReaderHttpServletRequestWrapper.java
│   │       │           │   │       ├── HttpUtils.java
│   │       │           │   │       └── SignUtil.java
│   │       │           │   ├── vo/
│   │       │           │   │   ├── DomainUrl.java
│   │       │           │   │   ├── Elasticsearch.java
│   │       │           │   │   ├── Firewall.java
│   │       │           │   │   ├── Path.java
│   │       │           │   │   ├── Shiro.java
│   │       │           │   │   └── WeiXinPay.java
│   │       │           │   ├── AutoPoiConfig.java
│   │       │           │   ├── AutoPoiDictConfig.java
│   │       │           │   ├── CorsFilterCondition.java
│   │       │           │   ├── DruidConfig.java
│   │       │           │   ├── DruidWallConfigRegister.java
│   │       │           │   ├── JeecgBaseConfig.java
│   │       │           │   ├── JeecgCloudCondition.java
│   │       │           │   ├── RestTemplateConfig.java
│   │       │           │   ├── StaticConfig.java
│   │       │           │   ├── Swagger2Config.java
│   │       │           │   ├── WebMvcConfiguration.java
│   │       │           │   └── WebSocketConfig.java
│   │       │           └── modules/
│   │       │               └── base/
│   │       │                   ├── mapper/
│   │       │                   │   ├── xml/
│   │       │                   │   │   └── BaseCommonMapper.xml
│   │       │                   │   └── BaseCommonMapper.java
│   │       │                   └── service/
│   │       │                       ├── impl/
│   │       │                       │   └── BaseCommonServiceImpl.java
│   │       │                       └── BaseCommonService.java
│   │       └── resources/
│   │           ├── META-INF/
│   │           │   └── spring.factories
│   │           ├── static/
│   │           │   ├── areajson.json
│   │           │   └── pca.json
│   │           └── templates/
│   │               └── email/
│   │                   ├── bpm_cuiban_email.ftl
│   │                   ├── bpm_new_task_email.ftl
│   │                   └── desform_new_data_email.ftl
│   └── pom.xml
├── cm-module-exterior/
│   ├── src/
│   │   └── main/
│   │       └── java/
│   │           └── org/
│   │               └── jeecg/
│   │                   └── exterior/
│   │                       ├── config/
│   │                       │   └── CmPaymentConfig.java
│   │                       ├── constant/
│   │                       │   └── CmResponseConstant.java
│   │                       ├── entity/
│   │                       │   ├── CmBankAcctDetail.java
│   │                       │   ├── CmRegionCode.java
│   │                       │   └── ShopConfig.java
│   │                       ├── mapper/
│   │                       │   └── ShopConfigMapper.java
│   │                       ├── params/
│   │                       │   ├── CmApplyBindPhoneParam.java
│   │                       │   ├── CmApplyUnBindPhoneParam.java
│   │                       │   ├── CmBankAcctDetailParam.java
│   │                       │   ├── CmConfirmPhoneBindingParam.java
│   │                       │   ├── CmEnterpriseBaseInfoParam.java
│   │                       │   ├── CmEnterpriseRealNameParam.java
│   │                       │   ├── CmGuaranteeConsumeOffline.java
│   │                       │   ├── CmGuaranteeConsumeParam.java
│   │                       │   ├── CmMemberInfoParam.java
│   │                       │   ├── CmMemberInfoSupplementParam.java
│   │                       │   ├── CmPrePaidCardParam.java
│   │                       │   ├── CmProtocolSignParam.java
│   │                       │   ├── CmRechargeRequestParam.java
│   │                       │   └── CmRefundRequestParam.java
│   │                       ├── response/
│   │                       │   ├── CmTxRequest.java
│   │                       │   └── CmTxResponse.java
│   │                       ├── service/
│   │                       │   ├── impl/
│   │                       │   │   ├── CmMemberApiImpl.java
│   │                       │   │   ├── CmPaymentApiImpl.java
│   │                       │   │   └── ShopConfigServiceImpl.java
│   │                       │   ├── ICmMemberApi.java
│   │                       │   ├── ICmPaymentApi.java
│   │                       │   └── IShopConfigService.java
│   │                       ├── util/
│   │                       │   ├── CmEncryptedStringDeserializer.java
│   │                       │   ├── CmPaymentConfigUtils.java
│   │                       │   ├── CmSM2Utils.java
│   │                       │   ├── CmSM4Utils.java
│   │                       │   ├── CmTxClient.java
│   │                       │   └── CmTxTrustManager.java
│   │                       └── vo/
│   │                           ├── ChnlFrontParamInfo.java
│   │                           ├── CmApplyBindPhoneVo.java
│   │                           ├── CmApplyUnBindPhoneVo.java
│   │                           ├── CmConfirmPhoneBindingVo.java
│   │                           ├── CmEnterpriseMemberVo.java
│   │                           ├── CmGuaranteeConsumeVo.java
│   │                           ├── CmMemberInfoVo.java
│   │                           ├── CmMemberUploadVo.java
│   │                           ├── CmProtocolSignVo.java
│   │                           ├── CmRechargeRequestVo.java
│   │                           ├── CmRefundRequestVo.java
│   │                           └── PrepaidCardRespVo.java
│   └── pom.xml
├── cm-module-system/
│   ├── cm-system-api/
│   │   ├── cm-system-cloud-api/
│   │   │   ├── src/
│   │   │   │   └── main/
│   │   │   │       └── java/
│   │   │   │           └── org/
│   │   │   │               └── jeecg/
│   │   │   │                   ├── common/
│   │   │   │                   │   ├── basic/
│   │   │   │                   │   │   └── api/
│   │   │   │                   │   │       ├── factory/
│   │   │   │                   │   │       │   └── BasicBaseAPIFallbackFactory.java
│   │   │   │                   │   │       ├── fallback/
│   │   │   │                   │   │       │   └── BasicBaseAPIFallback.java
│   │   │   │                   │   │       └── IBasicBaseAPI.java
│   │   │   │                   │   ├── care/
│   │   │   │                   │   │   ├── factory/
│   │   │   │                   │   │   │   └── CareBaseAPIFallbackFactory.java
│   │   │   │                   │   │   ├── fallback/
│   │   │   │                   │   │   │   └── CareBaseAPIFallback.java
│   │   │   │                   │   │   └── ICareBaseAPI.java
│   │   │   │                   │   ├── demand/
│   │   │   │                   │   │   └── api/
│   │   │   │                   │   │       ├── factory/
│   │   │   │                   │   │       │   └── DemandBaseAPIFallbackFactory.java
│   │   │   │                   │   │       ├── fallback/
│   │   │   │                   │   │       │   └── DemandBaseAPIFallback.java
│   │   │   │                   │   │       └── IDemandBaseAPI.java
│   │   │   │                   │   ├── health/
│   │   │   │                   │   │   └── api/
│   │   │   │                   │   │       ├── factory/
│   │   │   │                   │   │       │   └── HealthBaseAPIFallbackFactory.java
│   │   │   │                   │   │       ├── fallback/
│   │   │   │                   │   │       │   └── HealthBaseAPIFallback.java
│   │   │   │                   │   │       └── IHealthBaseAPI.java
│   │   │   │                   │   ├── help/
│   │   │   │                   │   │   └── api/
│   │   │   │                   │   │       ├── factory/
│   │   │   │                   │   │       │   └── HelpBaseAPIFallbackFactory.java
│   │   │   │                   │   │       ├── fallback/
│   │   │   │                   │   │       │   └── HelpBaseAPIFallback.java
│   │   │   │                   │   │       └── IHelpBaseAPI.java
│   │   │   │                   │   ├── knowledge/
│   │   │   │                   │   │   └── api/
│   │   │   │                   │   │       ├── factory/
│   │   │   │                   │   │       │   └── KnowledgeBaseAPIFallbackFactory.java
│   │   │   │                   │   │       ├── fallback/
│   │   │   │                   │   │       │   └── KnowledgeBaseAPIFallback.java
│   │   │   │                   │   │       └── IKnowledgeBaseAPI.java
│   │   │   │                   │   ├── point/
│   │   │   │                   │   │   └── api/
│   │   │   │                   │   │       ├── factory/
│   │   │   │                   │   │       │   └── PointBaseAPIFallbackFactory.java
│   │   │   │                   │   │       ├── fallback/
│   │   │   │                   │   │       │   └── PointBaseAPIFallback.java
│   │   │   │                   │   │       └── IPointBaseAPI.java
│   │   │   │                   │   ├── shop/
│   │   │   │                   │   │   └── api/
│   │   │   │                   │   │       ├── factory/
│   │   │   │                   │   │       │   └── ShopBaseAPIFallbackFactory.java
│   │   │   │                   │   │       ├── fallback/
│   │   │   │                   │   │       │   └── ShopBaseAPIFallback.java
│   │   │   │                   │   │       └── IShopBaseAPI.java
│   │   │   │                   │   ├── system/
│   │   │   │                   │   │   └── api/
│   │   │   │                   │   │       ├── factory/
│   │   │   │                   │   │       │   └── SysBaseAPIFallbackFactory.java
│   │   │   │                   │   │       ├── fallback/
│   │   │   │                   │   │       │   └── SysBaseAPIFallback.java
│   │   │   │                   │   │       └── ISysBaseAPI.java
│   │   │   │                   │   └── tickets/
│   │   │   │                   │       └── api/
│   │   │   │                   │           ├── factory/
│   │   │   │                   │           │   └── TicketsBaseAPIFallbackFactory.java
│   │   │   │                   │           ├── fallback/
│   │   │   │                   │           │   └── TicketsBaseAPIFallback.java
│   │   │   │                   │           └── ITicketsBaseAPI.java
│   │   │   │                   └── config/
│   │   │   │                       └── FeignConfig.java
│   │   │   └── pom.xml
│   │   └── pom.xml
│   ├── cm-system-biz/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/
│   │   │   │   │   └── org/
│   │   │   │   │       └── jeecg/
│   │   │   │   │           ├── config/
│   │   │   │   │           │   ├── firewall/
│   │   │   │   │           │   │   └── SqlInjection/
│   │   │   │   │           │   │       └── impl/
│   │   │   │   │           │   │           └── DictTableWhiteListHandlerImpl.java
│   │   │   │   │           │   ├── init/
│   │   │   │   │           │   │   ├── CodeGenerateDbConfig.java
│   │   │   │   │           │   │   ├── CodeTemplateInitListener.java
│   │   │   │   │           │   │   ├── SystemInitListener.java
│   │   │   │   │           │   │   └── TomcatFactoryConfig.java
│   │   │   │   │           │   └── jimureport/
│   │   │   │   │           │       ├── JimuDragExternalServiceImpl.java
│   │   │   │   │           │       └── JimuReportTokenService.java
│   │   │   │   │           └── modules/
│   │   │   │   │               ├── aop/
│   │   │   │   │               │   ├── TenantLog.java
│   │   │   │   │               │   └── TenantPackUserLogAspect.java
│   │   │   │   │               ├── api/
│   │   │   │   │               │   └── controller/
│   │   │   │   │               │       └── SystemApiController.java
│   │   │   │   │               ├── cas/
│   │   │   │   │               │   ├── controller/
│   │   │   │   │               │   │   └── CasClientController.java
│   │   │   │   │               │   └── util/
│   │   │   │   │               │       ├── CasServiceUtil.java
│   │   │   │   │               │       └── XmlUtils.java
│   │   │   │   │               ├── message/
│   │   │   │   │               │   ├── controller/
│   │   │   │   │               │   │   ├── SysMessageController.java
│   │   │   │   │               │   │   ├── SysMessageTemplateController.java
│   │   │   │   │               │   │   └── TestSocketController.java
│   │   │   │   │               │   ├── entity/
│   │   │   │   │               │   │   ├── MsgParams.java
│   │   │   │   │               │   │   ├── SysMessage.java
│   │   │   │   │               │   │   └── SysMessageTemplate.java
│   │   │   │   │               │   ├── enums/
│   │   │   │   │               │   │   └── RangeDateEnum.java
│   │   │   │   │               │   ├── handle/
│   │   │   │   │               │   │   ├── enums/
│   │   │   │   │               │   │   │   ├── SendMsgStatusEnum.java
│   │   │   │   │               │   │   │   └── SendMsgTypeEnum.java
│   │   │   │   │               │   │   ├── impl/
│   │   │   │   │               │   │   │   ├── DdSendMsgHandle.java
│   │   │   │   │               │   │   │   ├── EmailSendMsgHandle.java
│   │   │   │   │               │   │   │   ├── QywxSendMsgHandle.java
│   │   │   │   │               │   │   │   ├── SmsSendMsgHandle.java
│   │   │   │   │               │   │   │   ├── SystemSendMsgHandle.java
│   │   │   │   │               │   │   │   └── WxSendMsgHandle.java
│   │   │   │   │               │   │   └── ISendMsgHandle.java
│   │   │   │   │               │   ├── job/
│   │   │   │   │               │   │   └── SendMsgJob.java
│   │   │   │   │               │   ├── mapper/
│   │   │   │   │               │   │   ├── xml/
│   │   │   │   │               │   │   │   ├── SysMessageMapper.xml
│   │   │   │   │               │   │   │   └── SysMessageTemplateMapper.xml
│   │   │   │   │               │   │   ├── SysMessageMapper.java
│   │   │   │   │               │   │   └── SysMessageTemplateMapper.java
│   │   │   │   │               │   ├── service/
│   │   │   │   │               │   │   ├── impl/
│   │   │   │   │               │   │   │   ├── SysMessageServiceImpl.java
│   │   │   │   │               │   │   │   └── SysMessageTemplateServiceImpl.java
│   │   │   │   │               │   │   ├── ISysMessageService.java
│   │   │   │   │               │   │   └── ISysMessageTemplateService.java
│   │   │   │   │               │   ├── util/
│   │   │   │   │               │   │   └── PushMsgUtil.java
│   │   │   │   │               │   └── websocket/
│   │   │   │   │               │       ├── SocketHandler.java
│   │   │   │   │               │       └── WebSocket.java
│   │   │   │   │               ├── monitor/
│   │   │   │   │               │   ├── actuator/
│   │   │   │   │               │   │   ├── httptrace/
│   │   │   │   │               │   │   │   ├── CustomHttpTraceEndpoint.java
│   │   │   │   │               │   │   │   └── CustomInMemoryHttpTraceRepository.java
│   │   │   │   │               │   │   └── CustomActuatorConfig.java
│   │   │   │   │               │   ├── controller/
│   │   │   │   │               │   │   ├── ActuatorMemoryController.java
│   │   │   │   │               │   │   └── ActuatorRedisController.java
│   │   │   │   │               │   ├── domain/
│   │   │   │   │               │   │   └── RedisInfo.java
│   │   │   │   │               │   ├── exception/
│   │   │   │   │               │   │   └── RedisConnectException.java
│   │   │   │   │               │   └── service/
│   │   │   │   │               │       ├── impl/
│   │   │   │   │               │       │   ├── MailHealthIndicator.java
│   │   │   │   │               │       │   └── RedisServiceImpl.java
│   │   │   │   │               │       └── RedisService.java
│   │   │   │   │               ├── ngalain/
│   │   │   │   │               │   ├── aop/
│   │   │   │   │               │   │   └── LogRecordAspect.java
│   │   │   │   │               │   ├── controller/
│   │   │   │   │               │   │   └── NgAlainController.java
│   │   │   │   │               │   └── service/
│   │   │   │   │               │       ├── impl/
│   │   │   │   │               │       │   └── NgAlainServiceImpl.java
│   │   │   │   │               │       └── NgAlainService.java
│   │   │   │   │               ├── oss/
│   │   │   │   │               │   ├── controller/
│   │   │   │   │               │   │   └── OssFileController.java
│   │   │   │   │               │   ├── entity/
│   │   │   │   │               │   │   └── OssFile.java
│   │   │   │   │               │   ├── mapper/
│   │   │   │   │               │   │   └── OssFileMapper.java
│   │   │   │   │               │   └── service/
│   │   │   │   │               │       ├── impl/
│   │   │   │   │               │       │   └── OssFileServiceImpl.java
│   │   │   │   │               │       └── IOssFileService.java
│   │   │   │   │               ├── quartz/
│   │   │   │   │               │   ├── controller/
│   │   │   │   │               │   │   └── QuartzJobController.java
│   │   │   │   │               │   ├── entity/
│   │   │   │   │               │   │   └── QuartzJob.java
│   │   │   │   │               │   ├── job/
│   │   │   │   │               │   │   ├── AsyncJob.java
│   │   │   │   │               │   │   ├── CmDemandScheduledJob.java
│   │   │   │   │               │   │   ├── CmPersonAndRelativeToShopUserSyncJob.java
│   │   │   │   │               │   │   ├── CmShopOrderPayJob.java
│   │   │   │   │               │   │   ├── CmShopOrderScheduledJob.java
│   │   │   │   │               │   │   ├── CmTicketClearDhUserJob.java
│   │   │   │   │               │   │   ├── CmTicketDhUserJob.java
│   │   │   │   │               │   │   ├── CmTicketDhVerificationUserAllJob.java
│   │   │   │   │               │   │   ├── CmTicketDhVerificationUserOneJob.java
│   │   │   │   │               │   │   ├── CmTicketDhVerificationUserTwoJob.java
│   │   │   │   │               │   │   ├── SampleJob.java
│   │   │   │   │               │   │   └── SampleParamJob.java
│   │   │   │   │               │   ├── mapper/
│   │   │   │   │               │   │   ├── xml/
│   │   │   │   │               │   │   │   └── QuartzJobMapper.xml
│   │   │   │   │               │   │   └── QuartzJobMapper.java
│   │   │   │   │               │   └── service/
│   │   │   │   │               │       ├── impl/
│   │   │   │   │               │       │   └── QuartzJobServiceImpl.java
│   │   │   │   │               │       └── IQuartzJobService.java
│   │   │   │   │               └── system/
│   │   │   │   │                   ├── cache/
│   │   │   │   │                   │   └── AuthStateRedisCache.java
│   │   │   │   │                   ├── config/
│   │   │   │   │                   │   └── AuthStateConfiguration.java
│   │   │   │   │                   ├── constant/
│   │   │   │   │                   │   └── DefIndexConst.java
│   │   │   │   │                   ├── controller/
│   │   │   │   │                   │   ├── CmCertificationInfoController.java
│   │   │   │   │                   │   ├── CommonController.java
│   │   │   │   │                   │   ├── DuplicateCheckController.java
│   │   │   │   │                   │   ├── LoginController.java
│   │   │   │   │                   │   ├── SysAnnouncementController.java
│   │   │   │   │                   │   ├── SysAnnouncementSendController.java
│   │   │   │   │                   │   ├── SysCategoryController.java
│   │   │   │   │                   │   ├── SysCheckRuleController.java
│   │   │   │   │                   │   ├── SysCommentController.java
│   │   │   │   │                   │   ├── SysDataLogController.java
│   │   │   │   │                   │   ├── SysDataSourceController.java
│   │   │   │   │                   │   ├── SysDepartController.java
│   │   │   │   │                   │   ├── SysDepartPermissionController.java
│   │   │   │   │                   │   ├── SysDepartRoleController.java
│   │   │   │   │                   │   ├── SysDictController.java
│   │   │   │   │                   │   ├── SysDictItemController.java
│   │   │   │   │                   │   ├── SysFillRuleController.java
│   │   │   │   │                   │   ├── SysFormFileController.java
│   │   │   │   │                   │   ├── SysGatewayRouteController.java
│   │   │   │   │                   │   ├── SysLogController.java
│   │   │   │   │                   │   ├── SysPermissionController.java
│   │   │   │   │                   │   ├── SysPositionController.java
│   │   │   │   │                   │   ├── SysRoleController.java
│   │   │   │   │                   │   ├── SysRoleIndexController.java
│   │   │   │   │                   │   ├── SysTableWhiteListController.java
│   │   │   │   │                   │   ├── SysTenantController.java
│   │   │   │   │                   │   ├── SysUploadController.java
│   │   │   │   │                   │   ├── SysUserAgentController.java
│   │   │   │   │                   │   ├── SysUserController.java
│   │   │   │   │                   │   ├── SysUserOnlineController.java
│   │   │   │   │                   │   ├── ThirdAppController.java
│   │   │   │   │                   │   ├── ThirdLoginController.java
│   │   │   │   │                   │   └── WechatVerifyController.java
│   │   │   │   │                   ├── entity/
│   │   │   │   │                   │   ├── CmCertificationInfo.java
│   │   │   │   │                   │   ├── SysAnnouncement.java
│   │   │   │   │                   │   ├── SysAnnouncementSend.java
│   │   │   │   │                   │   ├── SysCategory.java
│   │   │   │   │                   │   ├── SysCheckRule.java
│   │   │   │   │                   │   ├── SysComment.java
│   │   │   │   │                   │   ├── SysDataLog.java
│   │   │   │   │                   │   ├── SysDataSource.java
│   │   │   │   │                   │   ├── SysDepart.java
│   │   │   │   │                   │   ├── SysDepartPermission.java
│   │   │   │   │                   │   ├── SysDepartRole.java
│   │   │   │   │                   │   ├── SysDepartRolePermission.java
│   │   │   │   │                   │   ├── SysDepartRoleUser.java
│   │   │   │   │                   │   ├── SysDict.java
│   │   │   │   │                   │   ├── SysDictItem.java
│   │   │   │   │                   │   ├── SysFillRule.java
│   │   │   │   │                   │   ├── SysFormFile.java
│   │   │   │   │                   │   ├── SysGatewayRoute.java
│   │   │   │   │                   │   ├── SysLog.java
│   │   │   │   │                   │   ├── SysPackPermission.java
│   │   │   │   │                   │   ├── SysPermission.java
│   │   │   │   │                   │   ├── SysPermissionDataRule.java
│   │   │   │   │                   │   ├── SysPosition.java
│   │   │   │   │                   │   ├── SysRole.java
│   │   │   │   │                   │   ├── SysRoleIndex.java
│   │   │   │   │                   │   ├── SysRolePermission.java
│   │   │   │   │                   │   ├── SysTableWhiteList.java
│   │   │   │   │                   │   ├── SysTenant.java
│   │   │   │   │                   │   ├── SysTenantPack.java
│   │   │   │   │                   │   ├── SysTenantPackUser.java
│   │   │   │   │                   │   ├── SysThirdAccount.java
│   │   │   │   │                   │   ├── SysThirdAppConfig.java
│   │   │   │   │                   │   ├── SysUser.java
│   │   │   │   │                   │   ├── SysUserAgent.java
│   │   │   │   │                   │   ├── SysUserDepart.java
│   │   │   │   │                   │   ├── SysUserPosition.java
│   │   │   │   │                   │   ├── SysUserRole.java
│   │   │   │   │                   │   └── SysUserTenant.java
│   │   │   │   │                   ├── enums/
│   │   │   │   │                   │   └── OfModuleEnum.java
│   │   │   │   │                   ├── mapper/
│   │   │   │   │                   │   ├── xml/
│   │   │   │   │                   │   │   ├── CmCertificationInfoMapper.xml
│   │   │   │   │                   │   │   ├── SysAnnouncementMapper.xml
│   │   │   │   │                   │   │   ├── SysAnnouncementSendMapper.xml
│   │   │   │   │                   │   │   ├── SysCategoryMapper.xml
│   │   │   │   │                   │   │   ├── SysCheckRuleMapper.xml
│   │   │   │   │                   │   │   ├── SysCommentMapper.xml
│   │   │   │   │                   │   │   ├── SysDataLogMapper.xml
│   │   │   │   │                   │   │   ├── SysDataSourceMapper.xml
│   │   │   │   │                   │   │   ├── SysDepartMapper.xml
│   │   │   │   │                   │   │   ├── SysDepartPermissionMapper.xml
│   │   │   │   │                   │   │   ├── SysDepartRoleMapper.xml
│   │   │   │   │                   │   │   ├── SysDepartRolePermissionMapper.xml
│   │   │   │   │                   │   │   ├── SysDepartRoleUserMapper.xml
│   │   │   │   │                   │   │   ├── SysDictItemMapper.xml
│   │   │   │   │                   │   │   ├── SysDictMapper.xml
│   │   │   │   │                   │   │   ├── SysFillRuleMapper.xml
│   │   │   │   │                   │   │   ├── SysGatewayRouteMapper.xml
│   │   │   │   │                   │   │   ├── SysLogMapper.xml
│   │   │   │   │                   │   │   ├── SysPackPermissionMapper.xml
│   │   │   │   │                   │   │   ├── SysPermissionDataRuleMapper.xml
│   │   │   │   │                   │   │   ├── SysPermissionMapper.xml
│   │   │   │   │                   │   │   ├── SysPositionMapper.xml
│   │   │   │   │                   │   │   ├── SysRoleIndexMapper.xml
│   │   │   │   │                   │   │   ├── SysRoleMapper.xml
│   │   │   │   │                   │   │   ├── SysTableWhiteListMapper.xml
│   │   │   │   │                   │   │   ├── SysTenantMapper.xml
│   │   │   │   │                   │   │   ├── SysTenantPackMapper.xml
│   │   │   │   │                   │   │   ├── SysTenantPackUserMapper.xml
│   │   │   │   │                   │   │   ├── SysThirdAccountMapper.xml
│   │   │   │   │                   │   │   ├── SysThirdAppConfigMapper.xml
│   │   │   │   │                   │   │   ├── SysUserAgentMapper.xml
│   │   │   │   │                   │   │   ├── SysUserDepartMapper.xml
│   │   │   │   │                   │   │   ├── SysUserMapper.xml
│   │   │   │   │                   │   │   ├── SysUserPositionMapper.xml
│   │   │   │   │                   │   │   └── SysUserTenantMapper.xml
│   │   │   │   │                   │   ├── CmCertificationInfoMapper.java
│   │   │   │   │                   │   ├── SysAnnouncementMapper.java
│   │   │   │   │                   │   ├── SysAnnouncementSendMapper.java
│   │   │   │   │                   │   ├── SysCategoryMapper.java
│   │   │   │   │                   │   ├── SysCheckRuleMapper.java
│   │   │   │   │                   │   ├── SysCommentMapper.java
│   │   │   │   │                   │   ├── SysDataLogMapper.java
│   │   │   │   │                   │   ├── SysDataSourceMapper.java
│   │   │   │   │                   │   ├── SysDepartMapper.java
│   │   │   │   │                   │   ├── SysDepartPermissionMapper.java
│   │   │   │   │                   │   ├── SysDepartRoleMapper.java
│   │   │   │   │                   │   ├── SysDepartRolePermissionMapper.java
│   │   │   │   │                   │   ├── SysDepartRoleUserMapper.java
│   │   │   │   │                   │   ├── SysDictItemMapper.java
│   │   │   │   │                   │   ├── SysDictMapper.java
│   │   │   │   │                   │   ├── SysFillRuleMapper.java
│   │   │   │   │                   │   ├── SysFormFileMapper.java
│   │   │   │   │                   │   ├── SysGatewayRouteMapper.java
│   │   │   │   │                   │   ├── SysLogMapper.java
│   │   │   │   │                   │   ├── SysPackPermissionMapper.java
│   │   │   │   │                   │   ├── SysPermissionDataRuleMapper.java
│   │   │   │   │                   │   ├── SysPermissionMapper.java
│   │   │   │   │                   │   ├── SysPositionMapper.java
│   │   │   │   │                   │   ├── SysRoleIndexMapper.java
│   │   │   │   │                   │   ├── SysRoleMapper.java
│   │   │   │   │                   │   ├── SysRolePermissionMapper.java
│   │   │   │   │                   │   ├── SysTableWhiteListMapper.java
│   │   │   │   │                   │   ├── SysTenantMapper.java
│   │   │   │   │                   │   ├── SysTenantPackMapper.java
│   │   │   │   │                   │   ├── SysTenantPackUserMapper.java
│   │   │   │   │                   │   ├── SysThirdAccountMapper.java
│   │   │   │   │                   │   ├── SysThirdAppConfigMapper.java
│   │   │   │   │                   │   ├── SysUserAgentMapper.java
│   │   │   │   │                   │   ├── SysUserDepartMapper.java
│   │   │   │   │                   │   ├── SysUserMapper.java
│   │   │   │   │                   │   ├── SysUserPositionMapper.java
│   │   │   │   │                   │   ├── SysUserRoleMapper.java
│   │   │   │   │                   │   └── SysUserTenantMapper.java
│   │   │   │   │                   ├── model/
│   │   │   │   │                   │   ├── AnnouncementSendModel.java
│   │   │   │   │                   │   ├── AppWxModel.java
│   │   │   │   │                   │   ├── DepartIdModel.java
│   │   │   │   │                   │   ├── DuplicateCheckVo.java
│   │   │   │   │                   │   ├── SysDepartTreeModel.java
│   │   │   │   │                   │   ├── SysDictTree.java
│   │   │   │   │                   │   ├── SysLoginModel.java
│   │   │   │   │                   │   ├── SysPermissionTree.java
│   │   │   │   │                   │   ├── SysUserSysDepartModel.java
│   │   │   │   │                   │   ├── ThirdLoginModel.java
│   │   │   │   │                   │   ├── TreeModel.java
│   │   │   │   │                   │   └── TreeSelectModel.java
│   │   │   │   │                   ├── rule/
│   │   │   │   │                   │   ├── CategoryCodeRule.java
│   │   │   │   │                   │   ├── JobNumberRule.java
│   │   │   │   │                   │   ├── OrderNumberRule.java
│   │   │   │   │                   │   ├── OrgCodeRule.java
│   │   │   │   │                   │   ├── PersonDemandRule.java
│   │   │   │   │                   │   └── ProductNumberRule.java
│   │   │   │   │                   ├── security/
│   │   │   │   │                   │   └── DictQueryBlackListHandler.java
│   │   │   │   │                   ├── service/
│   │   │   │   │                   │   ├── impl/
│   │   │   │   │                   │   │   ├── CmCertificationInfoServiceImpl.java
│   │   │   │   │                   │   │   ├── ImportFileServiceImpl.java
│   │   │   │   │                   │   │   ├── SysAnnouncementSendServiceImpl.java
│   │   │   │   │                   │   │   ├── SysAnnouncementServiceImpl.java
│   │   │   │   │                   │   │   ├── SysBaseApiImpl.java
│   │   │   │   │                   │   │   ├── SysCategoryServiceImpl.java
│   │   │   │   │                   │   │   ├── SysCheckRuleServiceImpl.java
│   │   │   │   │                   │   │   ├── SysCommentServiceImpl.java
│   │   │   │   │                   │   │   ├── SysDataLogServiceImpl.java
│   │   │   │   │                   │   │   ├── SysDataSourceServiceImpl.java
│   │   │   │   │                   │   │   ├── SysDepartPermissionServiceImpl.java
│   │   │   │   │                   │   │   ├── SysDepartRolePermissionServiceImpl.java
│   │   │   │   │                   │   │   ├── SysDepartRoleServiceImpl.java
│   │   │   │   │                   │   │   ├── SysDepartRoleUserServiceImpl.java
│   │   │   │   │                   │   │   ├── SysDepartServiceImpl.java
│   │   │   │   │                   │   │   ├── SysDictItemServiceImpl.java
│   │   │   │   │                   │   │   ├── SysDictServiceImpl.java
│   │   │   │   │                   │   │   ├── SysFillRuleServiceImpl.java
│   │   │   │   │                   │   │   ├── SysFormFileServiceImpl.java
│   │   │   │   │                   │   │   ├── SysGatewayRouteServiceImpl.java
│   │   │   │   │                   │   │   ├── SysLogServiceImpl.java
│   │   │   │   │                   │   │   ├── SysPackPermissionServiceImpl.java
│   │   │   │   │                   │   │   ├── SysPermissionDataRuleImpl.java
│   │   │   │   │                   │   │   ├── SysPermissionServiceImpl.java
│   │   │   │   │                   │   │   ├── SysPositionServiceImpl.java
│   │   │   │   │                   │   │   ├── SysRoleIndexServiceImpl.java
│   │   │   │   │                   │   │   ├── SysRolePermissionServiceImpl.java
│   │   │   │   │                   │   │   ├── SysRoleServiceImpl.java
│   │   │   │   │                   │   │   ├── SysTableWhiteListServiceImpl.java
│   │   │   │   │                   │   │   ├── SysTenantPackServiceImpl.java
│   │   │   │   │                   │   │   ├── SysTenantServiceImpl.java
│   │   │   │   │                   │   │   ├── SysThirdAccountServiceImpl.java
│   │   │   │   │                   │   │   ├── SysThirdAppConfigServiceImpl.java
│   │   │   │   │                   │   │   ├── SysUserAgentServiceImpl.java
│   │   │   │   │                   │   │   ├── SysUserDepartServiceImpl.java
│   │   │   │   │                   │   │   ├── SysUserPositionServiceImpl.java
│   │   │   │   │                   │   │   ├── SysUserRoleServiceImpl.java
│   │   │   │   │                   │   │   ├── SysUserServiceImpl.java
│   │   │   │   │                   │   │   ├── SysUserTenantServiceImpl.java
│   │   │   │   │                   │   │   ├── ThirdAppDingtalkServiceImpl.java
│   │   │   │   │                   │   │   └── ThirdAppWechatEnterpriseServiceImpl.java
│   │   │   │   │                   │   ├── ICmCertificationInfoService.java
│   │   │   │   │                   │   ├── ISysAnnouncementSendService.java
│   │   │   │   │                   │   ├── ISysAnnouncementService.java
│   │   │   │   │                   │   ├── ISysCategoryService.java
│   │   │   │   │                   │   ├── ISysCheckRuleService.java
│   │   │   │   │                   │   ├── ISysCommentService.java
│   │   │   │   │                   │   ├── ISysDataLogService.java
│   │   │   │   │                   │   ├── ISysDataSourceService.java
│   │   │   │   │                   │   ├── ISysDepartPermissionService.java
│   │   │   │   │                   │   ├── ISysDepartRolePermissionService.java
│   │   │   │   │                   │   ├── ISysDepartRoleService.java
│   │   │   │   │                   │   ├── ISysDepartRoleUserService.java
│   │   │   │   │                   │   ├── ISysDepartService.java
│   │   │   │   │                   │   ├── ISysDictItemService.java
│   │   │   │   │                   │   ├── ISysDictService.java
│   │   │   │   │                   │   ├── ISysFillRuleService.java
│   │   │   │   │                   │   ├── ISysFormFileService.java
│   │   │   │   │                   │   ├── ISysGatewayRouteService.java
│   │   │   │   │                   │   ├── ISysLogService.java
│   │   │   │   │                   │   ├── ISysPackPermissionService.java
│   │   │   │   │                   │   ├── ISysPermissionDataRuleService.java
│   │   │   │   │                   │   ├── ISysPermissionService.java
│   │   │   │   │                   │   ├── ISysPositionService.java
│   │   │   │   │                   │   ├── ISysRoleIndexService.java
│   │   │   │   │                   │   ├── ISysRolePermissionService.java
│   │   │   │   │                   │   ├── ISysRoleService.java
│   │   │   │   │                   │   ├── ISysTableWhiteListService.java
│   │   │   │   │                   │   ├── ISysTenantPackService.java
│   │   │   │   │                   │   ├── ISysTenantService.java
│   │   │   │   │                   │   ├── ISysThirdAccountService.java
│   │   │   │   │                   │   ├── ISysThirdAppConfigService.java
│   │   │   │   │                   │   ├── ISysUserAgentService.java
│   │   │   │   │                   │   ├── ISysUserDepartService.java
│   │   │   │   │                   │   ├── ISysUserPositionService.java
│   │   │   │   │                   │   ├── ISysUserRoleService.java
│   │   │   │   │                   │   ├── ISysUserService.java
│   │   │   │   │                   │   ├── ISysUserTenantService.java
│   │   │   │   │                   │   └── IThirdAppService.java
│   │   │   │   │                   ├── sysConfig/
│   │   │   │   │                   │   ├── controller/
│   │   │   │   │                   │   │   └── CmSysConfigController.java
│   │   │   │   │                   │   ├── entity/
│   │   │   │   │                   │   │   ├── CmSysConfig.java
│   │   │   │   │                   │   │   └── Services.java
│   │   │   │   │                   │   ├── mapper/
│   │   │   │   │                   │   │   ├── xml/
│   │   │   │   │                   │   │   │   └── CmSysConfigMapper.xml
│   │   │   │   │                   │   │   └── CmSysConfigMapper.java
│   │   │   │   │                   │   ├── service/
│   │   │   │   │                   │   │   ├── impl/
│   │   │   │   │                   │   │   │   └── CmSysConfigServiceImpl.java
│   │   │   │   │                   │   │   └── ICmSysConfigService.java
│   │   │   │   │                   │   └── utils/
│   │   │   │   │                   │       └── IntentRecognizer.java
│   │   │   │   │                   ├── util/
│   │   │   │   │                   │   ├── AppWxUtils.java
│   │   │   │   │                   │   ├── FindsDepartsChildrenUtil.java
│   │   │   │   │                   │   ├── JsonUtils.java
│   │   │   │   │                   │   ├── PermissionDataUtil.java
│   │   │   │   │                   │   ├── RandImageUtil.java
│   │   │   │   │                   │   ├── SecurityUtil.java
│   │   │   │   │                   │   ├── StreamUtils.java
│   │   │   │   │                   │   ├── StringUtils.java
│   │   │   │   │                   │   ├── WorkflowUtils.java
│   │   │   │   │                   │   └── XssUtils.java
│   │   │   │   │                   └── vo/
│   │   │   │   │                       ├── lowapp/
│   │   │   │   │                       │   ├── AppExportUserVo.java
│   │   │   │   │                       │   ├── DepartAndUserInfo.java
│   │   │   │   │                       │   ├── DepartInfo.java
│   │   │   │   │                       │   ├── ExportDepartVo.java
│   │   │   │   │                       │   ├── SysDictVo.java
│   │   │   │   │                       │   └── UpdateDepartInfo.java
│   │   │   │   │                       ├── tenant/
│   │   │   │   │                       │   ├── TenantDepartAuthInfo.java
│   │   │   │   │                       │   ├── TenantPackAuth.java
│   │   │   │   │                       │   ├── TenantPackModel.java
│   │   │   │   │                       │   ├── TenantPackUser.java
│   │   │   │   │                       │   ├── TenantPackUserCount.java
│   │   │   │   │                       │   ├── UserDepart.java
│   │   │   │   │                       │   └── UserPosition.java
│   │   │   │   │                       ├── thirdapp/
│   │   │   │   │                       │   ├── JdtDepartmentTreeVo.java
│   │   │   │   │                       │   ├── JwDepartmentTreeVo.java
│   │   │   │   │                       │   ├── JwSysUserDepartVo.java
│   │   │   │   │                       │   ├── JwUserDepartVo.java
│   │   │   │   │                       │   └── SyncInfoVo.java
│   │   │   │   │                       ├── OpenAccountNotifyVo.java
│   │   │   │   │                       ├── RefundResultNotifyVO.java
│   │   │   │   │                       ├── SysCommentFileVo.java
│   │   │   │   │                       ├── SysCommentVO.java
│   │   │   │   │                       ├── SysDepartExportVo.java
│   │   │   │   │                       ├── SysDepartUsersVO.java
│   │   │   │   │                       ├── SysDictPage.java
│   │   │   │   │                       ├── SysUserDepVo.java
│   │   │   │   │                       ├── SysUserOnlineVO.java
│   │   │   │   │                       ├── SysUserPositionVo.java
│   │   │   │   │                       ├── SysUserRoleCountVo.java
│   │   │   │   │                       ├── SysUserRoleVO.java
│   │   │   │   │                       ├── SysUserTenantVo.java
│   │   │   │   │                       └── UserAvatar.java
│   │   │   │   └── resources/
│   │   │   │       ├── jeecg/
│   │   │   │       │   ├── code-template/
│   │   │   │       │   │   ├── one/
│   │   │   │       │   │   │   └── java/
│   │   │   │       │   │   │       └── ${bussiPackage}/
│   │   │   │       │   │   │           └── ${entityPackage}/
│   │   │   │       │   │   │               ├── controller/
│   │   │   │       │   │   │               │   └── ${entityName}Controller.javai
│   │   │   │       │   │   │               ├── entity/
│   │   │   │       │   │   │               │   └── ${entityName}.javai
│   │   │   │       │   │   │               ├── mapper/
│   │   │   │       │   │   │               │   ├── xml/
│   │   │   │       │   │   │               │   │   └── ${entityName}Mapper.xml
│   │   │   │       │   │   │               │   └── ${entityName}Mapper.javai
│   │   │   │       │   │   │               ├── service/
│   │   │   │       │   │   │               │   ├── impl/
│   │   │   │       │   │   │               │   │   └── ${entityName}ServiceImpl.javai
│   │   │   │       │   │   │               │   └── I${entityName}Service.javai
│   │   │   │       │   │   │               ├── uniapp/
│   │   │   │       │   │   │               │   ├── ${entityName}Form.vuei
│   │   │   │       │   │   │               │   └── ${entityName}List.vuei
│   │   │   │       │   │   │               ├── vue/
│   │   │   │       │   │   │               │   ├── modules/
│   │   │   │       │   │   │               │   │   ├── ${entityName}Modal__Style#Drawer.vuei
│   │   │   │       │   │   │               │   │   └── ${entityName}Modal.vuei
│   │   │   │       │   │   │               │   └── ${entityName}List.vuei
│   │   │   │       │   │   │               └── vue3/
│   │   │   │       │   │   │                   ├── modules/
│   │   │   │       │   │   │                   │   └── ${entityName}Modal.vuei
│   │   │   │       │   │   │                   ├── ${entityName}__api.tsi
│   │   │   │       │   │   │                   ├── ${entityName}__data.tsi
│   │   │   │       │   │   │                   └── ${entityName}List.vuei
│   │   │   │       │   │   ├── one2/
│   │   │   │       │   │   │   └── java/
│   │   │   │       │   │   │       └── ${bussiPackage}/
│   │   │   │       │   │   │           ├── controller/
│   │   │   │       │   │   │           │   └── ${entityPackage}/
│   │   │   │       │   │   │           │       └── ${entityName}Controller.javai
│   │   │   │       │   │   │           ├── entity/
│   │   │   │       │   │   │           │   └── ${entityPackage}/
│   │   │   │       │   │   │           │       └── ${entityName}.javai
│   │   │   │       │   │   │           ├── mapper/
│   │   │   │       │   │   │           │   └── ${entityPackage}/
│   │   │   │       │   │   │           │       ├── xml/
│   │   │   │       │   │   │           │       │   └── ${entityName}Mapper.xml
│   │   │   │       │   │   │           │       └── ${entityName}Mapper.javai
│   │   │   │       │   │   │           ├── service/
│   │   │   │       │   │   │           │   └── ${entityPackage}/
│   │   │   │       │   │   │           │       ├── impl/
│   │   │   │       │   │   │           │       │   └── ${entityName}ServiceImpl.javai
│   │   │   │       │   │   │           │       └── I${entityName}Service.javai
│   │   │   │       │   │   │           ├── vue/
│   │   │   │       │   │   │           │   └── ${entityPackage}/
│   │   │   │       │   │   │           │       ├── modules/
│   │   │   │       │   │   │           │       │   ├── ${entityName}Modal__Style#Drawer.vuei
│   │   │   │       │   │   │           │       │   └── ${entityName}Modal.vuei
│   │   │   │       │   │   │           │       └── ${entityName}List.vuei
│   │   │   │       │   │   │           └── vue3/
│   │   │   │       │   │   │               └── ${entityPackage}/
│   │   │   │       │   │   │                   ├── modules/
│   │   │   │       │   │   │                   │   └── ${entityName}Modal.vuei
│   │   │   │       │   │   │                   ├── ${entityName}__api.tsi
│   │   │   │       │   │   │                   ├── ${entityName}__data.tsi
│   │   │   │       │   │   │                   └── ${entityName}List.vuei
│   │   │   │       │   │   ├── onetomany/
│   │   │   │       │   │   │   └── java/
│   │   │   │       │   │   │       └── ${bussiPackage}/
│   │   │   │       │   │   │           └── ${entityPackage}/
│   │   │   │       │   │   │               ├── controller/
│   │   │   │       │   │   │               │   └── ${entityName}Controller.javai
│   │   │   │       │   │   │               ├── entity/
│   │   │   │       │   │   │               │   ├── [1-n]Entity.javai
│   │   │   │       │   │   │               │   └── ${entityName}.javai
│   │   │   │       │   │   │               ├── mapper/
│   │   │   │       │   │   │               │   ├── xml/
│   │   │   │       │   │   │               │   │   ├── [1-n]Mapper.xml
│   │   │   │       │   │   │               │   │   └── ${entityName}Mapper.xml
│   │   │   │       │   │   │               │   ├── [1-n]Mapper.javai
│   │   │   │       │   │   │               │   └── ${entityName}Mapper.javai
│   │   │   │       │   │   │               ├── service/
│   │   │   │       │   │   │               │   ├── impl/
│   │   │   │       │   │   │               │   │   ├── [1-n]ServiceImpl.javai
│   │   │   │       │   │   │               │   │   └── ${entityName}ServiceImpl.javai
│   │   │   │       │   │   │               │   ├── [1-n]Service.javai
│   │   │   │       │   │   │               │   └── I${entityName}Service.javai
│   │   │   │       │   │   │               ├── vo/
│   │   │   │       │   │   │               │   └── ${entityName}Page.javai
│   │   │   │       │   │   │               ├── vue/
│   │   │   │       │   │   │               │   ├── modules/
│   │   │   │       │   │   │               │   │   ├── ${entityName}Form.vuei
│   │   │   │       │   │   │               │   │   └── ${entityName}Modal.vuei
│   │   │   │       │   │   │               │   └── ${entityName}List.vuei
│   │   │   │       │   │   │               └── vue3/
│   │   │   │       │   │   │                   ├── modules/
│   │   │   │       │   │   │                   │   └── ${entityName}Modal.vuei
│   │   │   │       │   │   │                   ├── ${entityName}__api.tsi
│   │   │   │       │   │   │                   ├── ${entityName}__data.tsi
│   │   │   │       │   │   │                   └── ${entityName}List.vuei
│   │   │   │       │   │   └── onetomany2/
│   │   │   │       │   │       └── java/
│   │   │   │       │   │           └── ${bussiPackage}/
│   │   │   │       │   │               └── ${entityPackage}/
│   │   │   │       │   │                   ├── controller/
│   │   │   │       │   │                   │   └── ${entityName}Controller.javai
│   │   │   │       │   │                   ├── entity/
│   │   │   │       │   │                   │   ├── [1-n]Entity.javai
│   │   │   │       │   │                   │   └── ${entityName}.javai
│   │   │   │       │   │                   ├── mapper/
│   │   │   │       │   │                   │   ├── xml/
│   │   │   │       │   │                   │   │   ├── [1-n]Mapper.xml
│   │   │   │       │   │                   │   │   └── ${entityName}Mapper.xml
│   │   │   │       │   │                   │   ├── [1-n]Mapper.javai
│   │   │   │       │   │                   │   └── ${entityName}Mapper.javai
│   │   │   │       │   │                   ├── service/
│   │   │   │       │   │                   │   ├── impl/
│   │   │   │       │   │                   │   │   ├── [1-n]ServiceImpl.javai
│   │   │   │       │   │                   │   │   └── ${entityName}ServiceImpl.javai
│   │   │   │       │   │                   │   ├── [1-n]Service.javai
│   │   │   │       │   │                   │   └── I${entityName}Service.javai
│   │   │   │       │   │                   ├── vo/
│   │   │   │       │   │                   │   └── ${entityName}Page.javai
│   │   │   │       │   │                   ├── vue/
│   │   │   │       │   │                   │   ├── modules/
│   │   │   │       │   │                   │   │   ├── [1-n]Modal.vuei
│   │   │   │       │   │                   │   │   └── ${entityName}Modal.vuei
│   │   │   │       │   │                   │   ├── [1-n]List.vuei
│   │   │   │       │   │                   │   └── ${entityName}List.vuei
│   │   │   │       │   │                   └── vue3/
│   │   │   │       │   │                       ├── modules/
│   │   │   │       │   │                       │   ├── [1-n]Modal.vuei
│   │   │   │       │   │                       │   └── ${entityName}Modal.vuei
│   │   │   │       │   │                       ├── [1-n]List.vuei
│   │   │   │       │   │                       ├── ${entityName}__api.tsi
│   │   │   │       │   │                       ├── ${entityName}__data.tsi
│   │   │   │       │   │                       └── ${entityName}List.vuei
│   │   │   │       │   └── code-template-online/
│   │   │   │       │       ├── common/
│   │   │   │       │       │   ├── form/
│   │   │   │       │       │   │   ├── native/
│   │   │   │       │       │   │   │   ├── vue3NativeComponents.ftl
│   │   │   │       │       │   │   │   ├── vue3NativeForm.ftl
│   │   │   │       │       │   │   │   ├── vue3NativeImport.ftl
│   │   │   │       │       │   │   │   ├── vue3NativeSearch.ftl
│   │   │   │       │       │   │   │   └── vueNativeSearchStyle.ftl
│   │   │   │       │       │   │   ├── vue3Jvxepopup.ftl
│   │   │   │       │       │   │   ├── vue3popup.ftl
│   │   │   │       │       │   │   └── vue3SearchStyle.ftl
│   │   │   │       │       │   ├── init/
│   │   │   │       │       │   │   ├── native/
│   │   │   │       │       │   │   │   ├── vue3NativeInitValue.ftl
│   │   │   │       │       │   │   │   ├── vue3NativeMainInitValue.ftl
│   │   │   │       │       │   │   │   └── vue3NativeSubInitValue.ftl
│   │   │   │       │       │   │   ├── initValue.ftl
│   │   │   │       │       │   │   └── initValueSub.ftl
│   │   │   │       │       │   ├── sql/
│   │   │   │       │       │   │   └── menu_insert.ftl
│   │   │   │       │       │   ├── validatorRulesTemplate/
│   │   │   │       │       │   │   ├── native/
│   │   │   │       │       │   │   │   ├── vue3CoreNative.ftl
│   │   │   │       │       │   │   │   └── vue3MainNative.ftl
│   │   │   │       │       │   │   ├── core.ftl
│   │   │   │       │       │   │   ├── main.ftl
│   │   │   │       │       │   │   ├── sub-vue3.ftl
│   │   │   │       │       │   │   └── sub.ftl
│   │   │   │       │       │   ├── blob.ftl
│   │   │   │       │       │   └── utils.ftl
│   │   │   │       │       ├── default/
│   │   │   │       │       │   ├── one/
│   │   │   │       │       │   │   └── java/
│   │   │   │       │       │   │       └── ${bussiPackage}/
│   │   │   │       │       │   │           └── ${entityPackage}/
│   │   │   │       │       │   │               ├── controller/
│   │   │   │       │       │   │               │   └── ${entityName}Controller.javai
│   │   │   │       │       │   │               ├── entity/
│   │   │   │       │       │   │               │   └── ${entityName}.javai
│   │   │   │       │       │   │               ├── mapper/
│   │   │   │       │       │   │               │   ├── xml/
│   │   │   │       │       │   │               │   │   └── ${entityName}Mapper.xml
│   │   │   │       │       │   │               │   └── ${entityName}Mapper.javai
│   │   │   │       │       │   │               ├── service/
│   │   │   │       │       │   │               │   ├── impl/
│   │   │   │       │       │   │               │   │   └── ${entityName}ServiceImpl.javai
│   │   │   │       │       │   │               │   └── I${entityName}Service.javai
│   │   │   │       │       │   │               ├── uniapp/
│   │   │   │       │       │   │               │   ├── ${entityName}Form.vue
│   │   │   │       │       │   │               │   └── ${entityName}List.vue
│   │   │   │       │       │   │               ├── vue/
│   │   │   │       │       │   │               │   ├── modules/
│   │   │   │       │       │   │               │   │   ├── ${entityName}Form.vuei
│   │   │   │       │       │   │               │   │   ├── ${entityName}Modal__Style#Drawer.vuei
│   │   │   │       │       │   │               │   │   └── ${entityName}Modal.vuei
│   │   │   │       │       │   │               │   ├── ${entityName}List.vuei
│   │   │   │       │       │   │               │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       │   │               ├── vue3/
│   │   │   │       │       │   │               │   ├── components/
│   │   │   │       │       │   │               │   │   ├── ${entityName}Form.vuei
│   │   │   │       │       │   │               │   │   └── ${entityName}Modal.vuei
│   │   │   │       │       │   │               │   ├── ${entityName}__api.tsi
│   │   │   │       │       │   │               │   ├── ${entityName}__data.tsi
│   │   │   │       │       │   │               │   ├── ${entityName}List.vuei
│   │   │   │       │       │   │               │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       │   │               └── vue3Native/
│   │   │   │       │       │   │                   ├── components/
│   │   │   │       │       │   │                   │   ├── ${entityName}Form.vuei
│   │   │   │       │       │   │                   │   └── ${entityName}Modal.vuei
│   │   │   │       │       │   │                   ├── ${entityName}__api.tsi
│   │   │   │       │       │   │                   ├── ${entityName}__data.tsi
│   │   │   │       │       │   │                   ├── ${entityName}List.vuei
│   │   │   │       │       │   │                   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       │   ├── onetomany/
│   │   │   │       │       │   │   └── java/
│   │   │   │       │       │   │       └── ${bussiPackage}/
│   │   │   │       │       │   │           └── ${entityPackage}/
│   │   │   │       │       │   │               ├── controller/
│   │   │   │       │       │   │               │   └── ${entityName}Controller.javai
│   │   │   │       │       │   │               ├── entity/
│   │   │   │       │       │   │               │   ├── [1-n]Entity.javai
│   │   │   │       │       │   │               │   └── ${entityName}.javai
│   │   │   │       │       │   │               ├── mapper/
│   │   │   │       │       │   │               │   ├── xml/
│   │   │   │       │       │   │               │   │   ├── [1-n]Mapper.xml
│   │   │   │       │       │   │               │   │   └── ${entityName}Mapper.xml
│   │   │   │       │       │   │               │   ├── [1-n]Mapper.javai
│   │   │   │       │       │   │               │   └── ${entityName}Mapper.javai
│   │   │   │       │       │   │               ├── service/
│   │   │   │       │       │   │               │   ├── impl/
│   │   │   │       │       │   │               │   │   ├── [1-n]ServiceImpl.javai
│   │   │   │       │       │   │               │   │   └── ${entityName}ServiceImpl.javai
│   │   │   │       │       │   │               │   ├── [1-n]Service.javai
│   │   │   │       │       │   │               │   └── I${entityName}Service.javai
│   │   │   │       │       │   │               ├── vo/
│   │   │   │       │       │   │               │   └── ${entityName}Page.javai
│   │   │   │       │       │   │               └── vue/
│   │   │   │       │       │   │                   ├── modules/
│   │   │   │       │       │   │                   │   ├── [1-n]Form.vuei
│   │   │   │       │       │   │                   │   ├── ${entityName}Form.vuei
│   │   │   │       │       │   │                   │   └── ${entityName}Modal.vuei
│   │   │   │       │       │   │                   ├── ${entityName}List.vuei
│   │   │   │       │       │   │                   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       │   └── tree/
│   │   │   │       │       │       └── java/
│   │   │   │       │       │           └── ${bussiPackage}/
│   │   │   │       │       │               └── ${entityPackage}/
│   │   │   │       │       │                   ├── controller/
│   │   │   │       │       │                   │   └── ${entityName}Controller.javai
│   │   │   │       │       │                   ├── entity/
│   │   │   │       │       │                   │   └── ${entityName}.javai
│   │   │   │       │       │                   ├── mapper/
│   │   │   │       │       │                   │   ├── xml/
│   │   │   │       │       │                   │   │   └── ${entityName}Mapper.xml
│   │   │   │       │       │                   │   └── ${entityName}Mapper.javai
│   │   │   │       │       │                   ├── service/
│   │   │   │       │       │                   │   ├── impl/
│   │   │   │       │       │                   │   │   └── ${entityName}ServiceImpl.javai
│   │   │   │       │       │                   │   └── I${entityName}Service.javai
│   │   │   │       │       │                   ├── vue/
│   │   │   │       │       │                   │   ├── modules/
│   │   │   │       │       │                   │   │   └── ${entityName}Modal.vuei
│   │   │   │       │       │                   │   ├── ${entityName}List.vuei
│   │   │   │       │       │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       │                   ├── vue3/
│   │   │   │       │       │                   │   ├── components/
│   │   │   │       │       │                   │   │   ├── ${entityName}Form.vuei
│   │   │   │       │       │                   │   │   └── ${entityName}Modal.vuei
│   │   │   │       │       │                   │   ├── ${entityName}__api.tsi
│   │   │   │       │       │                   │   ├── ${entityName}__data.tsi
│   │   │   │       │       │                   │   ├── ${entityName}List.vuei
│   │   │   │       │       │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       │                   └── vue3Native/
│   │   │   │       │       │                       ├── components/
│   │   │   │       │       │                       │   ├── ${entityName}Form.vuei
│   │   │   │       │       │                       │   └── ${entityName}Modal.vuei
│   │   │   │       │       │                       ├── ${entityName}__api.tsi
│   │   │   │       │       │                       ├── ${entityName}__data.tsi
│   │   │   │       │       │                       ├── ${entityName}List.vuei
│   │   │   │       │       │                       └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       ├── erp/
│   │   │   │       │       │   └── onetomany/
│   │   │   │       │       │       └── java/
│   │   │   │       │       │           └── ${bussiPackage}/
│   │   │   │       │       │               └── ${entityPackage}/
│   │   │   │       │       │                   ├── controller/
│   │   │   │       │       │                   │   └── ${entityName}Controller.javai
│   │   │   │       │       │                   ├── entity/
│   │   │   │       │       │                   │   ├── [1-n]Entity.javai
│   │   │   │       │       │                   │   └── ${entityName}.javai
│   │   │   │       │       │                   ├── mapper/
│   │   │   │       │       │                   │   ├── xml/
│   │   │   │       │       │                   │   │   ├── [1-n]Mapper.xml
│   │   │   │       │       │                   │   │   └── ${entityName}Mapper.xml
│   │   │   │       │       │                   │   ├── [1-n]Mapper.javai
│   │   │   │       │       │                   │   └── ${entityName}Mapper.javai
│   │   │   │       │       │                   ├── service/
│   │   │   │       │       │                   │   ├── impl/
│   │   │   │       │       │                   │   │   ├── [1-n]ServiceImpl.javai
│   │   │   │       │       │                   │   │   └── ${entityName}ServiceImpl.javai
│   │   │   │       │       │                   │   ├── [1-n]Service.javai
│   │   │   │       │       │                   │   └── I${entityName}Service.javai
│   │   │   │       │       │                   ├── vue/
│   │   │   │       │       │                   │   ├── modules/
│   │   │   │       │       │                   │   │   ├── [1-n]Modal.vuei
│   │   │   │       │       │                   │   │   └── ${entityName}Modal.vuei
│   │   │   │       │       │                   │   ├── [1-n]List.vuei
│   │   │   │       │       │                   │   ├── ${entityName}List.vuei
│   │   │   │       │       │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       │                   ├── vue3/
│   │   │   │       │       │                   │   ├── components/
│   │   │   │       │       │                   │   │   ├── [1-n]Modal.vuei
│   │   │   │       │       │                   │   │   └── ${entityName}Modal.vuei
│   │   │   │       │       │                   │   ├── [1-n]List.vuei
│   │   │   │       │       │                   │   ├── ${entityName}__api.tsi
│   │   │   │       │       │                   │   ├── ${entityName}__data.tsi
│   │   │   │       │       │                   │   ├── ${entityName}List.vuei
│   │   │   │       │       │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       │                   └── vue3Native/
│   │   │   │       │       │                       ├── components/
│   │   │   │       │       │                       │   ├── [1-n]Form.vuei
│   │   │   │       │       │                       │   ├── [1-n]Modal.vuei
│   │   │   │       │       │                       │   ├── ${entityName}Form.vuei
│   │   │   │       │       │                       │   └── ${entityName}Modal.vuei
│   │   │   │       │       │                       ├── [1-n]List.vuei
│   │   │   │       │       │                       ├── ${entityName}__api.tsi
│   │   │   │       │       │                       ├── ${entityName}__data.tsi
│   │   │   │       │       │                       ├── ${entityName}List.vuei
│   │   │   │       │       │                       └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       ├── inner-table/
│   │   │   │       │       │   └── onetomany/
│   │   │   │       │       │       └── java/
│   │   │   │       │       │           └── ${bussiPackage}/
│   │   │   │       │       │               └── ${entityPackage}/
│   │   │   │       │       │                   ├── controller/
│   │   │   │       │       │                   │   └── ${entityName}Controller.javai
│   │   │   │       │       │                   ├── entity/
│   │   │   │       │       │                   │   ├── [1-n]Entity.javai
│   │   │   │       │       │                   │   └── ${entityName}.javai
│   │   │   │       │       │                   ├── mapper/
│   │   │   │       │       │                   │   ├── xml/
│   │   │   │       │       │                   │   │   ├── [1-n]Mapper.xml
│   │   │   │       │       │                   │   │   └── ${entityName}Mapper.xml
│   │   │   │       │       │                   │   ├── [1-n]Mapper.javai
│   │   │   │       │       │                   │   └── ${entityName}Mapper.javai
│   │   │   │       │       │                   ├── service/
│   │   │   │       │       │                   │   ├── impl/
│   │   │   │       │       │                   │   │   ├── [1-n]ServiceImpl.javai
│   │   │   │       │       │                   │   │   └── ${entityName}ServiceImpl.javai
│   │   │   │       │       │                   │   ├── [1-n]Service.javai
│   │   │   │       │       │                   │   └── I${entityName}Service.javai
│   │   │   │       │       │                   ├── vo/
│   │   │   │       │       │                   │   └── ${entityName}Page.javai
│   │   │   │       │       │                   ├── vue/
│   │   │   │       │       │                   │   ├── modules/
│   │   │   │       │       │                   │   │   ├── [1-n]Form.vuei
│   │   │   │       │       │                   │   │   ├── ${entityName}Form.vuei
│   │   │   │       │       │                   │   │   └── ${entityName}Modal.vuei
│   │   │   │       │       │                   │   ├── subTables/
│   │   │   │       │       │                   │   │   └── [1-n]SubTable.vuei
│   │   │   │       │       │                   │   ├── ${entityName}List.vuei
│   │   │   │       │       │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       │                   └── vue3/
│   │   │   │       │       │                       ├── components/
│   │   │   │       │       │                       │   ├── [1-n]Form.vuei
│   │   │   │       │       │                       │   ├── ${entityName}Form.vuei
│   │   │   │       │       │                       │   └── ${entityName}Modal.vuei
│   │   │   │       │       │                       ├── subTables/
│   │   │   │       │       │                       │   └── [1-n]SubTable.vuei
│   │   │   │       │       │                       ├── ${entityName}__api.tsi
│   │   │   │       │       │                       ├── ${entityName}__data.tsi
│   │   │   │       │       │                       ├── ${entityName}List.vuei
│   │   │   │       │       │                       └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       ├── jvxe/
│   │   │   │       │       │   └── onetomany/
│   │   │   │       │       │       └── java/
│   │   │   │       │       │           └── ${bussiPackage}/
│   │   │   │       │       │               └── ${entityPackage}/
│   │   │   │       │       │                   ├── controller/
│   │   │   │       │       │                   │   └── ${entityName}Controller.javai
│   │   │   │       │       │                   ├── entity/
│   │   │   │       │       │                   │   ├── [1-n]Entity.javai
│   │   │   │       │       │                   │   └── ${entityName}.javai
│   │   │   │       │       │                   ├── mapper/
│   │   │   │       │       │                   │   ├── xml/
│   │   │   │       │       │                   │   │   ├── [1-n]Mapper.xml
│   │   │   │       │       │                   │   │   └── ${entityName}Mapper.xml
│   │   │   │       │       │                   │   ├── [1-n]Mapper.javai
│   │   │   │       │       │                   │   └── ${entityName}Mapper.javai
│   │   │   │       │       │                   ├── service/
│   │   │   │       │       │                   │   ├── impl/
│   │   │   │       │       │                   │   │   ├── [1-n]ServiceImpl.javai
│   │   │   │       │       │                   │   │   └── ${entityName}ServiceImpl.javai
│   │   │   │       │       │                   │   ├── [1-n]Service.javai
│   │   │   │       │       │                   │   └── I${entityName}Service.javai
│   │   │   │       │       │                   ├── vo/
│   │   │   │       │       │                   │   └── ${entityName}Page.javai
│   │   │   │       │       │                   ├── vue/
│   │   │   │       │       │                   │   ├── modules/
│   │   │   │       │       │                   │   │   ├── [1-n]Form.vuei
│   │   │   │       │       │                   │   │   ├── ${entityName}Form.vuei
│   │   │   │       │       │                   │   │   └── ${entityName}Modal.vuei
│   │   │   │       │       │                   │   ├── ${entityName}List.vuei
│   │   │   │       │       │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       │                   ├── vue3/
│   │   │   │       │       │                   │   ├── components/
│   │   │   │       │       │                   │   │   ├── [1-n]Form.vuei
│   │   │   │       │       │                   │   │   ├── ${entityName}Form.vuei
│   │   │   │       │       │                   │   │   └── ${entityName}Modal.vuei
│   │   │   │       │       │                   │   ├── ${entityName}__api.tsi
│   │   │   │       │       │                   │   ├── ${entityName}__data.tsi
│   │   │   │       │       │                   │   ├── ${entityName}List.vuei
│   │   │   │       │       │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       │                   └── vue3Native/
│   │   │   │       │       │                       ├── components/
│   │   │   │       │       │                       │   ├── [1-n]Form.vuei
│   │   │   │       │       │                       │   ├── ${entityName}Form.vuei
│   │   │   │       │       │                       │   └── ${entityName}Modal.vuei
│   │   │   │       │       │                       ├── ${entityName}__api.tsi
│   │   │   │       │       │                       ├── ${entityName}__data.tsi
│   │   │   │       │       │                       ├── ${entityName}List.vuei
│   │   │   │       │       │                       └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │       └── tab/
│   │   │   │       │           └── onetomany/
│   │   │   │       │               └── java/
│   │   │   │       │                   └── ${bussiPackage}/
│   │   │   │       │                       └── ${entityPackage}/
│   │   │   │       │                           ├── controller/
│   │   │   │       │                           │   └── ${entityName}Controller.javai
│   │   │   │       │                           ├── entity/
│   │   │   │       │                           │   ├── [1-n]Entity.javai
│   │   │   │       │                           │   └── ${entityName}.javai
│   │   │   │       │                           ├── mapper/
│   │   │   │       │                           │   ├── xml/
│   │   │   │       │                           │   │   ├── [1-n]Mapper.xml
│   │   │   │       │                           │   │   └── ${entityName}Mapper.xml
│   │   │   │       │                           │   ├── [1-n]Mapper.javai
│   │   │   │       │                           │   └── ${entityName}Mapper.javai
│   │   │   │       │                           ├── service/
│   │   │   │       │                           │   ├── impl/
│   │   │   │       │                           │   │   ├── [1-n]ServiceImpl.javai
│   │   │   │       │                           │   │   └── ${entityName}ServiceImpl.javai
│   │   │   │       │                           │   ├── [1-n]Service.javai
│   │   │   │       │                           │   └── I${entityName}Service.javai
│   │   │   │       │                           ├── vo/
│   │   │   │       │                           │   └── ${entityName}Page.javai
│   │   │   │       │                           ├── vue/
│   │   │   │       │                           │   ├── modules/
│   │   │   │       │                           │   │   ├── [1-n]Form.vuei
│   │   │   │       │                           │   │   ├── ${entityName}Form.vuei
│   │   │   │       │                           │   │   └── ${entityName}Modal.vuei
│   │   │   │       │                           │   ├── ${entityName}List.vuei
│   │   │   │       │                           │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       │                           └── vue3/
│   │   │   │       │                               ├── components/
│   │   │   │       │                               │   ├── [1-n]Form.vuei
│   │   │   │       │                               │   ├── ${entityName}Form.vuei
│   │   │   │       │                               │   └── ${entityName}Modal.vuei
│   │   │   │       │                               ├── ${entityName}__api.tsi
│   │   │   │       │                               ├── ${entityName}__data.tsi
│   │   │   │       │                               ├── ${entityName}List.vuei
│   │   │   │       │                               └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │   │       ├── static/
│   │   │   │       │   ├── generic/
│   │   │   │       │   │   ├── build/
│   │   │   │       │   │   │   ├── pdf.js
│   │   │   │       │   │   │   └── pdf.worker.js
│   │   │   │       │   │   ├── web/
│   │   │   │       │   │   │   ├── cmaps/
│   │   │   │       │   │   │   │   ├── 78-EUC-H.bcmap
│   │   │   │       │   │   │   │   ├── 78-EUC-V.bcmap
│   │   │   │       │   │   │   │   ├── 78-H.bcmap
│   │   │   │       │   │   │   │   ├── 78-RKSJ-H.bcmap
│   │   │   │       │   │   │   │   ├── 78-RKSJ-V.bcmap
│   │   │   │       │   │   │   │   ├── 78-V.bcmap
│   │   │   │       │   │   │   │   ├── 78ms-RKSJ-H.bcmap
│   │   │   │       │   │   │   │   ├── 78ms-RKSJ-V.bcmap
│   │   │   │       │   │   │   │   ├── 83pv-RKSJ-H.bcmap
│   │   │   │       │   │   │   │   ├── 90ms-RKSJ-H.bcmap
│   │   │   │       │   │   │   │   ├── 90ms-RKSJ-V.bcmap
│   │   │   │       │   │   │   │   ├── 90msp-RKSJ-H.bcmap
│   │   │   │       │   │   │   │   ├── 90msp-RKSJ-V.bcmap
│   │   │   │       │   │   │   │   ├── 90pv-RKSJ-H.bcmap
│   │   │   │       │   │   │   │   ├── 90pv-RKSJ-V.bcmap
│   │   │   │       │   │   │   │   ├── Add-H.bcmap
│   │   │   │       │   │   │   │   ├── Add-RKSJ-H.bcmap
│   │   │   │       │   │   │   │   ├── Add-RKSJ-V.bcmap
│   │   │   │       │   │   │   │   ├── Add-V.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-CNS1-0.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-CNS1-1.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-CNS1-2.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-CNS1-3.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-CNS1-4.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-CNS1-5.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-CNS1-6.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-CNS1-UCS2.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-GB1-0.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-GB1-1.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-GB1-2.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-GB1-3.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-GB1-4.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-GB1-5.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-GB1-UCS2.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-Japan1-0.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-Japan1-1.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-Japan1-2.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-Japan1-3.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-Japan1-4.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-Japan1-5.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-Japan1-6.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-Japan1-UCS2.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-Korea1-0.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-Korea1-1.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-Korea1-2.bcmap
│   │   │   │       │   │   │   │   ├── Adobe-Korea1-UCS2.bcmap
│   │   │   │       │   │   │   │   ├── B5-H.bcmap
│   │   │   │       │   │   │   │   ├── B5-V.bcmap
│   │   │   │       │   │   │   │   ├── B5pc-H.bcmap
│   │   │   │       │   │   │   │   ├── B5pc-V.bcmap
│   │   │   │       │   │   │   │   ├── CNS-EUC-H.bcmap
│   │   │   │       │   │   │   │   ├── CNS-EUC-V.bcmap
│   │   │   │       │   │   │   │   ├── CNS1-H.bcmap
│   │   │   │       │   │   │   │   ├── CNS1-V.bcmap
│   │   │   │       │   │   │   │   ├── CNS2-H.bcmap
│   │   │   │       │   │   │   │   ├── CNS2-V.bcmap
│   │   │   │       │   │   │   │   ├── ETen-B5-H.bcmap
│   │   │   │       │   │   │   │   ├── ETen-B5-V.bcmap
│   │   │   │       │   │   │   │   ├── ETenms-B5-H.bcmap
│   │   │   │       │   │   │   │   ├── ETenms-B5-V.bcmap
│   │   │   │       │   │   │   │   ├── ETHK-B5-H.bcmap
│   │   │   │       │   │   │   │   ├── ETHK-B5-V.bcmap
│   │   │   │       │   │   │   │   ├── EUC-H.bcmap
│   │   │   │       │   │   │   │   ├── EUC-V.bcmap
│   │   │   │       │   │   │   │   ├── Ext-H.bcmap
│   │   │   │       │   │   │   │   ├── Ext-RKSJ-H.bcmap
│   │   │   │       │   │   │   │   ├── Ext-RKSJ-V.bcmap
│   │   │   │       │   │   │   │   ├── Ext-V.bcmap
│   │   │   │       │   │   │   │   ├── GB-EUC-H.bcmap
│   │   │   │       │   │   │   │   ├── GB-EUC-V.bcmap
│   │   │   │       │   │   │   │   ├── GB-H.bcmap
│   │   │   │       │   │   │   │   ├── GB-V.bcmap
│   │   │   │       │   │   │   │   ├── GBK-EUC-H.bcmap
│   │   │   │       │   │   │   │   ├── GBK-EUC-V.bcmap
│   │   │   │       │   │   │   │   ├── GBK2K-H.bcmap
│   │   │   │       │   │   │   │   ├── GBK2K-V.bcmap
│   │   │   │       │   │   │   │   ├── GBKp-EUC-H.bcmap
│   │   │   │       │   │   │   │   ├── GBKp-EUC-V.bcmap
│   │   │   │       │   │   │   │   ├── GBpc-EUC-H.bcmap
│   │   │   │       │   │   │   │   ├── GBpc-EUC-V.bcmap
│   │   │   │       │   │   │   │   ├── GBT-EUC-H.bcmap
│   │   │   │       │   │   │   │   ├── GBT-EUC-V.bcmap
│   │   │   │       │   │   │   │   ├── GBT-H.bcmap
│   │   │   │       │   │   │   │   ├── GBT-V.bcmap
│   │   │   │       │   │   │   │   ├── GBTpc-EUC-H.bcmap
│   │   │   │       │   │   │   │   ├── GBTpc-EUC-V.bcmap
│   │   │   │       │   │   │   │   ├── H.bcmap
│   │   │   │       │   │   │   │   ├── Hankaku.bcmap
│   │   │   │       │   │   │   │   ├── Hiragana.bcmap
│   │   │   │       │   │   │   │   ├── HKdla-B5-H.bcmap
│   │   │   │       │   │   │   │   ├── HKdla-B5-V.bcmap
│   │   │   │       │   │   │   │   ├── HKdlb-B5-H.bcmap
│   │   │   │       │   │   │   │   ├── HKdlb-B5-V.bcmap
│   │   │   │       │   │   │   │   ├── HKgccs-B5-H.bcmap
│   │   │   │       │   │   │   │   ├── HKgccs-B5-V.bcmap
│   │   │   │       │   │   │   │   ├── HKm314-B5-H.bcmap
│   │   │   │       │   │   │   │   ├── HKm314-B5-V.bcmap
│   │   │   │       │   │   │   │   ├── HKm471-B5-H.bcmap
│   │   │   │       │   │   │   │   ├── HKm471-B5-V.bcmap
│   │   │   │       │   │   │   │   ├── HKscs-B5-H.bcmap
│   │   │   │       │   │   │   │   ├── HKscs-B5-V.bcmap
│   │   │   │       │   │   │   │   ├── Katakana.bcmap
│   │   │   │       │   │   │   │   ├── KSC-EUC-H.bcmap
│   │   │   │       │   │   │   │   ├── KSC-EUC-V.bcmap
│   │   │   │       │   │   │   │   ├── KSC-H.bcmap
│   │   │   │       │   │   │   │   ├── KSC-Johab-H.bcmap
│   │   │   │       │   │   │   │   ├── KSC-Johab-V.bcmap
│   │   │   │       │   │   │   │   ├── KSC-V.bcmap
│   │   │   │       │   │   │   │   ├── KSCms-UHC-H.bcmap
│   │   │   │       │   │   │   │   ├── KSCms-UHC-HW-H.bcmap
│   │   │   │       │   │   │   │   ├── KSCms-UHC-HW-V.bcmap
│   │   │   │       │   │   │   │   ├── KSCms-UHC-V.bcmap
│   │   │   │       │   │   │   │   ├── KSCpc-EUC-H.bcmap
│   │   │   │       │   │   │   │   ├── KSCpc-EUC-V.bcmap
│   │   │   │       │   │   │   │   ├── LICENSE
│   │   │   │       │   │   │   │   ├── NWP-H.bcmap
│   │   │   │       │   │   │   │   ├── NWP-V.bcmap
│   │   │   │       │   │   │   │   ├── RKSJ-H.bcmap
│   │   │   │       │   │   │   │   ├── RKSJ-V.bcmap
│   │   │   │       │   │   │   │   ├── Roman.bcmap
│   │   │   │       │   │   │   │   ├── UniCNS-UCS2-H.bcmap
│   │   │   │       │   │   │   │   ├── UniCNS-UCS2-V.bcmap
│   │   │   │       │   │   │   │   ├── UniCNS-UTF16-H.bcmap
│   │   │   │       │   │   │   │   ├── UniCNS-UTF16-V.bcmap
│   │   │   │       │   │   │   │   ├── UniCNS-UTF32-H.bcmap
│   │   │   │       │   │   │   │   ├── UniCNS-UTF32-V.bcmap
│   │   │   │       │   │   │   │   ├── UniCNS-UTF8-H.bcmap
│   │   │   │       │   │   │   │   ├── UniCNS-UTF8-V.bcmap
│   │   │   │       │   │   │   │   ├── UniGB-UCS2-H.bcmap
│   │   │   │       │   │   │   │   ├── UniGB-UCS2-V.bcmap
│   │   │   │       │   │   │   │   ├── UniGB-UTF16-H.bcmap
│   │   │   │       │   │   │   │   ├── UniGB-UTF16-V.bcmap
│   │   │   │       │   │   │   │   ├── UniGB-UTF32-H.bcmap
│   │   │   │       │   │   │   │   ├── UniGB-UTF32-V.bcmap
│   │   │   │       │   │   │   │   ├── UniGB-UTF8-H.bcmap
│   │   │   │       │   │   │   │   ├── UniGB-UTF8-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS-UCS2-H.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS-UCS2-HW-H.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS-UCS2-HW-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS-UCS2-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS-UTF16-H.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS-UTF16-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS-UTF32-H.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS-UTF32-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS-UTF8-H.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS-UTF8-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS2004-UTF16-H.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS2004-UTF16-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS2004-UTF32-H.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS2004-UTF32-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS2004-UTF8-H.bcmap
│   │   │   │       │   │   │   │   ├── UniJIS2004-UTF8-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJISPro-UCS2-HW-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJISPro-UCS2-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJISPro-UTF8-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJISX0213-UTF32-H.bcmap
│   │   │   │       │   │   │   │   ├── UniJISX0213-UTF32-V.bcmap
│   │   │   │       │   │   │   │   ├── UniJISX02132004-UTF32-H.bcmap
│   │   │   │       │   │   │   │   ├── UniJISX02132004-UTF32-V.bcmap
│   │   │   │       │   │   │   │   ├── UniKS-UCS2-H.bcmap
│   │   │   │       │   │   │   │   ├── UniKS-UCS2-V.bcmap
│   │   │   │       │   │   │   │   ├── UniKS-UTF16-H.bcmap
│   │   │   │       │   │   │   │   ├── UniKS-UTF16-V.bcmap
│   │   │   │       │   │   │   │   ├── UniKS-UTF32-H.bcmap
│   │   │   │       │   │   │   │   ├── UniKS-UTF32-V.bcmap
│   │   │   │       │   │   │   │   ├── UniKS-UTF8-H.bcmap
│   │   │   │       │   │   │   │   ├── UniKS-UTF8-V.bcmap
│   │   │   │       │   │   │   │   ├── V.bcmap
│   │   │   │       │   │   │   │   └── WP-Symbol.bcmap
│   │   │   │       │   │   │   ├── images/
│   │   │   │       │   │   │   │   ├── annotation-check.svg
│   │   │   │       │   │   │   │   ├── annotation-comment.svg
│   │   │   │       │   │   │   │   ├── annotation-help.svg
│   │   │   │       │   │   │   │   ├── annotation-insert.svg
│   │   │   │       │   │   │   │   ├── annotation-key.svg
│   │   │   │       │   │   │   │   ├── annotation-newparagraph.svg
│   │   │   │       │   │   │   │   ├── annotation-noicon.svg
│   │   │   │       │   │   │   │   ├── annotation-note.svg
│   │   │   │       │   │   │   │   ├── annotation-paragraph.svg
│   │   │   │       │   │   │   │   ├── findbarButton-next-rtl.png
│   │   │   │       │   │   │   │   ├── findbarButton-next-rtl@2x.png
│   │   │   │       │   │   │   │   ├── findbarButton-next.png
│   │   │   │       │   │   │   │   ├── findbarButton-next@2x.png
│   │   │   │       │   │   │   │   ├── findbarButton-previous-rtl.png
│   │   │   │       │   │   │   │   ├── findbarButton-previous-rtl@2x.png
│   │   │   │       │   │   │   │   ├── findbarButton-previous.png
│   │   │   │       │   │   │   │   ├── findbarButton-previous@2x.png
│   │   │   │       │   │   │   │   ├── grab.cur
│   │   │   │       │   │   │   │   ├── grabbing.cur
│   │   │   │       │   │   │   │   ├── loading-icon.gif
│   │   │   │       │   │   │   │   ├── loading-small.png
│   │   │   │       │   │   │   │   ├── loading-small@2x.png
│   │   │   │       │   │   │   │   ├── secondaryToolbarButton-documentProperties.png
│   │   │   │       │   │   │   │   ├── secondaryToolbarButton-documentProperties@2x.png
│   │   │   │       │   │   │   │   ├── secondaryToolbarButton-firstPage.png
│   │   │   │       │   │   │   │   ├── secondaryToolbarButton-firstPage@2x.png
│   │   │   │       │   │   │   │   ├── secondaryToolbarButton-handTool.png
│   │   │   │       │   │   │   │   ├── secondaryToolbarButton-handTool@2x.png
│   │   │   │       │   │   │   │   ├── secondaryToolbarButton-lastPage.png
│   │   │   │       │   │   │   │   ├── secondaryToolbarButton-lastPage@2x.png
│   │   │   │       │   │   │   │   ├── secondaryToolbarButton-rotateCcw.png
│   │   │   │       │   │   │   │   ├── secondaryToolbarButton-rotateCcw@2x.png
│   │   │   │       │   │   │   │   ├── secondaryToolbarButton-rotateCw.png
│   │   │   │       │   │   │   │   ├── secondaryToolbarButton-rotateCw@2x.png
│   │   │   │       │   │   │   │   ├── shadow.png
│   │   │   │       │   │   │   │   ├── texture.png
│   │   │   │       │   │   │   │   ├── toolbarButton-bookmark.png
│   │   │   │       │   │   │   │   ├── toolbarButton-bookmark@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-download.png
│   │   │   │       │   │   │   │   ├── toolbarButton-download@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-menuArrows.png
│   │   │   │       │   │   │   │   ├── toolbarButton-menuArrows@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-openFile.png
│   │   │   │       │   │   │   │   ├── toolbarButton-openFile@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-pageDown-rtl.png
│   │   │   │       │   │   │   │   ├── toolbarButton-pageDown-rtl@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-pageDown.png
│   │   │   │       │   │   │   │   ├── toolbarButton-pageDown@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-pageUp-rtl.png
│   │   │   │       │   │   │   │   ├── toolbarButton-pageUp-rtl@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-pageUp.png
│   │   │   │       │   │   │   │   ├── toolbarButton-pageUp@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-presentationMode.png
│   │   │   │       │   │   │   │   ├── toolbarButton-presentationMode@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-print.png
│   │   │   │       │   │   │   │   ├── toolbarButton-print@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-search.png
│   │   │   │       │   │   │   │   ├── toolbarButton-search@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-secondaryToolbarToggle-rtl.png
│   │   │   │       │   │   │   │   ├── toolbarButton-secondaryToolbarToggle-rtl@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-secondaryToolbarToggle.png
│   │   │   │       │   │   │   │   ├── toolbarButton-secondaryToolbarToggle@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-sidebarToggle-rtl.png
│   │   │   │       │   │   │   │   ├── toolbarButton-sidebarToggle-rtl@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-sidebarToggle.png
│   │   │   │       │   │   │   │   ├── toolbarButton-sidebarToggle@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-viewAttachments.png
│   │   │   │       │   │   │   │   ├── toolbarButton-viewAttachments@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-viewOutline-rtl.png
│   │   │   │       │   │   │   │   ├── toolbarButton-viewOutline-rtl@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-viewOutline.png
│   │   │   │       │   │   │   │   ├── toolbarButton-viewOutline@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-viewThumbnail.png
│   │   │   │       │   │   │   │   ├── toolbarButton-viewThumbnail@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-zoomIn.png
│   │   │   │       │   │   │   │   ├── toolbarButton-zoomIn@2x.png
│   │   │   │       │   │   │   │   ├── toolbarButton-zoomOut.png
│   │   │   │       │   │   │   │   └── toolbarButton-zoomOut@2x.png
│   │   │   │       │   │   │   ├── locale/
│   │   │   │       │   │   │   │   ├── zh-CN/
│   │   │   │       │   │   │   │   │   └── viewer.properties
│   │   │   │       │   │   │   │   └── locale.properties
│   │   │   │       │   │   │   ├── compatibility.js
│   │   │   │       │   │   │   ├── compressed.tracemonkey-pldi-09.pdf
│   │   │   │       │   │   │   ├── debugger.js
│   │   │   │       │   │   │   ├── l10n.js
│   │   │   │       │   │   │   ├── viewer.css
│   │   │   │       │   │   │   ├── viewer.html
│   │   │   │       │   │   │   └── viewer.js
│   │   │   │       │   │   └── LICENSE
│   │   │   │       │   ├── view/
│   │   │   │       │   │   └── userlist.html
│   │   │   │       │   └── demo1.html
│   │   │   │       └── templates/
│   │   │   │           ├── announcement/
│   │   │   │           │   └── showContent.ftl
│   │   │   │           ├── demo3.ftl
│   │   │   │           ├── pdfPreviewIframe.ftl
│   │   │   │           └── thirdLogin.ftl
│   │   │   └── test/
│   │   │       └── java/
│   │   │           └── org/
│   │   │               └── jeecg/
│   │   │                   └── modules/
│   │   │                       └── system/
│   │   │                           └── controller/
│   │   │                               └── SysUserControllerRegisterTest.java
│   │   ├── .gitattributes
│   │   └── pom.xml
│   └── pom.xml
├── cm-server-cloud/
│   ├── cm-cloud-b2b/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/
│   │   │   │   │   └── org/
│   │   │   │   │       └── jeecg/
│   │   │   │   │           ├── b2b/
│   │   │   │   │           │   ├── catalog/
│   │   │   │   │           │   │   ├── controller/
│   │   │   │   │           │   │   │   └── CmB2bPlatformCatalogController.java
│   │   │   │   │           │   │   ├── entity/
│   │   │   │   │           │   │   │   ├── CmB2bPlatformCatalog.java
│   │   │   │   │           │   │   │   └── CmB2bPlatformCatalogTier.java
│   │   │   │   │           │   │   ├── mapper/
│   │   │   │   │           │   │   │   ├── CmB2bPlatformCatalogMapper.java
│   │   │   │   │           │   │   │   └── CmB2bPlatformCatalogTierMapper.java
│   │   │   │   │           │   │   ├── service/
│   │   │   │   │           │   │   │   ├── impl/
│   │   │   │   │           │   │   │   │   └── CmB2bPlatformCatalogServiceImpl.java
│   │   │   │   │           │   │   │   └── ICmB2bPlatformCatalogService.java
│   │   │   │   │           │   │   └── vo/
│   │   │   │   │           │   │       ├── CatalogAddVO.java
│   │   │   │   │           │   │       ├── CatalogAdminVO.java
│   │   │   │   │           │   │       └── CatalogStoreVO.java
│   │   │   │   │           │   ├── collective/
│   │   │   │   │           │   │   ├── controller/
│   │   │   │   │           │   │   │   ├── CmB2bCollectiveOrderController.java
│   │   │   │   │           │   │   │   └── CmB2bDeliveryController.java
│   │   │   │   │           │   │   ├── entity/
│   │   │   │   │           │   │   │   ├── CmB2bCollectiveOrder.java
│   │   │   │   │           │   │   │   ├── CmB2bCollectiveOrderItem.java
│   │   │   │   │           │   │   │   ├── CmB2bCollectiveTriggerConfig.java
│   │   │   │   │           │   │   │   └── CmB2bDelivery.java
│   │   │   │   │           │   │   ├── job/
│   │   │   │   │           │   │   │   └── CollectiveTriggerJob.java
│   │   │   │   │           │   │   ├── mapper/
│   │   │   │   │           │   │   │   ├── CmB2bCollectiveOrderItemMapper.java
│   │   │   │   │           │   │   │   ├── CmB2bCollectiveOrderMapper.java
│   │   │   │   │           │   │   │   ├── CmB2bCollectiveTriggerConfigMapper.java
│   │   │   │   │           │   │   │   └── CmB2bDeliveryMapper.java
│   │   │   │   │           │   │   ├── service/
│   │   │   │   │           │   │   │   ├── impl/
│   │   │   │   │           │   │   │   │   ├── CmB2bCollectiveOrderServiceImpl.java
│   │   │   │   │           │   │   │   │   └── CmB2bDeliveryServiceImpl.java
│   │   │   │   │           │   │   │   ├── ICmB2bCollectiveOrderService.java
│   │   │   │   │           │   │   │   └── ICmB2bDeliveryService.java
│   │   │   │   │           │   │   └── vo/
│   │   │   │   │           │   │       ├── CollectiveDetailVO.java
│   │   │   │   │           │   │       ├── PendingOrderGroupVO.java
│   │   │   │   │           │   │       ├── ShipVO.java
│   │   │   │   │           │   │       ├── SupplierConfirmVO.java
│   │   │   │   │           │   │       └── TriggerVO.java
│   │   │   │   │           │   ├── common/
│   │   │   │   │           │   │   ├── constant/
│   │   │   │   │           │   │   │   └── B2bConstants.java
│   │   │   │   │           │   │   ├── enums/
│   │   │   │   │           │   │   │   ├── CollectiveOrderStatusEnum.java
│   │   │   │   │           │   │   │   ├── DeliveryStatusEnum.java
│   │   │   │   │           │   │   │   ├── OrderStatusEnum.java
│   │   │   │   │           │   │   │   └── PaymentStatusEnum.java
│   │   │   │   │           │   │   ├── service/
│   │   │   │   │           │   │   │   ├── B2bDisplayNameService.java
│   │   │   │   │           │   │   │   └── B2bMerchantAccessService.java
│   │   │   │   │           │   │   └── util/
│   │   │   │   │           │   │       ├── OrderNoGenerator.java
│   │   │   │   │           │   │       └── PriceTierCalculator.java
│   │   │   │   │           │   ├── config/
│   │   │   │   │           │   │   ├── B2bBaseCommonService.java
│   │   │   │   │           │   │   └── LettuceConnectionConfig.java
│   │   │   │   │           │   ├── merchant/
│   │   │   │   │           │   │   ├── controller/
│   │   │   │   │           │   │   │   └── CmB2bMerchantUserController.java
│   │   │   │   │           │   │   ├── entity/
│   │   │   │   │           │   │   │   └── CmB2bMerchantUser.java
│   │   │   │   │           │   │   ├── mapper/
│   │   │   │   │           │   │   │   └── CmB2bMerchantUserMapper.java
│   │   │   │   │           │   │   └── service/
│   │   │   │   │           │   │       ├── impl/
│   │   │   │   │           │   │       │   └── CmB2bMerchantUserServiceImpl.java
│   │   │   │   │           │   │       └── ICmB2bMerchantUserService.java
│   │   │   │   │           │   ├── onboarding/
│   │   │   │   │           │   │   ├── controller/
│   │   │   │   │           │   │   │   └── CmB2bPublicOnboardingController.java
│   │   │   │   │           │   │   ├── service/
│   │   │   │   │           │   │   │   ├── impl/
│   │   │   │   │           │   │   │   │   └── CmB2bPublicOnboardingServiceImpl.java
│   │   │   │   │           │   │   │   └── ICmB2bPublicOnboardingService.java
│   │   │   │   │           │   │   └── vo/
│   │   │   │   │           │   │       ├── PublicClaimVO.java
│   │   │   │   │           │   │       └── PublicOnboardingApplyVO.java
│   │   │   │   │           │   ├── payment/
│   │   │   │   │           │   │   ├── controller/
│   │   │   │   │           │   │   │   └── CmB2bPaymentController.java
│   │   │   │   │           │   │   ├── entity/
│   │   │   │   │           │   │   │   └── CmB2bPayment.java
│   │   │   │   │           │   │   ├── mapper/
│   │   │   │   │           │   │   │   └── CmB2bPaymentMapper.java
│   │   │   │   │           │   │   ├── service/
│   │   │   │   │           │   │   │   ├── impl/
│   │   │   │   │           │   │   │   │   ├── AlipayB2bPaymentServiceImpl.java
│   │   │   │   │           │   │   │   │   ├── ManualB2bPaymentServiceImpl.java
│   │   │   │   │           │   │   │   │   ├── TongLianB2bPaymentServiceImpl.java
│   │   │   │   │           │   │   │   │   └── WechatB2bPaymentServiceImpl.java
│   │   │   │   │           │   │   │   └── ICmB2bPaymentService.java
│   │   │   │   │           │   │   └── vo/
│   │   │   │   │           │   │       ├── ManualConfirmVO.java
│   │   │   │   │           │   │       ├── PaymentCreateVO.java
│   │   │   │   │           │   │       ├── PaymentPendingVO.java
│   │   │   │   │           │   │       └── PaymentQueryVO.java
│   │   │   │   │           │   ├── settlement/
│   │   │   │   │           │   │   ├── controller/
│   │   │   │   │           │   │   │   └── CmB2bSettlementController.java
│   │   │   │   │           │   │   ├── entity/
│   │   │   │   │           │   │   │   ├── CmB2bProfitRecord.java
│   │   │   │   │           │   │   │   ├── CmB2bStoreSettlement.java
│   │   │   │   │           │   │   │   └── CmB2bSupplierSettlement.java
│   │   │   │   │           │   │   ├── mapper/
│   │   │   │   │           │   │   │   ├── CmB2bProfitRecordMapper.java
│   │   │   │   │           │   │   │   ├── CmB2bStoreSettlementMapper.java
│   │   │   │   │           │   │   │   └── CmB2bSupplierSettlementMapper.java
│   │   │   │   │           │   │   ├── service/
│   │   │   │   │           │   │   │   ├── impl/
│   │   │   │   │           │   │   │   │   └── CmB2bSettlementServiceImpl.java
│   │   │   │   │           │   │   │   └── ICmB2bSettlementService.java
│   │   │   │   │           │   │   └── vo/
│   │   │   │   │           │   │       ├── ProfitSummaryVO.java
│   │   │   │   │           │   │       └── ProfitTrendVO.java
│   │   │   │   │           │   ├── stock/
│   │   │   │   │           │   │   ├── controller/
│   │   │   │   │           │   │   │   └── CmB2bStockController.java
│   │   │   │   │           │   │   ├── entity/
│   │   │   │   │           │   │   │   ├── CmB2bStockLog.java
│   │   │   │   │           │   │   │   └── CmB2bSupplierStock.java
│   │   │   │   │           │   │   ├── mapper/
│   │   │   │   │           │   │   │   ├── CmB2bStockLogMapper.java
│   │   │   │   │           │   │   │   └── CmB2bSupplierStockMapper.java
│   │   │   │   │           │   │   └── service/
│   │   │   │   │           │   │       ├── impl/
│   │   │   │   │           │   │       │   └── CmB2bStockServiceImpl.java
│   │   │   │   │           │   │       └── ICmB2bStockService.java
│   │   │   │   │           │   ├── store/
│   │   │   │   │           │   │   ├── controller/
│   │   │   │   │           │   │   │   ├── CmB2bStoreController.java
│   │   │   │   │           │   │   │   └── CmB2bStoreOrderController.java
│   │   │   │   │           │   │   ├── entity/
│   │   │   │   │           │   │   │   ├── CmB2bStore.java
│   │   │   │   │           │   │   │   ├── CmB2bStoreOrder.java
│   │   │   │   │           │   │   │   ├── CmB2bStoreOrderItem.java
│   │   │   │   │           │   │   │   ├── CmB2bStoreProduct.java
│   │   │   │   │           │   │   │   └── CmB2bStoreStock.java
│   │   │   │   │           │   │   ├── mapper/
│   │   │   │   │           │   │   │   ├── CmB2bStoreMapper.java
│   │   │   │   │           │   │   │   ├── CmB2bStoreOrderItemMapper.java
│   │   │   │   │           │   │   │   ├── CmB2bStoreOrderMapper.java
│   │   │   │   │           │   │   │   ├── CmB2bStoreProductMapper.java
│   │   │   │   │           │   │   │   └── CmB2bStoreStockMapper.java
│   │   │   │   │           │   │   ├── service/
│   │   │   │   │           │   │   │   ├── impl/
│   │   │   │   │           │   │   │   │   ├── CmB2bStoreOrderServiceImpl.java
│   │   │   │   │           │   │   │   │   ├── CmB2bStoreProductServiceImpl.java
│   │   │   │   │           │   │   │   │   ├── CmB2bStoreServiceImpl.java
│   │   │   │   │           │   │   │   │   └── CmB2bStoreStockServiceImpl.java
│   │   │   │   │           │   │   │   ├── ICmB2bStoreOrderService.java
│   │   │   │   │           │   │   │   ├── ICmB2bStoreProductService.java
│   │   │   │   │           │   │   │   ├── ICmB2bStoreService.java
│   │   │   │   │           │   │   │   └── ICmB2bStoreStockService.java
│   │   │   │   │           │   │   └── vo/
│   │   │   │   │           │   │       ├── ConfirmReceiveVO.java
│   │   │   │   │           │   │       ├── StoreApplyVO.java
│   │   │   │   │           │   │       ├── StoreOrderCreateVO.java
│   │   │   │   │           │   │       ├── StoreOrderDetailVO.java
│   │   │   │   │           │   │       └── StoreReviewVO.java
│   │   │   │   │           │   └── supplier/
│   │   │   │   │           │       ├── controller/
│   │   │   │   │           │       │   ├── CmB2bSupplierController.java
│   │   │   │   │           │       │   ├── CmB2bSupplierProductController.java
│   │   │   │   │           │       │   ├── CmB2bSupplierQuoteController.java
│   │   │   │   │           │       │   └── CmB2bSupplierWarehouseController.java
│   │   │   │   │           │       ├── entity/
│   │   │   │   │           │       │   ├── CmB2bSupplier.java
│   │   │   │   │           │       │   ├── CmB2bSupplierProduct.java
│   │   │   │   │           │       │   ├── CmB2bSupplierQuote.java
│   │   │   │   │           │       │   ├── CmB2bSupplierQuoteTier.java
│   │   │   │   │           │       │   └── CmB2bSupplierWarehouse.java
│   │   │   │   │           │       ├── mapper/
│   │   │   │   │           │       │   ├── CmB2bSupplierMapper.java
│   │   │   │   │           │       │   ├── CmB2bSupplierProductMapper.java
│   │   │   │   │           │       │   ├── CmB2bSupplierQuoteMapper.java
│   │   │   │   │           │       │   ├── CmB2bSupplierQuoteTierMapper.java
│   │   │   │   │           │       │   └── CmB2bSupplierWarehouseMapper.java
│   │   │   │   │           │       ├── service/
│   │   │   │   │           │       │   ├── impl/
│   │   │   │   │           │       │   │   ├── CmB2bSupplierProductServiceImpl.java
│   │   │   │   │           │       │   │   ├── CmB2bSupplierQuoteServiceImpl.java
│   │   │   │   │           │       │   │   ├── CmB2bSupplierServiceImpl.java
│   │   │   │   │           │       │   │   └── CmB2bSupplierWarehouseServiceImpl.java
│   │   │   │   │           │       │   ├── ICmB2bSupplierProductService.java
│   │   │   │   │           │       │   ├── ICmB2bSupplierQuoteService.java
│   │   │   │   │           │       │   ├── ICmB2bSupplierService.java
│   │   │   │   │           │       │   └── ICmB2bSupplierWarehouseService.java
│   │   │   │   │           │       └── vo/
│   │   │   │   │           │           ├── QuoteSubmitVO.java
│   │   │   │   │           │           ├── SupplierApplyVO.java
│   │   │   │   │           │           └── SupplierReviewVO.java
│   │   │   │   │           └── B2bCloudApplication.java
│   │   │   │   └── resources/
│   │   │   │       ├── db/
│   │   │   │       │   └── b2b_init.sql
│   │   │   │       ├── org/
│   │   │   │       │   └── jeecg/
│   │   │   │       │       └── modules/
│   │   │   │       │           └── b2b/
│   │   │   │       │               └── xml/
│   │   │   │       │                   ├── CmB2bCollectiveOrderItemMapper.xml
│   │   │   │       │                   ├── CmB2bCollectiveOrderMapper.xml
│   │   │   │       │                   ├── CmB2bCollectiveTriggerConfigMapper.xml
│   │   │   │       │                   ├── CmB2bDeliveryMapper.xml
│   │   │   │       │                   ├── CmB2bMerchantUserMapper.xml
│   │   │   │       │                   ├── CmB2bPaymentMapper.xml
│   │   │   │       │                   ├── CmB2bPlatformCatalogMapper.xml
│   │   │   │       │                   ├── CmB2bPlatformCatalogTierMapper.xml
│   │   │   │       │                   ├── CmB2bProfitRecordMapper.xml
│   │   │   │       │                   ├── CmB2bStoreMapper.xml
│   │   │   │       │                   ├── CmB2bStoreOrderItemMapper.xml
│   │   │   │       │                   ├── CmB2bStoreOrderMapper.xml
│   │   │   │       │                   ├── CmB2bStoreProductMapper.xml
│   │   │   │       │                   ├── CmB2bStoreSettlementMapper.xml
│   │   │   │       │                   ├── CmB2bStoreStockMapper.xml
│   │   │   │       │                   ├── CmB2bSupplierMapper.xml
│   │   │   │       │                   ├── CmB2bSupplierProductMapper.xml
│   │   │   │       │                   ├── CmB2bSupplierQuoteMapper.xml
│   │   │   │       │                   ├── CmB2bSupplierQuoteTierMapper.xml
│   │   │   │       │                   ├── CmB2bSupplierSettlementMapper.xml
│   │   │   │       │                   ├── CmB2bSupplierStockMapper.xml
│   │   │   │       │                   └── CmB2bSupplierWarehouseMapper.xml
│   │   │   │       ├── application.yml
│   │   │   │       └── logback-spring.xml
│   │   │   └── test/
│   │   │       └── java/
│   │   │           └── org/
│   │   │               └── jeecg/
│   │   │                   ├── b2b/
│   │   │                   │   ├── common/
│   │   │                   │   │   └── B2bDisplayNameContractTest.java
│   │   │                   │   ├── onboarding/
│   │   │                   │   │   └── CmB2bPublicOnboardingServiceTest.java
│   │   │                   │   ├── store/
│   │   │                   │   │   └── CmB2bStoreOnboardingTest.java
│   │   │                   │   └── supplier/
│   │   │                   │       ├── CmB2bSupplierOnboardingTest.java
│   │   │                   │       └── CmB2bSupplierQuoteListContractTest.java
│   │   │                   └── B2bApplicationTests.java
│   │   └── pom.xml
│   ├── cm-cloud-demand/
│   │   ├── src/
│   │   │   └── main/
│   │   │       ├── java/
│   │   │       │   └── org/
│   │   │       │       └── jeecg/
│   │   │       │           ├── demand/
│   │   │       │           │   ├── api/
│   │   │       │           │   │   ├── DemandApi.java
│   │   │       │           │   │   └── SupplyMarketApi.java
│   │   │       │           │   ├── controller/
│   │   │       │           │   │   ├── CmDemandActivityController.java
│   │   │       │           │   │   ├── CmDemandContractController.java
│   │   │       │           │   │   ├── CmDemandDemandController.java
│   │   │       │           │   │   ├── CmDemandDemandMarketController.java
│   │   │       │           │   │   ├── CmDemandSupplierController.java
│   │   │       │           │   │   └── CmDemandSupplyMarketController.java
│   │   │       │           │   ├── entity/
│   │   │       │           │   │   ├── CmDemandActivity.java
│   │   │       │           │   │   ├── CmDemandContract.java
│   │   │       │           │   │   ├── CmDemandDemand.java
│   │   │       │           │   │   ├── CmDemandDemandMarket.java
│   │   │       │           │   │   ├── CmDemandSupplier.java
│   │   │       │           │   │   └── CmDemandSupplyMarket.java
│   │   │       │           │   ├── mapper/
│   │   │       │           │   │   ├── xml/
│   │   │       │           │   │   │   ├── CmDemandActivityMapper.xml
│   │   │       │           │   │   │   ├── CmDemandContractMapper.xml
│   │   │       │           │   │   │   ├── CmDemandDemandMapper.xml
│   │   │       │           │   │   │   ├── CmDemandDemandMarketMapper.xml
│   │   │       │           │   │   │   ├── CmDemandSupplierMapper.xml
│   │   │       │           │   │   │   └── CmDemandSupplyMarketMapper.xml
│   │   │       │           │   │   ├── CmDemandActivityMapper.java
│   │   │       │           │   │   ├── CmDemandContractMapper.java
│   │   │       │           │   │   ├── CmDemandDemandMapper.java
│   │   │       │           │   │   ├── CmDemandDemandMarketMapper.java
│   │   │       │           │   │   ├── CmDemandSupplierMapper.java
│   │   │       │           │   │   └── CmDemandSupplyMarketMapper.java
│   │   │       │           │   ├── params/
│   │   │       │           │   │   ├── candidateParam.java
│   │   │       │           │   │   ├── CandidatesSubmitParams.java
│   │   │       │           │   │   ├── CmDemandDemandParam.java
│   │   │       │           │   │   └── CmDemandSupplyMaketParam.java
│   │   │       │           │   └── service/
│   │   │       │           │       ├── impl/
│   │   │       │           │       │   ├── CmDemandActivityServiceImpl.java
│   │   │       │           │       │   ├── CmDemandContractServiceImpl.java
│   │   │       │           │       │   ├── CmDemandDemandMarketServiceImpl.java
│   │   │       │           │       │   ├── CmDemandDemandServiceImpl.java
│   │   │       │           │       │   ├── CmDemandSupplierServiceImpl.java
│   │   │       │           │       │   └── CmDemandSupplyMarketServiceImpl.java
│   │   │       │           │       ├── ICmDemandActivityService.java
│   │   │       │           │       ├── ICmDemandContractService.java
│   │   │       │           │       ├── ICmDemandDemandMarketService.java
│   │   │       │           │       ├── ICmDemandDemandService.java
│   │   │       │           │       ├── ICmDemandSupplierService.java
│   │   │       │           │       └── ICmDemandSupplyMarketService.java
│   │   │       │           ├── interceptor/
│   │   │       │           │   └── FeignInterceptor.java
│   │   │       │           └── DemandCloudApplication.java
│   │   │       └── resources/
│   │   │           ├── application.yml
│   │   │           └── logback-spring.xml
│   │   ├── pom.xml
│   │   └── README.md
│   ├── cm-cloud-gateway/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/
│   │   │   │   │   └── org/
│   │   │   │   │       └── jeecg/
│   │   │   │   │           ├── config/
│   │   │   │   │           │   ├── GatewayRoutersConfig.java
│   │   │   │   │           │   ├── RateLimiterConfiguration.java
│   │   │   │   │           │   └── RouterDataType.java
│   │   │   │   │           ├── fallback/
│   │   │   │   │           │   ├── sentinel/
│   │   │   │   │           │   │   ├── GatewaySentinelExceptionConfig.java
│   │   │   │   │           │   │   └── SentinelBlockRequestHandler.java
│   │   │   │   │           │   ├── FallbackController.java
│   │   │   │   │           │   └── HystrixFallbackHandler.java
│   │   │   │   │           ├── filter/
│   │   │   │   │           │   ├── GlobalAccessTokenFilter.java
│   │   │   │   │           │   └── SentinelFilterContextConfig.java
│   │   │   │   │           ├── handler/
│   │   │   │   │           │   ├── swagger/
│   │   │   │   │           │   │   ├── MySwaggerResourceProvider.java
│   │   │   │   │           │   │   └── SwaggerResourceController.java
│   │   │   │   │           │   └── LoderRouderHandler.java
│   │   │   │   │           ├── loader/
│   │   │   │   │           │   ├── repository/
│   │   │   │   │           │   │   ├── DynamicRouteService.java
│   │   │   │   │           │   │   └── MyInMemoryRouteDefinitionRepository.java
│   │   │   │   │           │   ├── vo/
│   │   │   │   │           │   │   ├── GatewayRouteVo.java
│   │   │   │   │           │   │   ├── MyRouteDefinition.java
│   │   │   │   │           │   │   └── PredicatesVo.java
│   │   │   │   │           │   └── DynamicRouteLoader.java
│   │   │   │   │           └── GatewayApplication.java
│   │   │   │   └── resources/
│   │   │   │       ├── application.yml
│   │   │   │       └── logback-spring.xml
│   │   │   └── test/
│   │   │       └── java/
│   │   │           └── org/
│   │   │               └── jeecg/
│   │   │                   └── filter/
│   │   │                       └── GlobalAccessTokenFilterTest.java
│   │   ├── Dockerfile
│   │   ├── pom.xml
│   │   └── README.md
│   ├── cm-cloud-inventory/
│   │   ├── src/
│   │   │   └── main/
│   │   │       ├── java/
│   │   │       │   └── org/
│   │   │       │       └── jeecg/
│   │   │       │           ├── interceptor/
│   │   │       │           │   └── FeignInterceptor.java
│   │   │       │           ├── inventory/
│   │   │       │           │   ├── annotation/
│   │   │       │           │   │   └── DataIsolation.java
│   │   │       │           │   ├── aspect/
│   │   │       │           │   │   └── CompanyFilterAspect.java
│   │   │       │           │   ├── controller/
│   │   │       │           │   │   ├── CmInventoryAgreementController.java
│   │   │       │           │   │   ├── CmInventoryAlertController.java
│   │   │       │           │   │   ├── CmInventoryCustomerArchiveController.java
│   │   │       │           │   │   ├── CmInventoryDeviceController.java
│   │   │       │           │   │   ├── CmInventoryDeviceTypeController.java
│   │   │       │           │   │   ├── CmInventoryInventoryController.java
│   │   │       │           │   │   ├── CmInventoryOrderController.java
│   │   │       │           │   │   ├── CmInventoryOrderItemController.java
│   │   │       │           │   │   ├── CmInventoryProcurementPlanController.java
│   │   │       │           │   │   ├── CmInventoryProcurementPlanItemController.java
│   │   │       │           │   │   ├── CmInventoryProductArchiveController.java
│   │   │       │           │   │   ├── CmInventoryProductCategoryController.java
│   │   │       │           │   │   ├── CmInventoryReceiptController.java
│   │   │       │           │   │   ├── CmInventoryReceiptItemController.java
│   │   │       │           │   │   ├── CmInventoryReturnController.java
│   │   │       │           │   │   ├── CmInventoryReturnItemController.java
│   │   │       │           │   │   ├── CmInventorySalesOrderController.java
│   │   │       │           │   │   ├── CmInventorySalesOrderItemController.java
│   │   │       │           │   │   ├── CmInventorySalesReturnOrderController.java
│   │   │       │           │   │   ├── CmInventorySalesReturnOrderItemController.java
│   │   │       │           │   │   ├── CmInventorySupplierController.java
│   │   │       │           │   │   └── CmInventoryWarehouseController.java
│   │   │       │           │   ├── entity/
│   │   │       │           │   │   ├── CategoryTree.java
│   │   │       │           │   │   ├── CmInventoryAgreement.java
│   │   │       │           │   │   ├── CmInventoryAlert.java
│   │   │       │           │   │   ├── CmInventoryCustomerArchive.java
│   │   │       │           │   │   ├── CmInventoryDevice.java
│   │   │       │           │   │   ├── CmInventoryDeviceType.java
│   │   │       │           │   │   ├── CmInventoryInventory.java
│   │   │       │           │   │   ├── CmInventoryOrder.java
│   │   │       │           │   │   ├── CmInventoryOrderItem.java
│   │   │       │           │   │   ├── CmInventoryProcurementPlan.java
│   │   │       │           │   │   ├── CmInventoryProcurementPlanItem.java
│   │   │       │           │   │   ├── CmInventoryProductArchive.java
│   │   │       │           │   │   ├── CmInventoryProductCategory.java
│   │   │       │           │   │   ├── CmInventoryReceipt.java
│   │   │       │           │   │   ├── CmInventoryReceiptItem.java
│   │   │       │           │   │   ├── CmInventoryReturn.java
│   │   │       │           │   │   ├── CmInventoryReturnItem.java
│   │   │       │           │   │   ├── CmInventorySalesOrder.java
│   │   │       │           │   │   ├── CmInventorySalesOrderItem.java
│   │   │       │           │   │   ├── CmInventorySalesReturnOrder.java
│   │   │       │           │   │   ├── CmInventorySalesReturnOrderItem.java
│   │   │       │           │   │   ├── CmInventorySupplier.java
│   │   │       │           │   │   └── CmInventoryWarehouse.java
│   │   │       │           │   ├── mapper/
│   │   │       │           │   │   ├── xml/
│   │   │       │           │   │   │   ├── CmInventoryAgreementMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryAlertMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryCustomerArchiveMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryDeviceMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryDeviceTypeMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryInventoryMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryOrderItemMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryOrderMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryProcurementPlanItemMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryProcurementPlanMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryProductArchiveMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryProductCategoryMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryReceiptItemMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryReceiptMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryReturnItemMapper.xml
│   │   │       │           │   │   │   ├── CmInventoryReturnMapper.xml
│   │   │       │           │   │   │   ├── CmInventorySalesOrderItemMapper.xml
│   │   │       │           │   │   │   ├── CmInventorySalesOrderMapper.xml
│   │   │       │           │   │   │   ├── CmInventorySalesReturnOrderItemMapper.xml
│   │   │       │           │   │   │   ├── CmInventorySalesReturnOrderMapper.xml
│   │   │       │           │   │   │   ├── CmInventorySupplierMapper.xml
│   │   │       │           │   │   │   └── CmInventoryWarehouseMapper.xml
│   │   │       │           │   │   ├── CmInventoryAgreementMapper.java
│   │   │       │           │   │   ├── CmInventoryAlertMapper.java
│   │   │       │           │   │   ├── CmInventoryCustomerArchiveMapper.java
│   │   │       │           │   │   ├── CmInventoryDeviceMapper.java
│   │   │       │           │   │   ├── CmInventoryDeviceTypeMapper.java
│   │   │       │           │   │   ├── CmInventoryInventoryMapper.java
│   │   │       │           │   │   ├── CmInventoryOrderItemMapper.java
│   │   │       │           │   │   ├── CmInventoryOrderMapper.java
│   │   │       │           │   │   ├── CmInventoryProcurementPlanItemMapper.java
│   │   │       │           │   │   ├── CmInventoryProcurementPlanMapper.java
│   │   │       │           │   │   ├── CmInventoryProductArchiveMapper.java
│   │   │       │           │   │   ├── CmInventoryProductCategoryMapper.java
│   │   │       │           │   │   ├── CmInventoryReceiptItemMapper.java
│   │   │       │           │   │   ├── CmInventoryReceiptMapper.java
│   │   │       │           │   │   ├── CmInventoryReturnItemMapper.java
│   │   │       │           │   │   ├── CmInventoryReturnMapper.java
│   │   │       │           │   │   ├── CmInventorySalesOrderItemMapper.java
│   │   │       │           │   │   ├── CmInventorySalesOrderMapper.java
│   │   │       │           │   │   ├── CmInventorySalesReturnOrderItemMapper.java
│   │   │       │           │   │   ├── CmInventorySalesReturnOrderMapper.java
│   │   │       │           │   │   ├── CmInventorySupplierMapper.java
│   │   │       │           │   │   └── CmInventoryWarehouseMapper.java
│   │   │       │           │   ├── params/
│   │   │       │           │   │   ├── CategoryTreeModel.java
│   │   │       │           │   │   ├── CmInventoryAgreementParam.java
│   │   │       │           │   │   ├── CmInventoryInventoryParam.java
│   │   │       │           │   │   └── CmInventoryProductArchiveParam.java
│   │   │       │           │   ├── service/
│   │   │       │           │   │   ├── impl/
│   │   │       │           │   │   │   ├── CmInventoryAgreementServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryAlertServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryCustomerArchiveServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryDeviceServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryDeviceTypeServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryInventoryServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryOrderItemServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryOrderServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryProcurementPlanItemServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryProcurementPlanServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryProductArchiveServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryProductCategoryServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryReceiptItemServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryReceiptServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryReturnItemServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventoryReturnServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventorySalesOrderItemServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventorySalesOrderServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventorySalesReturnOrderItemServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventorySalesReturnOrderServiceImpl.java
│   │   │       │           │   │   │   ├── CmInventorySupplierServiceImpl.java
│   │   │       │           │   │   │   └── CmInventoryWarehouseServiceImpl.java
│   │   │       │           │   │   ├── ICmInventoryAgreementService.java
│   │   │       │           │   │   ├── ICmInventoryAlertService.java
│   │   │       │           │   │   ├── ICmInventoryCustomerArchiveService.java
│   │   │       │           │   │   ├── ICmInventoryDeviceService.java
│   │   │       │           │   │   ├── ICmInventoryDeviceTypeService.java
│   │   │       │           │   │   ├── ICmInventoryInventoryService.java
│   │   │       │           │   │   ├── ICmInventoryOrderItemService.java
│   │   │       │           │   │   ├── ICmInventoryOrderService.java
│   │   │       │           │   │   ├── ICmInventoryProcurementPlanItemService.java
│   │   │       │           │   │   ├── ICmInventoryProcurementPlanService.java
│   │   │       │           │   │   ├── ICmInventoryProductArchiveService.java
│   │   │       │           │   │   ├── ICmInventoryProductCategoryService.java
│   │   │       │           │   │   ├── ICmInventoryReceiptItemService.java
│   │   │       │           │   │   ├── ICmInventoryReceiptService.java
│   │   │       │           │   │   ├── ICmInventoryReturnItemService.java
│   │   │       │           │   │   ├── ICmInventoryReturnService.java
│   │   │       │           │   │   ├── ICmInventorySalesOrderItemService.java
│   │   │       │           │   │   ├── ICmInventorySalesOrderService.java
│   │   │       │           │   │   ├── ICmInventorySalesReturnOrderItemService.java
│   │   │       │           │   │   ├── ICmInventorySalesReturnOrderService.java
│   │   │       │           │   │   ├── ICmInventorySupplierService.java
│   │   │       │           │   │   └── ICmInventoryWarehouseService.java
│   │   │       │           │   └── util/
│   │   │       │           │       └── ListUtil.java
│   │   │       │           └── InventoryCloudApplication.java
│   │   │       └── resources/
│   │   │           ├── application.yml
│   │   │           └── logback-spring.xml
│   │   ├── pom.xml
│   │   └── README.md
│   ├── cm-cloud-nacos/
│   │   ├── docs/
│   │   │   ├── config/
│   │   │   │   ├── 分库分表/
│   │   │   │   │   ├── jeecg-sharding-multi.yaml
│   │   │   │   │   └── jeecg-sharding.yaml
│   │   │   │   ├── jeecg-dev.yaml
│   │   │   │   ├── jeecg-gateway-dev.yaml
│   │   │   │   ├── jeecg-gateway-router.json
│   │   │   │   └── jeecg.yaml
│   │   │   └── db/
│   │   │       └── nacos_dm.sql
│   │   ├── src/
│   │   │   └── main/
│   │   │       ├── java/
│   │   │       │   └── org/
│   │   │       │       └── alibaba/
│   │   │       │           └── nacos/
│   │   │       │               └── NacosApplication.java
│   │   │       └── resources/
│   │   │           ├── application-dm.yml
│   │   │           ├── application-mysql.yml
│   │   │           └── application.yml
│   │   ├── Dockerfile
│   │   ├── pom.xml
│   │   └── README.md
│   ├── cm-cloud-shop/
│   │   ├── src/
│   │   │   └── main/
│   │   │       ├── java/
│   │   │       │   └── org/
│   │   │       │       └── jeecg/
│   │   │       │           ├── shop/
│   │   │       │           │   ├── api/
│   │   │       │           │   │   ├── PortalApi.java
│   │   │       │           │   │   ├── RestaurantApi.java
│   │   │       │           │   │   ├── ShopApi.java
│   │   │       │           │   │   ├── ShopSupplierApi.java
│   │   │       │           │   │   └── TourismApi.java
│   │   │       │           │   ├── config/
│   │   │       │           │   │   ├── WxPayConfiguration.java
│   │   │       │           │   │   └── WxPayProperties.java
│   │   │       │           │   ├── constant/
│   │   │       │           │   │   ├── CommonRedisKey.java
│   │   │       │           │   │   └── ShopConstant.java
│   │   │       │           │   ├── controller/
│   │   │       │           │   │   ├── CmEnterpriseController.java
│   │   │       │           │   │   ├── CmMainCategoryController.java
│   │   │       │           │   │   ├── CmMemberRechargeRecordController.java
│   │   │       │           │   │   ├── CmShopAppController.java
│   │   │       │           │   │   ├── CmShopAppWxController.java
│   │   │       │           │   │   ├── CmShopCouponController.java
│   │   │       │           │   │   ├── CmShopGroupBuyingProductController.java
│   │   │       │           │   │   ├── CmShopGroupMemberController.java
│   │   │       │           │   │   ├── CmShopGroupOrderController.java
│   │   │       │           │   │   ├── CmShopOrderAddressController.java
│   │   │       │           │   │   ├── CmShopOrderController.java
│   │   │       │           │   │   ├── CmShopOrderProductController.java
│   │   │       │           │   │   ├── CmShopOrderRefundController.java
│   │   │       │           │   │   ├── CmShopOrderSettledController.java
│   │   │       │           │   │   ├── CmShopOrderTourismProductController.java
│   │   │       │           │   │   ├── CmShopProductCategoryController.java
│   │   │       │           │   │   ├── CmShopProductCommentController.java
│   │   │       │           │   │   ├── CmShopProductController.java
│   │   │       │           │   │   ├── CmShopProductImageController.java
│   │   │       │           │   │   ├── CmShopProductSkuController.java
│   │   │       │           │   │   ├── CmShopSupplierAccountController.java
│   │   │       │           │   │   ├── CmShopSupplierCapitalController.java
│   │   │       │           │   │   ├── CmShopSupplierCashController.java
│   │   │       │           │   │   ├── CmShopSupplierController.java
│   │   │       │           │   │   ├── CmShopSupplierServiceApplyController.java
│   │   │       │           │   │   ├── CmShopSupplierServiceSecurityController.java
│   │   │       │           │   │   ├── CmShopTourismOrderController.java
│   │   │       │           │   │   ├── CmShopTourismProductController.java
│   │   │       │           │   │   ├── CmShopUserAddressController.java
│   │   │       │           │   │   ├── CmShopUserController.java
│   │   │       │           │   │   ├── CmShopUserCouponController.java
│   │   │       │           │   │   ├── ShopConfigController.java
│   │   │       │           │   │   ├── ShopSettingController.java
│   │   │       │           │   │   ├── ShopUserBalanceController.java
│   │   │       │           │   │   ├── ShopUserGradeController.java
│   │   │       │           │   │   └── ShopUserPointsController.java
│   │   │       │           │   ├── entity/
│   │   │       │           │   │   ├── CategoryTree.java
│   │   │       │           │   │   ├── CmMainCategory.java
│   │   │       │           │   │   ├── CmMemberRechargeRecord.java
│   │   │       │           │   │   ├── CmShopApp.java
│   │   │       │           │   │   ├── CmShopAppWx.java
│   │   │       │           │   │   ├── CmShopCoupon.java
│   │   │       │           │   │   ├── CmShopGroupBuyingProduct.java
│   │   │       │           │   │   ├── CmShopGroupMember.java
│   │   │       │           │   │   ├── CmShopGroupOrder.java
│   │   │       │           │   │   ├── CmShopOrder.java
│   │   │       │           │   │   ├── CmShopOrderAddress.java
│   │   │       │           │   │   ├── CmShopOrderExtract.java
│   │   │       │           │   │   ├── CmShopOrderProduct.java
│   │   │       │           │   │   ├── CmShopOrderRefund.java
│   │   │       │           │   │   ├── CmShopOrderRefundAddress.java
│   │   │       │           │   │   ├── CmShopOrderSettled.java
│   │   │       │           │   │   ├── CmShopOrderTourismProduct.java
│   │   │       │           │   │   ├── CmShopProduct.java
│   │   │       │           │   │   ├── CmShopProductCategory.java
│   │   │       │           │   │   ├── CmShopProductComment.java
│   │   │       │           │   │   ├── CmShopProductImage.java
│   │   │       │           │   │   ├── CmShopProductSku.java
│   │   │       │           │   │   ├── CmShopSupplier.java
│   │   │       │           │   │   ├── CmShopSupplierAccount.java
│   │   │       │           │   │   ├── CmShopSupplierCapital.java
│   │   │       │           │   │   ├── CmShopSupplierCash.java
│   │   │       │           │   │   ├── CmShopSupplierServiceApply.java
│   │   │       │           │   │   ├── CmShopSupplierServiceSecurity.java
│   │   │       │           │   │   ├── CmShopTourismOrder.java
│   │   │       │           │   │   ├── CmShopTourismProduct.java
│   │   │       │           │   │   ├── CmShopUser.java
│   │   │       │           │   │   ├── CmShopUserAddress.java
│   │   │       │           │   │   ├── CmShopUserCart.java
│   │   │       │           │   │   ├── CmShopUserCoupon.java
│   │   │       │           │   │   ├── CmShopUserPoints.java
│   │   │       │           │   │   ├── CmTourismTraveler.java
│   │   │       │           │   │   ├── ServeProviderSync.java
│   │   │       │           │   │   ├── ShopSetting.java
│   │   │       │           │   │   ├── ShopUserBalance.java
│   │   │       │           │   │   ├── ShopUserGrade.java
│   │   │       │           │   │   └── ShopUserPoints.java
│   │   │       │           │   ├── enums/
│   │   │       │           │   │   ├── CouponEnum.java
│   │   │       │           │   │   ├── GroupOrderEnum.java
│   │   │       │           │   │   ├── OrderPayStatusEnum.java
│   │   │       │           │   │   ├── OrderPayTypeEnum.java
│   │   │       │           │   │   ├── OrderSourceEnum.java
│   │   │       │           │   │   ├── OrderStatusEnum.java
│   │   │       │           │   │   ├── OrderTypeEnum.java
│   │   │       │           │   │   ├── ProductEnum.java
│   │   │       │           │   │   ├── SendExpressEnum.java
│   │   │       │           │   │   ├── ServeItemEnum.java
│   │   │       │           │   │   ├── ServeStatusEnum.java
│   │   │       │           │   │   ├── ServeTypeEnum.java
│   │   │       │           │   │   └── SettingEnum.java
│   │   │       │           │   ├── interceptor/
│   │   │       │           │   │   └── FeignInterceptor.java
│   │   │       │           │   ├── listener/
│   │   │       │           │   │   ├── orderGroupTimeoutListener.java
│   │   │       │           │   │   ├── RabbitMqGroupPaymentListener.java
│   │   │       │           │   │   └── RabbitMqGroupPaymentMemberListener.java
│   │   │       │           │   ├── mapper/
│   │   │       │           │   │   ├── xml/
│   │   │       │           │   │   │   ├── CmMainCategoryMapper.xml
│   │   │       │           │   │   │   ├── CmMemberRechargeRecordMapper.xml
│   │   │       │           │   │   │   ├── CmShopAppMapper.xml
│   │   │       │           │   │   │   ├── CmShopAppWxMapper.xml
│   │   │       │           │   │   │   ├── CmShopCouponMapper.xml
│   │   │       │           │   │   │   ├── CmShopGroupBuyingProductMapper.xml
│   │   │       │           │   │   │   ├── CmShopGroupMemberMapper.xml
│   │   │       │           │   │   │   ├── CmShopGroupOrderMapper.xml
│   │   │       │           │   │   │   ├── CmShopOrderAddressMapper.xml
│   │   │       │           │   │   │   ├── CmShopOrderMapper.xml
│   │   │       │           │   │   │   ├── CmShopOrderProductMapper.xml
│   │   │       │           │   │   │   ├── CmShopOrderRefundMapper.xml
│   │   │       │           │   │   │   ├── CmShopOrderTourismProductMapper.xml
│   │   │       │           │   │   │   ├── CmShopProductCategoryMapper.xml
│   │   │       │           │   │   │   ├── CmShopProductCommentMapper.xml
│   │   │       │           │   │   │   ├── CmShopProductImageMapper.xml
│   │   │       │           │   │   │   ├── CmShopProductMapper.xml
│   │   │       │           │   │   │   ├── CmShopProductSkuMapper.xml
│   │   │       │           │   │   │   ├── CmShopSupplierAccountMapper.xml
│   │   │       │           │   │   │   ├── CmShopSupplierCapitalMapper.xml
│   │   │       │           │   │   │   ├── CmShopSupplierCashMapper.xml
│   │   │       │           │   │   │   ├── CmShopSupplierMapper.xml
│   │   │       │           │   │   │   ├── CmShopSupplierServiceApplyMapper.xml
│   │   │       │           │   │   │   ├── CmShopSupplierServiceSecurityMapper.xml
│   │   │       │           │   │   │   ├── CmShopTourismOrderMapper.xml
│   │   │       │           │   │   │   ├── CmShopTourismProductMapper.xml
│   │   │       │           │   │   │   ├── CmShopUserAddressMapper.xml
│   │   │       │           │   │   │   ├── CmShopUserCartMapper.xml
│   │   │       │           │   │   │   ├── CmShopUserCouponMapper.xml
│   │   │       │           │   │   │   ├── CmShopUserMapper.xml
│   │   │       │           │   │   │   ├── ShopConfigMapper.xml
│   │   │       │           │   │   │   ├── ShopUserBalanceMapper.xml
│   │   │       │           │   │   │   ├── ShopUserGradeMapper.xml
│   │   │       │           │   │   │   └── ShopUserPointsMapper.xml
│   │   │       │           │   │   ├── CmMainCategoryMapper.java
│   │   │       │           │   │   ├── CmMemberRechargeRecordMapper.java
│   │   │       │           │   │   ├── CmServeProviderSyncMapper.java
│   │   │       │           │   │   ├── CmShopAppMapper.java
│   │   │       │           │   │   ├── CmShopAppWxMapper.java
│   │   │       │           │   │   ├── CmShopCouponMapper.java
│   │   │       │           │   │   ├── CmShopGroupBuyingProductMapper.java
│   │   │       │           │   │   ├── CmShopGroupMemberMapper.java
│   │   │       │           │   │   ├── CmShopGroupOrderMapper.java
│   │   │       │           │   │   ├── CmShopOrderAddressMapper.java
│   │   │       │           │   │   ├── CmShopOrderExtractMapper.java
│   │   │       │           │   │   ├── CmShopOrderMapper.java
│   │   │       │           │   │   ├── CmShopOrderProductMapper.java
│   │   │       │           │   │   ├── CmShopOrderRefundAddressMapper.java
│   │   │       │           │   │   ├── CmShopOrderRefundMapper.java
│   │   │       │           │   │   ├── CmShopOrderSettledMapper.java
│   │   │       │           │   │   ├── CmShopOrderTourismProductMapper.java
│   │   │       │           │   │   ├── CmShopProductCategoryMapper.java
│   │   │       │           │   │   ├── CmShopProductCommentMapper.java
│   │   │       │           │   │   ├── CmShopProductImageMapper.java
│   │   │       │           │   │   ├── CmShopProductMapper.java
│   │   │       │           │   │   ├── CmShopProductSkuMapper.java
│   │   │       │           │   │   ├── CmShopSupplierAccountMapper.java
│   │   │       │           │   │   ├── CmShopSupplierCapitalMapper.java
│   │   │       │           │   │   ├── CmShopSupplierCashMapper.java
│   │   │       │           │   │   ├── CmShopSupplierMapper.java
│   │   │       │           │   │   ├── CmShopSupplierServiceApplyMapper.java
│   │   │       │           │   │   ├── CmShopSupplierServiceSecurityMapper.java
│   │   │       │           │   │   ├── CmShopTourismOrderMapper.java
│   │   │       │           │   │   ├── CmShopTourismProductMapper.java
│   │   │       │           │   │   ├── CmShopUserAddressMapper.java
│   │   │       │           │   │   ├── CmShopUserCartMapper.java
│   │   │       │           │   │   ├── CmShopUserCouponMapper.java
│   │   │       │           │   │   ├── CmShopUserMapper.java
│   │   │       │           │   │   ├── CmTourismTravelerMapper.java
│   │   │       │           │   │   ├── ServeProviderSyncMapper.java
│   │   │       │           │   │   ├── ShopSettingMapper.java
│   │   │       │           │   │   ├── ShopUserBalanceMapper.java
│   │   │       │           │   │   ├── ShopUserGradeMapper.java
│   │   │       │           │   │   └── ShopUserPointsMapper.java
│   │   │       │           │   ├── params/
│   │   │       │           │   │   ├── CmAddCartParam.java
│   │   │       │           │   │   ├── CmAuditParam.java
│   │   │       │           │   │   ├── CmDeliveryParam.java
│   │   │       │           │   │   ├── CmLiveServeItemParam.java
│   │   │       │           │   │   ├── CmLiveServeParam.java
│   │   │       │           │   │   ├── CmLiveServeTypeParam.java
│   │   │       │           │   │   ├── CmLiveStoreParam.java
│   │   │       │           │   │   ├── CmLiveWorkerCertificationAuditParam.java
│   │   │       │           │   │   ├── CmMyOrderAppParam.java
│   │   │       │           │   │   ├── CmOrderParam.java
│   │   │       │           │   │   ├── CmShopCouponParam.java
│   │   │       │           │   │   ├── CmShopGroupOrderParam.java
│   │   │       │           │   │   ├── CmShopOrderAddressParam.java
│   │   │       │           │   │   ├── CmShopProductParam.java
│   │   │       │           │   │   ├── CmShopSupplierAccountParam.java
│   │   │       │           │   │   ├── CmShopSupplierParam.java
│   │   │       │           │   │   ├── CmSupplierParam.java
│   │   │       │           │   │   └── CmUserDeliveryParam.java
│   │   │       │           │   ├── service/
│   │   │       │           │   │   ├── impl/
│   │   │       │           │   │   │   ├── CmMainCategoryServiceImpl.java
│   │   │       │           │   │   │   ├── CmMemberRechargeRecordServiceImpl.java
│   │   │       │           │   │   │   ├── CmServeProviderSyncServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopAppServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopAppWxServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopCouponServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopGroupBuyingProductServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopGroupMemberServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopGroupOrderServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopOrderAddressServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopOrderExtractServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopOrderProductServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopOrderRefundAddressImpl.java
│   │   │       │           │   │   │   ├── CmShopOrderRefundServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopOrderServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopOrderSettledServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopOrderTourismProductServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopProductCategoryServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopProductCommentServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopProductImageServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopProductServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopProductSkuServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopSupplierAccountServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopSupplierCapitalServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopSupplierCashServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopSupplierServiceApplyServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopSupplierServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopSupplierServiceSecurityServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopTourismOrderServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopTourismProductServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopUserAddressServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopUserCartServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopUserCouponServiceImpl.java
│   │   │       │           │   │   │   ├── CmShopUserServiceImpl.java
│   │   │       │           │   │   │   ├── ShopUserBalanceServiceImpl.java
│   │   │       │           │   │   │   ├── ShopUserGradeServiceImpl.java
│   │   │       │           │   │   │   └── ShopUserPointsServiceImpl.java
│   │   │       │           │   │   ├── ICmMainCategoryService.java
│   │   │       │           │   │   ├── ICmMemberRechargeRecordService.java
│   │   │       │           │   │   ├── ICmServeProviderSyncService.java
│   │   │       │           │   │   ├── ICmShopAppService.java
│   │   │       │           │   │   ├── ICmShopAppWxService.java
│   │   │       │           │   │   ├── ICmShopCouponService.java
│   │   │       │           │   │   ├── ICmShopGroupBuyingProductService.java
│   │   │       │           │   │   ├── ICmShopGroupMemberService.java
│   │   │       │           │   │   ├── ICmShopGroupOrderService.java
│   │   │       │           │   │   ├── ICmShopOrderAddressService.java
│   │   │       │           │   │   ├── ICmShopOrderExtractService.java
│   │   │       │           │   │   ├── ICmShopOrderProductService.java
│   │   │       │           │   │   ├── ICmShopOrderRefundAddressService.java
│   │   │       │           │   │   ├── ICmShopOrderRefundService.java
│   │   │       │           │   │   ├── ICmShopOrderService.java
│   │   │       │           │   │   ├── ICmShopOrderSettledService.java
│   │   │       │           │   │   ├── ICmShopOrderTourismProductService.java
│   │   │       │           │   │   ├── ICmShopProductCategoryService.java
│   │   │       │           │   │   ├── ICmShopProductCommentService.java
│   │   │       │           │   │   ├── ICmShopProductImageService.java
│   │   │       │           │   │   ├── ICmShopProductService.java
│   │   │       │           │   │   ├── ICmShopProductSkuService.java
│   │   │       │           │   │   ├── ICmShopSupplierAccountService.java
│   │   │       │           │   │   ├── ICmShopSupplierCapitalService.java
│   │   │       │           │   │   ├── ICmShopSupplierCashService.java
│   │   │       │           │   │   ├── ICmShopSupplierService.java
│   │   │       │           │   │   ├── ICmShopSupplierServiceApplyService.java
│   │   │       │           │   │   ├── ICmShopSupplierServiceSecurityService.java
│   │   │       │           │   │   ├── ICmShopTourismOrderService.java
│   │   │       │           │   │   ├── ICmShopTourismProductService.java
│   │   │       │           │   │   ├── ICmShopUserAddressService.java
│   │   │       │           │   │   ├── ICmShopUserCartService.java
│   │   │       │           │   │   ├── ICmShopUserCouponService.java
│   │   │       │           │   │   ├── ICmShopUserService.java
│   │   │       │           │   │   ├── IShopUserBalanceService.java
│   │   │       │           │   │   ├── IShopUserGradeService.java
│   │   │       │           │   │   └── IShopUserPointsService.java
│   │   │       │           │   ├── utils/
│   │   │       │           │   │   ├── CouponDeductUtils.java
│   │   │       │           │   │   ├── OrderUtils.java
│   │   │       │           │   │   ├── PayUtils.java
│   │   │       │           │   │   ├── PointsDeductUtils.java
│   │   │       │           │   │   ├── SettingUtils.java
│   │   │       │           │   │   └── WxPayUtils.java
│   │   │       │           │   └── vo/
│   │   │       │           │       ├── pay/
│   │   │       │           │       │   ├── WXPayOrderReqVO.java
│   │   │       │           │       │   └── WxPayRespVO.java
│   │   │       │           │       ├── CmMyOrderAppVo.java
│   │   │       │           │       ├── CmServeItem.java
│   │   │       │           │       ├── CmServeItemHot.java
│   │   │       │           │       ├── CmShopGroupBuyingProductVo.java
│   │   │       │           │       ├── CmShopGroupMemberVo.java
│   │   │       │           │       ├── CmShopGroupOrderVo.java
│   │   │       │           │       ├── CmShopMyOrderVo.java
│   │   │       │           │       ├── CmShopUserAddressParam.java
│   │   │       │           │       ├── CmShopUserVo.java
│   │   │       │           │       ├── CmStoreClerk.java
│   │   │       │           │       ├── CmSupplierRestaurantVo.java
│   │   │       │           │       ├── CmSupplierVo.java
│   │   │       │           │       ├── CommonOrderData.java
│   │   │       │           │       ├── DistributionVo.java
│   │   │       │           │       ├── OrderBuyParam.java
│   │   │       │           │       ├── OrderCreateParam.java
│   │   │       │           │       ├── OrderData.java
│   │   │       │           │       ├── OrderPayVo.java
│   │   │       │           │       ├── OrderRefundDetail.java
│   │   │       │           │       ├── OrderRefundParam.java
│   │   │       │           │       ├── OrderRefundVo.java
│   │   │       │           │       ├── OrderSource.java
│   │   │       │           │       ├── PayDataVo.java
│   │   │       │           │       ├── PlaceOrderVo.java
│   │   │       │           │       ├── PointsVo.java
│   │   │       │           │       ├── ProductBuyVo.java
│   │   │       │           │       ├── ProductCartVo.java
│   │   │       │           │       ├── ProductSkuVo.java
│   │   │       │           │       ├── RefundApprovalParam.java
│   │   │       │           │       ├── ServeFinishedVo.java
│   │   │       │           │       ├── ServeStartVo.java
│   │   │       │           │       ├── ShopUserParam.java
│   │   │       │           │       ├── StoreVo.java
│   │   │       │           │       ├── SupplierBuyVo.java
│   │   │       │           │       ├── SupplierCapitalParam.java
│   │   │       │           │       ├── SupplierRatioVo.java
│   │   │       │           │       ├── SupplierVo.java
│   │   │       │           │       ├── TempProductBuyVo.java
│   │   │       │           │       ├── TourismOrderCreateParam.java
│   │   │       │           │       ├── TourismParam.java
│   │   │       │           │       ├── TradeVo.java
│   │   │       │           │       ├── UpdateProductStockVo.java
│   │   │       │           │       ├── UserAddressVo.java
│   │   │       │           │       └── UserCouponVo.java
│   │   │       │           └── ShopCloudApplication.java
│   │   │       └── resources/
│   │   │           ├── wx/
│   │   │           │   └── apiclient_key.pem
│   │   │           ├── application.yml
│   │   │           └── logback-spring.xml
│   │   ├── Dockerfile
│   │   ├── pom.xml
│   │   └── README.md
│   ├── cm-cloud-sso/
│   │   └── src/
│   │       └── main/
│   │           └── java/
│   │               └── vip/
│   │                   └── xiaonuo/
│   │                       └── Main.java
│   ├── cm-cloud-supply/
│   │   ├── src/
│   │   │   └── main/
│   │   │       ├── java/
│   │   │       │   └── org/
│   │   │       │       └── jeecg/
│   │   │       │           ├── interceptor/
│   │   │       │           │   └── FeignInterceptor.java
│   │   │       │           ├── supply/
│   │   │       │           │   ├── controller/
│   │   │       │           │   │   ├── CmSupplyProductArchiveController.java
│   │   │       │           │   │   ├── CmSupplyProductCategoryController.java
│   │   │       │           │   │   ├── CmSupplySupplierController.java
│   │   │       │           │   │   └── CmSupplyWarehouseController.java
│   │   │       │           │   ├── entity/
│   │   │       │           │   │   ├── CategoryTree.java
│   │   │       │           │   │   ├── CmSupplyProductArchive.java
│   │   │       │           │   │   ├── CmSupplyProductCategory.java
│   │   │       │           │   │   ├── CmSupplySupplier.java
│   │   │       │           │   │   └── CmSupplyWarehouse.java
│   │   │       │           │   ├── mapper/
│   │   │       │           │   │   ├── xml/
│   │   │       │           │   │   │   ├── CmSupplyProductArchiveMapper.xml
│   │   │       │           │   │   │   ├── CmSupplyProductCategoryMapper.xml
│   │   │       │           │   │   │   ├── CmSupplySupplierMapper.xml
│   │   │       │           │   │   │   └── CmSupplyWarehouseMapper.xml
│   │   │       │           │   │   ├── CmSupplyProductArchiveMapper.java
│   │   │       │           │   │   ├── CmSupplyProductCategoryMapper.java
│   │   │       │           │   │   ├── CmSupplySupplierMapper.java
│   │   │       │           │   │   └── CmSupplyWarehouseMapper.java
│   │   │       │           │   ├── params/
│   │   │       │           │   │   ├── CategoryTreeModel.java
│   │   │       │           │   │   ├── CmSupplyInventoryParam.java
│   │   │       │           │   │   └── CmSupplyProductArchiveParam.java
│   │   │       │           │   └── service/
│   │   │       │           │       ├── impl/
│   │   │       │           │       │   ├── CmSupplyProductArchiveServiceImpl.java
│   │   │       │           │       │   ├── CmSupplyProductCategoryServiceImpl.java
│   │   │       │           │       │   ├── CmSupplySupplierServiceImpl.java
│   │   │       │           │       │   └── CmSupplyWarehouseServiceImpl.java
│   │   │       │           │       ├── ICmSupplyProductArchiveService.java
│   │   │       │           │       ├── ICmSupplyProductCategoryService.java
│   │   │       │           │       ├── ICmSupplySupplierService.java
│   │   │       │           │       └── ICmSupplyWarehouseService.java
│   │   │       │           └── SupplyCloudApplication.java
│   │   │       └── resources/
│   │   │           ├── application.yml
│   │   │           └── logback-spring.xml
│   │   ├── pom.xml
│   │   └── README.md
│   ├── cm-cloud-system/
│   │   ├── config/
│   │   │   └── jeecg/
│   │   │       └── code-template-online/
│   │   │           ├── common/
│   │   │           │   ├── form/
│   │   │           │   │   ├── native/
│   │   │           │   │   │   ├── vue3NativeComponents.ftl
│   │   │           │   │   │   ├── vue3NativeForm.ftl
│   │   │           │   │   │   ├── vue3NativeImport.ftl
│   │   │           │   │   │   ├── vue3NativeSearch.ftl
│   │   │           │   │   │   └── vueNativeSearchStyle.ftl
│   │   │           │   │   ├── vue3Jvxepopup.ftl
│   │   │           │   │   ├── vue3popup.ftl
│   │   │           │   │   └── vue3SearchStyle.ftl
│   │   │           │   ├── init/
│   │   │           │   │   ├── native/
│   │   │           │   │   │   ├── vue3NativeInitValue.ftl
│   │   │           │   │   │   ├── vue3NativeMainInitValue.ftl
│   │   │           │   │   │   └── vue3NativeSubInitValue.ftl
│   │   │           │   │   ├── initValue.ftl
│   │   │           │   │   └── initValueSub.ftl
│   │   │           │   ├── sql/
│   │   │           │   │   └── menu_insert.ftl
│   │   │           │   ├── validatorRulesTemplate/
│   │   │           │   │   ├── native/
│   │   │           │   │   │   ├── vue3CoreNative.ftl
│   │   │           │   │   │   └── vue3MainNative.ftl
│   │   │           │   │   ├── core.ftl
│   │   │           │   │   ├── main.ftl
│   │   │           │   │   ├── sub-vue3.ftl
│   │   │           │   │   └── sub.ftl
│   │   │           │   ├── blob.ftl
│   │   │           │   └── utils.ftl
│   │   │           ├── default/
│   │   │           │   ├── one/
│   │   │           │   │   └── java/
│   │   │           │   │       └── ${bussiPackage}/
│   │   │           │   │           └── ${entityPackage}/
│   │   │           │   │               ├── controller/
│   │   │           │   │               │   └── ${entityName}Controller.javai
│   │   │           │   │               ├── entity/
│   │   │           │   │               │   └── ${entityName}.javai
│   │   │           │   │               ├── mapper/
│   │   │           │   │               │   ├── xml/
│   │   │           │   │               │   │   └── ${entityName}Mapper.xml
│   │   │           │   │               │   └── ${entityName}Mapper.javai
│   │   │           │   │               ├── service/
│   │   │           │   │               │   ├── impl/
│   │   │           │   │               │   │   └── ${entityName}ServiceImpl.javai
│   │   │           │   │               │   └── I${entityName}Service.javai
│   │   │           │   │               ├── uniapp/
│   │   │           │   │               │   ├── ${entityName}Form.vue
│   │   │           │   │               │   └── ${entityName}List.vue
│   │   │           │   │               ├── vue/
│   │   │           │   │               │   ├── modules/
│   │   │           │   │               │   │   ├── ${entityName}Form.vuei
│   │   │           │   │               │   │   ├── ${entityName}Modal__Style#Drawer.vuei
│   │   │           │   │               │   │   └── ${entityName}Modal.vuei
│   │   │           │   │               │   ├── ${entityName}List.vuei
│   │   │           │   │               │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           │   │               ├── vue3/
│   │   │           │   │               │   ├── components/
│   │   │           │   │               │   │   ├── ${entityName}Form.vuei
│   │   │           │   │               │   │   └── ${entityName}Modal.vuei
│   │   │           │   │               │   ├── ${entityName}__api.tsi
│   │   │           │   │               │   ├── ${entityName}__data.tsi
│   │   │           │   │               │   ├── ${entityName}List.vuei
│   │   │           │   │               │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           │   │               └── vue3Native/
│   │   │           │   │                   ├── components/
│   │   │           │   │                   │   ├── ${entityName}Form.vuei
│   │   │           │   │                   │   └── ${entityName}Modal.vuei
│   │   │           │   │                   ├── ${entityName}__api.tsi
│   │   │           │   │                   ├── ${entityName}__data.tsi
│   │   │           │   │                   ├── ${entityName}List.vuei
│   │   │           │   │                   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           │   ├── onetomany/
│   │   │           │   │   └── java/
│   │   │           │   │       └── ${bussiPackage}/
│   │   │           │   │           └── ${entityPackage}/
│   │   │           │   │               ├── controller/
│   │   │           │   │               │   └── ${entityName}Controller.javai
│   │   │           │   │               ├── entity/
│   │   │           │   │               │   ├── [1-n]Entity.javai
│   │   │           │   │               │   └── ${entityName}.javai
│   │   │           │   │               ├── mapper/
│   │   │           │   │               │   ├── xml/
│   │   │           │   │               │   │   ├── [1-n]Mapper.xml
│   │   │           │   │               │   │   └── ${entityName}Mapper.xml
│   │   │           │   │               │   ├── [1-n]Mapper.javai
│   │   │           │   │               │   └── ${entityName}Mapper.javai
│   │   │           │   │               ├── service/
│   │   │           │   │               │   ├── impl/
│   │   │           │   │               │   │   ├── [1-n]ServiceImpl.javai
│   │   │           │   │               │   │   └── ${entityName}ServiceImpl.javai
│   │   │           │   │               │   ├── [1-n]Service.javai
│   │   │           │   │               │   └── I${entityName}Service.javai
│   │   │           │   │               ├── vo/
│   │   │           │   │               │   └── ${entityName}Page.javai
│   │   │           │   │               └── vue/
│   │   │           │   │                   ├── modules/
│   │   │           │   │                   │   ├── [1-n]Form.vuei
│   │   │           │   │                   │   ├── ${entityName}Form.vuei
│   │   │           │   │                   │   └── ${entityName}Modal.vuei
│   │   │           │   │                   ├── ${entityName}List.vuei
│   │   │           │   │                   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           │   └── tree/
│   │   │           │       └── java/
│   │   │           │           └── ${bussiPackage}/
│   │   │           │               └── ${entityPackage}/
│   │   │           │                   ├── controller/
│   │   │           │                   │   └── ${entityName}Controller.javai
│   │   │           │                   ├── entity/
│   │   │           │                   │   └── ${entityName}.javai
│   │   │           │                   ├── mapper/
│   │   │           │                   │   ├── xml/
│   │   │           │                   │   │   └── ${entityName}Mapper.xml
│   │   │           │                   │   └── ${entityName}Mapper.javai
│   │   │           │                   ├── service/
│   │   │           │                   │   ├── impl/
│   │   │           │                   │   │   └── ${entityName}ServiceImpl.javai
│   │   │           │                   │   └── I${entityName}Service.javai
│   │   │           │                   ├── vue/
│   │   │           │                   │   ├── modules/
│   │   │           │                   │   │   └── ${entityName}Modal.vuei
│   │   │           │                   │   ├── ${entityName}List.vuei
│   │   │           │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           │                   ├── vue3/
│   │   │           │                   │   ├── components/
│   │   │           │                   │   │   ├── ${entityName}Form.vuei
│   │   │           │                   │   │   └── ${entityName}Modal.vuei
│   │   │           │                   │   ├── ${entityName}__api.tsi
│   │   │           │                   │   ├── ${entityName}__data.tsi
│   │   │           │                   │   ├── ${entityName}List.vuei
│   │   │           │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           │                   └── vue3Native/
│   │   │           │                       ├── components/
│   │   │           │                       │   ├── ${entityName}Form.vuei
│   │   │           │                       │   └── ${entityName}Modal.vuei
│   │   │           │                       ├── ${entityName}__api.tsi
│   │   │           │                       ├── ${entityName}__data.tsi
│   │   │           │                       ├── ${entityName}List.vuei
│   │   │           │                       └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           ├── erp/
│   │   │           │   └── onetomany/
│   │   │           │       └── java/
│   │   │           │           └── ${bussiPackage}/
│   │   │           │               └── ${entityPackage}/
│   │   │           │                   ├── controller/
│   │   │           │                   │   └── ${entityName}Controller.javai
│   │   │           │                   ├── entity/
│   │   │           │                   │   ├── [1-n]Entity.javai
│   │   │           │                   │   └── ${entityName}.javai
│   │   │           │                   ├── mapper/
│   │   │           │                   │   ├── xml/
│   │   │           │                   │   │   ├── [1-n]Mapper.xml
│   │   │           │                   │   │   └── ${entityName}Mapper.xml
│   │   │           │                   │   ├── [1-n]Mapper.javai
│   │   │           │                   │   └── ${entityName}Mapper.javai
│   │   │           │                   ├── service/
│   │   │           │                   │   ├── impl/
│   │   │           │                   │   │   ├── [1-n]ServiceImpl.javai
│   │   │           │                   │   │   └── ${entityName}ServiceImpl.javai
│   │   │           │                   │   ├── [1-n]Service.javai
│   │   │           │                   │   └── I${entityName}Service.javai
│   │   │           │                   ├── vue/
│   │   │           │                   │   ├── modules/
│   │   │           │                   │   │   ├── [1-n]Modal.vuei
│   │   │           │                   │   │   └── ${entityName}Modal.vuei
│   │   │           │                   │   ├── [1-n]List.vuei
│   │   │           │                   │   ├── ${entityName}List.vuei
│   │   │           │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           │                   ├── vue3/
│   │   │           │                   │   ├── components/
│   │   │           │                   │   │   ├── [1-n]Modal.vuei
│   │   │           │                   │   │   └── ${entityName}Modal.vuei
│   │   │           │                   │   ├── [1-n]List.vuei
│   │   │           │                   │   ├── ${entityName}__api.tsi
│   │   │           │                   │   ├── ${entityName}__data.tsi
│   │   │           │                   │   ├── ${entityName}List.vuei
│   │   │           │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           │                   └── vue3Native/
│   │   │           │                       ├── components/
│   │   │           │                       │   ├── [1-n]Form.vuei
│   │   │           │                       │   ├── [1-n]Modal.vuei
│   │   │           │                       │   ├── ${entityName}Form.vuei
│   │   │           │                       │   └── ${entityName}Modal.vuei
│   │   │           │                       ├── [1-n]List.vuei
│   │   │           │                       ├── ${entityName}__api.tsi
│   │   │           │                       ├── ${entityName}__data.tsi
│   │   │           │                       ├── ${entityName}List.vuei
│   │   │           │                       └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           ├── inner-table/
│   │   │           │   └── onetomany/
│   │   │           │       └── java/
│   │   │           │           └── ${bussiPackage}/
│   │   │           │               └── ${entityPackage}/
│   │   │           │                   ├── controller/
│   │   │           │                   │   └── ${entityName}Controller.javai
│   │   │           │                   ├── entity/
│   │   │           │                   │   ├── [1-n]Entity.javai
│   │   │           │                   │   └── ${entityName}.javai
│   │   │           │                   ├── mapper/
│   │   │           │                   │   ├── xml/
│   │   │           │                   │   │   ├── [1-n]Mapper.xml
│   │   │           │                   │   │   └── ${entityName}Mapper.xml
│   │   │           │                   │   ├── [1-n]Mapper.javai
│   │   │           │                   │   └── ${entityName}Mapper.javai
│   │   │           │                   ├── service/
│   │   │           │                   │   ├── impl/
│   │   │           │                   │   │   ├── [1-n]ServiceImpl.javai
│   │   │           │                   │   │   └── ${entityName}ServiceImpl.javai
│   │   │           │                   │   ├── [1-n]Service.javai
│   │   │           │                   │   └── I${entityName}Service.javai
│   │   │           │                   ├── vo/
│   │   │           │                   │   └── ${entityName}Page.javai
│   │   │           │                   ├── vue/
│   │   │           │                   │   ├── modules/
│   │   │           │                   │   │   ├── [1-n]Form.vuei
│   │   │           │                   │   │   ├── ${entityName}Form.vuei
│   │   │           │                   │   │   └── ${entityName}Modal.vuei
│   │   │           │                   │   ├── subTables/
│   │   │           │                   │   │   └── [1-n]SubTable.vuei
│   │   │           │                   │   ├── ${entityName}List.vuei
│   │   │           │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           │                   └── vue3/
│   │   │           │                       ├── components/
│   │   │           │                       │   ├── [1-n]Form.vuei
│   │   │           │                       │   ├── ${entityName}Form.vuei
│   │   │           │                       │   └── ${entityName}Modal.vuei
│   │   │           │                       ├── subTables/
│   │   │           │                       │   └── [1-n]SubTable.vuei
│   │   │           │                       ├── ${entityName}__api.tsi
│   │   │           │                       ├── ${entityName}__data.tsi
│   │   │           │                       ├── ${entityName}List.vuei
│   │   │           │                       └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           ├── jvxe/
│   │   │           │   └── onetomany/
│   │   │           │       └── java/
│   │   │           │           └── ${bussiPackage}/
│   │   │           │               └── ${entityPackage}/
│   │   │           │                   ├── controller/
│   │   │           │                   │   └── ${entityName}Controller.javai
│   │   │           │                   ├── entity/
│   │   │           │                   │   ├── [1-n]Entity.javai
│   │   │           │                   │   └── ${entityName}.javai
│   │   │           │                   ├── mapper/
│   │   │           │                   │   ├── xml/
│   │   │           │                   │   │   ├── [1-n]Mapper.xml
│   │   │           │                   │   │   └── ${entityName}Mapper.xml
│   │   │           │                   │   ├── [1-n]Mapper.javai
│   │   │           │                   │   └── ${entityName}Mapper.javai
│   │   │           │                   ├── service/
│   │   │           │                   │   ├── impl/
│   │   │           │                   │   │   ├── [1-n]ServiceImpl.javai
│   │   │           │                   │   │   └── ${entityName}ServiceImpl.javai
│   │   │           │                   │   ├── [1-n]Service.javai
│   │   │           │                   │   └── I${entityName}Service.javai
│   │   │           │                   ├── vo/
│   │   │           │                   │   └── ${entityName}Page.javai
│   │   │           │                   ├── vue/
│   │   │           │                   │   ├── modules/
│   │   │           │                   │   │   ├── [1-n]Form.vuei
│   │   │           │                   │   │   ├── ${entityName}Form.vuei
│   │   │           │                   │   │   └── ${entityName}Modal.vuei
│   │   │           │                   │   ├── ${entityName}List.vuei
│   │   │           │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           │                   ├── vue3/
│   │   │           │                   │   ├── components/
│   │   │           │                   │   │   ├── [1-n]Form.vuei
│   │   │           │                   │   │   ├── ${entityName}Form.vuei
│   │   │           │                   │   │   └── ${entityName}Modal.vuei
│   │   │           │                   │   ├── ${entityName}__api.tsi
│   │   │           │                   │   ├── ${entityName}__data.tsi
│   │   │           │                   │   ├── ${entityName}List.vuei
│   │   │           │                   │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           │                   └── vue3Native/
│   │   │           │                       ├── components/
│   │   │           │                       │   ├── [1-n]Form.vuei
│   │   │           │                       │   ├── ${entityName}Form.vuei
│   │   │           │                       │   └── ${entityName}Modal.vuei
│   │   │           │                       ├── ${entityName}__api.tsi
│   │   │           │                       ├── ${entityName}__data.tsi
│   │   │           │                       ├── ${entityName}List.vuei
│   │   │           │                       └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │           └── tab/
│   │   │               └── onetomany/
│   │   │                   └── java/
│   │   │                       └── ${bussiPackage}/
│   │   │                           └── ${entityPackage}/
│   │   │                               ├── controller/
│   │   │                               │   └── ${entityName}Controller.javai
│   │   │                               ├── entity/
│   │   │                               │   ├── [1-n]Entity.javai
│   │   │                               │   └── ${entityName}.javai
│   │   │                               ├── mapper/
│   │   │                               │   ├── xml/
│   │   │                               │   │   ├── [1-n]Mapper.xml
│   │   │                               │   │   └── ${entityName}Mapper.xml
│   │   │                               │   ├── [1-n]Mapper.javai
│   │   │                               │   └── ${entityName}Mapper.javai
│   │   │                               ├── service/
│   │   │                               │   ├── impl/
│   │   │                               │   │   ├── [1-n]ServiceImpl.javai
│   │   │                               │   │   └── ${entityName}ServiceImpl.javai
│   │   │                               │   ├── [1-n]Service.javai
│   │   │                               │   └── I${entityName}Service.javai
│   │   │                               ├── vo/
│   │   │                               │   └── ${entityName}Page.javai
│   │   │                               ├── vue/
│   │   │                               │   ├── modules/
│   │   │                               │   │   ├── [1-n]Form.vuei
│   │   │                               │   │   ├── ${entityName}Form.vuei
│   │   │                               │   │   └── ${entityName}Modal.vuei
│   │   │                               │   ├── ${entityName}List.vuei
│   │   │                               │   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   │                               └── vue3/
│   │   │                                   ├── components/
│   │   │                                   │   ├── [1-n]Form.vuei
│   │   │                                   │   ├── ${entityName}Form.vuei
│   │   │                                   │   └── ${entityName}Modal.vuei
│   │   │                                   ├── ${entityName}__api.tsi
│   │   │                                   ├── ${entityName}__data.tsi
│   │   │                                   ├── ${entityName}List.vuei
│   │   │                                   └── V${currentDate}_1__menu_insert_${entityName}.sql
│   │   ├── src/
│   │   │   └── main/
│   │   │       ├── java/
│   │   │       │   └── org/
│   │   │       │       └── jeecg/
│   │   │       │           └── SystemCloudApplication.java
│   │   │       └── resources/
│   │   │           ├── jeecg/
│   │   │           │   ├── jeecg_config.properties
│   │   │           │   └── jeecg_database.properties
│   │   │           ├── application.yml
│   │   │           └── logback-spring.xml
│   │   ├── .DS_Store
│   │   ├── Dockerfile
│   │   ├── pom.xml
│   │   └── README.md
│   ├── cm-cloud-tickets/
│   │   ├── libs/
│   │   │   ├── dhnetsdk.dll
│   │   │   └── netsdk-1.0-demo.jar
│   │   ├── src/
│   │   │   └── main/
│   │   │       ├── java/
│   │   │       │   └── org/
│   │   │       │       └── jeecg/
│   │   │       │           ├── tickets/
│   │   │       │           │   ├── api/
│   │   │       │           │   │   ├── MuseumApi.java
│   │   │       │           │   │   ├── MuseumMachineApi.java
│   │   │       │           │   │   ├── ScenicApi.java
│   │   │       │           │   │   ├── TicketApi.java
│   │   │       │           │   │   ├── TicketsApi.java
│   │   │       │           │   │   ├── TicketsEnumsApi.java
│   │   │       │           │   │   └── UnAuthApi.java
│   │   │       │           │   ├── config/
│   │   │       │           │   │   ├── DaHuaConfig.java
│   │   │       │           │   │   └── PayConfig.java
│   │   │       │           │   ├── lib/
│   │   │       │           │   │   └── DaHuaSDK.java
│   │   │       │           │   ├── museum/
│   │   │       │           │   │   ├── controller/
│   │   │       │           │   │   │   ├── MuseumController.java
│   │   │       │           │   │   │   └── MuseumReserveController.java
│   │   │       │           │   │   ├── entity/
│   │   │       │           │   │   │   ├── Museum.java
│   │   │       │           │   │   │   ├── MuseumInterval.java
│   │   │       │           │   │   │   ├── MuseumMachine.java
│   │   │       │           │   │   │   ├── MuseumReserve.java
│   │   │       │           │   │   │   ├── MuseumReserveGroup.java
│   │   │       │           │   │   │   ├── MuseumReserveTicket.java
│   │   │       │           │   │   │   └── TicketCommand.java
│   │   │       │           │   │   ├── enums/
│   │   │       │           │   │   │   ├── CommandStatus.java
│   │   │       │           │   │   │   └── MuseumStatus.java
│   │   │       │           │   │   ├── mapper/
│   │   │       │           │   │   │   ├── xml/
│   │   │       │           │   │   │   │   ├── MuseumIntervalMapper.xml
│   │   │       │           │   │   │   │   ├── MuseumMapper.xml
│   │   │       │           │   │   │   │   ├── MuseumReserveMapper.xml
│   │   │       │           │   │   │   │   └── TicketCommandMapper.xml
│   │   │       │           │   │   │   ├── MuseumIntervalMapper.java
│   │   │       │           │   │   │   ├── MuseumMapper.java
│   │   │       │           │   │   │   ├── MuseumReserveMapper.java
│   │   │       │           │   │   │   └── TicketCommandMapper.java
│   │   │       │           │   │   ├── param/
│   │   │       │           │   │   │   ├── MuseumReserveParam.java
│   │   │       │           │   │   │   └── Reserve.java
│   │   │       │           │   │   ├── service/
│   │   │       │           │   │   │   ├── MuseumReserveService.java
│   │   │       │           │   │   │   ├── MuseumService.java
│   │   │       │           │   │   │   └── TicketCommandService.java
│   │   │       │           │   │   └── view/
│   │   │       │           │   │       ├── MuseumIntervalNode.java
│   │   │       │           │   │       ├── MuseumIntervalView.java
│   │   │       │           │   │       ├── MuseumReserveView.java
│   │   │       │           │   │       └── MuseumView.java
│   │   │       │           │   ├── scenic/
│   │   │       │           │   │   ├── controller/
│   │   │       │           │   │   │   ├── ScenicDeviceController.java
│   │   │       │           │   │   │   ├── ScenicSpotController.java
│   │   │       │           │   │   │   └── ScenicTicketController.java
│   │   │       │           │   │   ├── entity/
│   │   │       │           │   │   │   ├── ScenicComment.java
│   │   │       │           │   │   │   ├── ScenicDevice.java
│   │   │       │           │   │   │   ├── ScenicGuide.java
│   │   │       │           │   │   │   ├── ScenicNews.java
│   │   │       │           │   │   │   ├── ScenicPic.java
│   │   │       │           │   │   │   ├── ScenicSpot.java
│   │   │       │           │   │   │   ├── ScenicSpotInfo.java
│   │   │       │           │   │   │   └── ScenicTicket.java
│   │   │       │           │   │   ├── enums/
│   │   │       │           │   │   │   ├── DeviceBrand.java
│   │   │       │           │   │   │   ├── DeviceCategory.java
│   │   │       │           │   │   │   ├── ScenicLevel.java
│   │   │       │           │   │   │   └── ScenicStatus.java
│   │   │       │           │   │   ├── mapper/
│   │   │       │           │   │   │   ├── xml/
│   │   │       │           │   │   │   │   ├── ScenicDeviceMapper.xml
│   │   │       │           │   │   │   │   ├── ScenicSpotMapper.xml
│   │   │       │           │   │   │   │   └── ScenicTicketMapper.xml
│   │   │       │           │   │   │   ├── ScenicDeviceMapper.java
│   │   │       │           │   │   │   ├── ScenicSpotMapper.java
│   │   │       │           │   │   │   └── ScenicTicketMapper.java
│   │   │       │           │   │   ├── service/
│   │   │       │           │   │   │   ├── ScenicDeviceService.java
│   │   │       │           │   │   │   ├── ScenicSpotService.java
│   │   │       │           │   │   │   └── ScenicTicketService.java
│   │   │       │           │   │   └── view/
│   │   │       │           │   │       ├── CHMParams.java
│   │   │       │           │   │       ├── ScenicTicketView.java
│   │   │       │           │   │       └── ScenicView.java
│   │   │       │           │   ├── ticket/
│   │   │       │           │   │   ├── controller/
│   │   │       │           │   │   │   ├── CombinedTicketController.java
│   │   │       │           │   │   │   ├── TicketOrderController.java
│   │   │       │           │   │   │   └── TicketRefundController.java
│   │   │       │           │   │   ├── entity/
│   │   │       │           │   │   │   ├── CmDhUserWriteOff.java
│   │   │       │           │   │   │   ├── CombinedTicket.java
│   │   │       │           │   │   │   ├── TicketItem.java
│   │   │       │           │   │   │   ├── TicketOrder.java
│   │   │       │           │   │   │   ├── TicketRefundInfo.java
│   │   │       │           │   │   │   ├── TicketStub.java
│   │   │       │           │   │   │   ├── TicketVerification.java
│   │   │       │           │   │   │   ├── TicketVerificationLog.java
│   │   │       │           │   │   │   ├── UnionTicketInfo.java
│   │   │       │           │   │   │   └── USER_INFO.java
│   │   │       │           │   │   ├── enums/
│   │   │       │           │   │   │   ├── OrderStatus.java
│   │   │       │           │   │   │   ├── RefundStatus.java
│   │   │       │           │   │   │   ├── TicketCategory.java
│   │   │       │           │   │   │   ├── TicketItemStatus.java
│   │   │       │           │   │   │   ├── TicketStatus.java
│   │   │       │           │   │   │   ├── TicketType.java
│   │   │       │           │   │   │   ├── VerificationCategory.java
│   │   │       │           │   │   │   └── VerificationChannel.java
│   │   │       │           │   │   ├── mapper/
│   │   │       │           │   │   │   ├── xml/
│   │   │       │           │   │   │   │   ├── CmDhUserWriteOffMapper.xml
│   │   │       │           │   │   │   │   ├── CombinedTicketMapper.xml
│   │   │       │           │   │   │   │   ├── TicketItemMapper.xml
│   │   │       │           │   │   │   │   ├── TicketOrderMapper.xml
│   │   │       │           │   │   │   │   ├── TicketRefundInfoMapper.xml
│   │   │       │           │   │   │   │   ├── TicketStubMapper.xml
│   │   │       │           │   │   │   │   ├── TicketVerificationMapper.xml
│   │   │       │           │   │   │   │   └── UnionTicketInfoMapper.xml
│   │   │       │           │   │   │   ├── CmDhUserWriteOffMapper.java
│   │   │       │           │   │   │   ├── CombinedTicketMapper.java
│   │   │       │           │   │   │   ├── TicketItemMapper.java
│   │   │       │           │   │   │   ├── TicketOrderMapper.java
│   │   │       │           │   │   │   ├── TicketRefundInfoMapper.java
│   │   │       │           │   │   │   ├── TicketStubMapper.java
│   │   │       │           │   │   │   ├── TicketVerificationMapper.java
│   │   │       │           │   │   │   └── UnionTicketInfoMapper.java
│   │   │       │           │   │   ├── service/
│   │   │       │           │   │   │   ├── CombinedTicketService.java
│   │   │       │           │   │   │   ├── TicketItemService.java
│   │   │       │           │   │   │   ├── TicketOrderService.java
│   │   │       │           │   │   │   ├── TicketRefundInfoService.java
│   │   │       │           │   │   │   ├── TicketStubService.java
│   │   │       │           │   │   │   └── TicketVerificationService.java
│   │   │       │           │   │   └── view/
│   │   │       │           │   │       ├── CombinedTicketView.java
│   │   │       │           │   │       ├── TicketNode.java
│   │   │       │           │   │       └── TicketRefundInfoView.java
│   │   │       │           │   ├── utils/
│   │   │       │           │   │   ├── safe/
│   │   │       │           │   │   │   └── TOTP.java
│   │   │       │           │   │   ├── AppWxUtils.java
│   │   │       │           │   │   ├── DHLoginManager.java
│   │   │       │           │   │   ├── DHUtils.java
│   │   │       │           │   │   ├── LogUtil.java
│   │   │       │           │   │   └── TicketUtil.java
│   │   │       │           │   └── view/
│   │   │       │           │       ├── DHProperties.java
│   │   │       │           │       ├── PayResult.java
│   │   │       │           │       └── SelectNode.java
│   │   │       │           └── TicketsCloudApplication.java
│   │   │       └── resources/
│   │   │           └── application.yml
│   │   └── pom.xml
│   ├── .DS_Store
│   ├── cm-cloud-tickets.zip
│   ├── docker-compose.yml
│   └── pom.xml
├── docs/
│   └── specs/
│       ├── agent-workflow.md
│       └── review-guidelines.md
├── docs-项目背景项目计划/
│   ├── 交付文档/
│   │   ├── 知识点/
│   │   │   └── 微服务架构基础概念.html
│   │   ├── 重新实施/
│   │   │   ├── db-backup/
│   │   │   │   └── 20260527-b2b-system-auth-before-init/
│   │   │   │       ├── cm_tourism_system_auth_tables_before_b2b_init.sql
│   │   │   │       ├── counts_after_b2b_init.txt
│   │   │   │       └── counts_before.txt
│   │   │   ├── 库存双业务域重新设计.md
│   │   │   ├── b2b_permission_role_user_init.sql
│   │   │   └── B2B权限角色数据库执行计划.md
│   │   ├── TODO事项/
│   │   │   ├── b2b-design-todos.md
│   │   │   ├── b2b-merchant-onboarding-permission-plan.md
│   │   │   └── b2b-public-onboarding-plan.md
│   │   ├── b2b-display-name-enrichment-delivery.md
│   │   ├── b2b-merchant-onboarding-permission-delivery.md
│   │   ├── b2b-service-startup-guide.md
│   │   ├── build-troubleshooting.md
│   │   ├── docker-microservice-deployment-guide.md
│   │   ├── mac-b2b-log-startup-script-guide.md
│   │   ├── mac-server-code-deploy-guide.md
│   │   ├── phase0-scaffold-delivery.md
│   │   ├── phase1-supplier-delivery.md
│   │   ├── phase2-catalog-stock-delivery.md
│   │   ├── phase3-store-order-delivery.md
│   │   ├── phase3-verification-notes.md
│   │   ├── phase4-payment-delivery.md
│   │   ├── phase5-collective-delivery.md
│   │   └── phase6-settlement-delivery.md
│   ├── 联调文档/
│   │   ├── backend-missing-apis.md
│   │   └── frontend-api-path-corrections.md
│   ├── b2b-api-contract.md
│   ├── b2b-implementation-plan.md
│   ├── b2b-module-design.md
│   ├── b2b-module-detail-design.md
│   ├── business-requirements.md
│   ├── modules-analysis.md
│   └── project-overview.md
├── scripts/
│   └── b2b-stack-log.sh
├── .gitignore
├── AGENTS.md
├── docker-compose.yml
├── pom.xml
└── README.md
```
