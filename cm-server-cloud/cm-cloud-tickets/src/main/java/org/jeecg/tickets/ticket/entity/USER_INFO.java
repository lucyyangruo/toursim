package org.jeecg.tickets.ticket.entity;

import lombok.Data;

@Data
public class USER_INFO {
    public String userId; // 用户ID
    public String userName; // 用户名
    public String identityCode; // 房间号

    public void setUser(String userId, String userName, String identityCode) {
        this.userId = userId;
        this.userName = userName;
        this.identityCode = identityCode;
    }
}
