package org.jeecg.shop.vo;

import lombok.Data;
import org.jeecg.shop.entity.CmTourismTraveler;
import java.util.Date;
import java.util.List;

@Data
public class TourismParam {
    private Boolean isUsePoints;
    private String couponId;
    private String paySource;
    private String productId;
    private Integer productNum;
    private String userID;
    private String remark;
    private String contactName;
    private String contactPhone;
    private String reservationTime;
    private List<CmTourismTraveler> travelerList;
}
