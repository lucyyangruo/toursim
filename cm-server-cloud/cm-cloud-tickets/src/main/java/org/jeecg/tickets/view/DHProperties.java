package org.jeecg.tickets.view;

import lombok.Data;
import org.jeecg.tickets.ticket.entity.USER_INFO;

@Data
public class DHProperties {
    String ip;
    Integer port;
    String user;
    String pass;
    USER_INFO userInfo;

    public DHProperties(String ip, Integer port, String user, String pass) {
        this.ip = ip;
        this.port = port;
        this.user = user;
        this.pass = pass;
    }

    public DHProperties() {
    }
}
