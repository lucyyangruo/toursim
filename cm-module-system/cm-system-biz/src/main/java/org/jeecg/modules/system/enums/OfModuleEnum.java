
package org.jeecg.modules.system.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public enum OfModuleEnum {
    BASIC_XT("基础信息管理系统", "11","http://183.201.231.23:5005/images/ht-home/icon-a1.png","http://183.201.231.23:5005/images/ht-home/icon-a2.png","http://183.201.231.23:5005/images/ht-home/icon-a3.png"),
    CARE_XT("主动关怀管理系统", "8","http://183.201.231.23:5005/images/ht-home/icon-b1.png","http://183.201.231.23:5005/images/ht-home/icon-b2.png","http://183.201.231.23:5005/images/ht-home/icon-b3.png"),
    HELP_XT("帮扶信息管理系统", "6","http://183.201.231.23:5005/images/ht-home/icon-c1.png","http://183.201.231.23:5005/images/ht-home/icon-c2.png","http://183.201.231.23:5005/images/ht-home/icon-c3.png"),
    VOLUNTEER_XT("志愿者时间银行系统", "9","http://183.201.231.23:5005/images/ht-home/icon-d1.png","http://183.201.231.23:5005/images/ht-home/icon-d2.png","http://183.201.231.23:5005/images/ht-home/icon-d3.png"),
    CLUB_XT("夕阳俱乐部管理系统", "5","http://183.201.231.23:5005/images/ht-home/icon-e1.png","http://183.201.231.23:5005/images/ht-home/icon-e2.png","http://183.201.231.23:5005/images/ht-home/icon-e3.png"),
    DEVICE_XT("物联网设备调度平台", "10","http://183.201.231.23:5005/images/ht-home/icon-f1.png","http://183.201.231.23:5005/images/ht-home/icon-f2.png","http://183.201.231.23:5005/images/ht-home/icon-f3.png"),
    SHOP_XT("电子商城管理系统", "12","http://183.201.231.23:5005/images/ht-home/icon-g1.png","http://183.201.231.23:5005/images/ht-home/icon-g2.png","http://183.201.231.23:5005/images/ht-home/icon-g3.png"),
    LIVE_XT("生活服务管理系统", "7","http://183.201.231.23:5005/images/ht-home/icon-h1.png","http://183.201.231.23:5005/images/ht-home/icon-h2.png","http://183.201.231.23:5005/images/ht-home/icon-h3.png"),
    ELDERL_POINT_XT("养老积分管理系统", "3","http://183.201.231.23:5005/images/ht-home/icon-i1.png","http://183.201.231.23:5005/images/ht-home/icon-i2.png","http://183.201.231.23:5005/images/ht-home/icon-i3.png"),
    KNOWLEDGE_XT("知识共享管理系统", "2","http://183.201.231.23:5005/images/ht-home/icon-j1.png","http://183.201.231.23:5005/images/ht-home/icon-j2.png","http://183.201.231.23:5005/images/ht-home/icon-j3.png"),
    HEALTH_XT("健康体检管理系统", "4","http://183.201.231.23:5005/images/ht-home/icon-k1.png","http://183.201.231.23:5005/images/ht-home/icon-k2.png","http://183.201.231.23:5005/images/ht-home/icon-k3.png"),
    SYSTEM_XT("系统管理", "13","http://183.201.231.23:5005/images/ht-home/icon-m1.png","http://183.201.231.23:5005/images/ht-home/icon-m2.png","http://183.201.231.23:5005/images/ht-home/icon-m3.png");

    private String name;
    private String ofModule;
    private String iconOneUrl;
    private String iconTwoUrl;
    private String iconBJUrl;
    private static final Map<String, OfModuleEnum> OF_MODULE_MAP = Arrays.stream(values()).collect(Collectors.toMap(OfModuleEnum::getOfModule, e -> e));

    public static OfModuleEnum getEnumByOfModule(String ofModule) {
        return OF_MODULE_MAP.get(ofModule);
    }

}