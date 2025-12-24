package org.jeecg.tickets.museum.param;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
@Data
public class MuseumReserveParam {
    String museumId;
    String groupName;
    String groupAdmin;
    String groupContact;
    String filePath;
    String userId; // 后台管理添加使用
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date beginTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime;
    List<Reserve> reserveList = new ArrayList<>();


}
