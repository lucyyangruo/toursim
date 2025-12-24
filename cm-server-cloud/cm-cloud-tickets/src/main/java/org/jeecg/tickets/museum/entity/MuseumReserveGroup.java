package org.jeecg.tickets.museum.entity;

import lombok.Data;

/**
 * 预约团队
 */
@Data
public class MuseumReserveGroup {
    String groupName;
    String groupAdmin;
    String groupContact;
    String verificationCode;
}
