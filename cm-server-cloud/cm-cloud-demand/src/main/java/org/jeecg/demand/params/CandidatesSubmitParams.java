package org.jeecg.demand.params;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: shi
 * @Date: 2025/09/24/10:17
 * @Description:
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="候选确认对象", description="候选确认对象")
public class CandidatesSubmitParams {
    private String demandId;
    private List<String> supplierIds;
}
