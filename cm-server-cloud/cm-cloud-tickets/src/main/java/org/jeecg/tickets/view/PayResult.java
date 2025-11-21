package org.jeecg.tickets.view;

import lombok.Data;

@Data
public class PayResult {
    String result;
    String reqTraceNum;
    String respTraceNum;
    String respMsg;
    String bizData;

}
