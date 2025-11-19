package org.jeecg.tickets.veiw;

import lombok.Data;

@Data
public class PayResult {
    String result;
    String reqTraceNum;
    String respMsg;
    String bizData;

}
