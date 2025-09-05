package org.jeecg.modules.system.sysConfig.entity;

import lombok.Data;
import java.util.List;

// 服务实体类，包含名称、关键词列表、URL
@Data
public class Services {
    private String name;
    private List<String> keywords;
    private String url;
    private String urlType;

    public Services(String name, List<String> keywords, String url, String urlType) {
        this.name = name;
        this.keywords = keywords;
        this.url = url;
        this.urlType = urlType;
    }

}
