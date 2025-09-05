注意：
-----------------------------------
1、jdk要求17
2、服务之间调用时，请在[cm-module-system]模块下建立对应的服务api,例如[cm-system-api]
3、生成代码后放到[cm-server-cloud]对应的服务下
4、服务路由需要在[网关路由]中自行配置
5、账号密码： admin/123456
```

后台目录结构
-----------------------------------
```
├─elderly-care（父POM： 项目依赖、modules组织）
│  ├─cm-boot-base-core（共通模块： 工具类、config、权限、查询过滤器、注解等）
│  ├─cm-module-system  System系统管理目录
│  │  ├─cm-system-biz    System系统管理权限等功能
│  │  ├─cm-system-start  System单体启动项目(8080）
│  │  ├─cm-system-api    System系统管理模块对外api
│  │  │  ├─cm-system-cloud-api   System模块对外提供的微服务接口
│  │  │  ├─cm-system-local-api   System模块对外提供的单体接口
│  ├─cm-server-cloud           --微服务模块
├─cm-cloud-basic       --基础信息管理系统(7002)
├─cm-cloud-care       --主动关怀系统(7003)
├─cm-cloud-club       --夕阳俱乐部(7004)
├─cm-cloud-datav       --数据可视化系统(7005)
├─cm-cloud-device       --物联网设备调度平台(7006)
├─cm-cloud-gateway       --微服务网关模块(9999)
├─cm-cloud-health       --养老健康评估系统(7007)
├─cm-cloud-help       --帮扶管理系统(7008)
├─cm-cloud-live       --生活服务系统(7009)
├─cm-cloud-nacos       --Nacos服务模块(8848)
├─cm-cloud-point       --积分系统(7010)
├─cm-cloud-shop       --电子商城系统(7011)
├─cm-cloud-system  --System微服务启动项目(7001)
├─cm-cloud-volunteer  --志愿者时间银行(7012)
```

启动项目
-----------------------------------

- [IDEA启动前后端项目](https://help.jeecg.com/java/setup/idea/startup.html)
- [Docker一键启动前后端](https://help.jeecg.com/java/docker/quick.html)


微服务启动
-----------------------------------
- [单体快速切换微服务](https://help.jeecg.com/java/springcloud/switchcloud/monomer.html)
- [Docker启动微服务后台](https://help.jeecg.com/java/docker/springcloud.html)
