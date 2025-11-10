package org.jeecg.inventory.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
public class CategoryTree {
    private String id;
    private String name;
    private String imageId;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<CategoryTree> children;
}
