package org.jeecg.exterior.params;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 会员信息查询参数
 */
@Data
public class CmMemberInfoParam {
    @NotNull(message = "类型不能为空")
    private String infoType;
    @NotNull(message = "商户会员编号不能为空")
    private String signNum;
}
