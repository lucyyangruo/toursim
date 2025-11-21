package org.jeecg.tickets.scenic.view;

import lombok.Data;

@Data
public class CHMParams {
String SN;
String CodeVal;
String CodeType;

    public String getSN() {
        return SN;
    }

    public void setSN(String SN) {
        this.SN = SN;
    }

    public String getCodeVal() {
        return CodeVal;
    }

    public void setCodeVal(String codeVal) {
        CodeVal = codeVal;
    }

    public String getCodeType() {
        return CodeType;
    }

    public void setCodeType(String codeType) {
        CodeType = codeType;
    }
}
