package org.jeecg.inventory.params;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.inventory.entity.CmInventoryProductCategory;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 部门表 存储树结构数据的实体类
 * <p>
 *
 * @Author Steve
 * @Since 2019-01-22
 */
@Data
public class CategoryTreeModel implements Serializable{

    private static final long serialVersionUID = 1L;

    private String key;

    private String value;

    private String title;

    private boolean isLeaf;
    /**产品分类id*/
    private String id;
    /**分类名称*/
    private String name;
    /**上级分类id*/
    private String parentId;
    /**是否有子节点*/
    private String hasChild;
    /**排序方式(数字越小越靠前)*/
    private Integer sort;
    /**0表示未删除,1表示删除*/
    private Integer delFlag;
    /**租户id*/
    private String tenantId;
    private String type;

    private List<CategoryTreeModel> children = new ArrayList<>();


    /**
     * @param category
     */
	public CategoryTreeModel(CmInventoryProductCategory category) {
		this.key = category.getId();
        this.value = category.getId();
        this.title = category.getName();
        this.id = category.getId();
        this.parentId = category.getParentId();
        this.name = category.getName();
        this.sort = category.getSort();
        if("0" == category.getHasChild()){
            this.isLeaf = false;
        } else{
            this.isLeaf = true;
        }
    }

}
