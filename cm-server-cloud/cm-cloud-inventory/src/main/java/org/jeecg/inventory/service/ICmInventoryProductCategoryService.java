package org.jeecg.inventory.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.SelectTreeModel;
import org.jeecg.inventory.entity.CategoryTree;
import org.jeecg.inventory.entity.CmInventoryProductCategory;
import org.jeecg.inventory.params.CategoryTreeModel;

import java.util.List;

/**
 * @Description: 商品分类表
 * @Author: jeecg-boot
 * @Date:   2024-08-26
 * @Version: V1.0
 */
public interface ICmInventoryProductCategoryService extends IService<CmInventoryProductCategory> {

	/**根节点父ID的值*/
	public static final String ROOT_PID_VALUE = "0";

	/**树节点有子节点状态值*/
	public static final String HASCHILD = "1";

	/**树节点无子节点状态值*/
	public static final String NOCHILD = "0";

	/**
	 * 新增节点
	 *
	 * @param cmInventoryProductCategory
	 */
	void addCmInventoryProductCategory(CmInventoryProductCategory cmInventoryProductCategory);

	/**
   * 修改节点
   *
   * @param cmInventoryProductCategory
   * @throws JeecgBootException
   */
	void updateCmInventoryProductCategory(CmInventoryProductCategory cmInventoryProductCategory) throws JeecgBootException;

	/**
	 * 删除节点
	 *
	 * @param id
   * @throws JeecgBootException
	 */
	void deleteCmInventoryProductCategory(String id) throws JeecgBootException;

	  /**
	   * 查询所有数据，无分页
	   *
	   * @param queryWrapper
	   * @return List<CmShopProductCategory>
	   */
    List<CmInventoryProductCategory> queryTreeListNoPage(QueryWrapper<CmInventoryProductCategory> queryWrapper);

	/**
	 * 【vue3专用】根据父级编码加载分类字典的数据
	 *
	 * @param parentCode
	 * @return
	 */
	List<SelectTreeModel> queryListByCode(String parentCode);

	/**
	 * 【vue3专用】根据pid查询子节点集合
	 *
	 * @param pid
	 * @return
	 */
	List<SelectTreeModel> queryListByPid(String pid);

    List<CategoryTree> queryCategoryTreeList(String type);

	List<String> queryCategoryIdList(CategoryTree root);

	/**
	 * 通过节点id查询完整路径
	 * @param categoryId
	 * @return
	 */
	String getAncestorIds(String categoryId);

    List<CategoryTree> queryTopCategoryList(String type);

	List<CategoryTree> queryCategoryListById(String categoryId,String type);

	List<CategoryTree> queryRestaurantTypeList(String type);

	/**
	 * 树结构
	 */
	List<CategoryTreeModel> getProductCategoryTreeList(String parentId, String primaryKey);
}
