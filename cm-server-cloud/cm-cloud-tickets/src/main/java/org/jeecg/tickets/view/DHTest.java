package org.jeecg.tickets.view;

import lombok.Data;
import org.jeecg.tickets.ticket.entity.USER_INFO;

@Data
public class DHTest {
    String ip;
    Integer port;
    String user;
    String pass;
    USER_INFO userInfo;
}
