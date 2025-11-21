package org.jeecg.tickets.scenic.view;

import lombok.Data;
import org.jeecg.tickets.scenic.entity.*;

import java.util.List;

@Data
public class ScenicView {
    ScenicSpot scenicSpot;
    String intro;
    List<ScenicPic> scenicPicList;
    List<ScenicTicket> scenicTicketList;
    List<ScenicNews> scenicNewsList;
    List<ScenicGuide> scenicGuideList;
    List<ScenicComment> scenicCommentList;
}
