package org.jeecg.supply.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.SelectTreeModel;
import org.jeecg.supply.entity.CategoryTree;
import org.jeecg.supply.entity.CmSupplyProductCategory;
import org.jeecg.supply.params.CategoryTreeModel;

import java.util.List;

/**
 * @Description: 商品分类表
 * @Author: jeecg-boot
 * @Date:   2024-08-26
 * @Version: V1.0
 */
public interface ICmSupplyProductCategoryService extends IService<CmSupplyProductCategory> {

	/**根节点父ID的值*/
	public static final String ROOT_PID_VALUE = "0";

	/**树节点有子节点状态值*/
	public static final String HASCHILD = "1";

	/**树节点无子节点状态值*/
	public static final String NOCHILD = "0";

	/**
	 * 新增节点
	 *
	 * @param cmSupplyProductCategory
	 */
	void addCmSupplyProductCategory(CmSupplyProductCategory cmSupplyProductCategory);

	/**
   * 修改节点
   *
   * @param cmSupplyProductCategory
   * @throws JeecgBootException
   */
	void updateCmSupplyProductCategory(CmSupplyProductCategory cmSupplyProductCategory) throws JeecgBootException;

	/**
	 * 删除节点
	 *
	 * @param id
   * @throws JeecgBootException
	 */
	void deleteCmSupplyProductCategory(String id) throws JeecgBootException;

	  /**
	   * 查询所有数据，无分页
	   *
	   * @param queryWrapper
	   * @return List<CmShopProductCategory>
	   */
    List<CmSupplyProductCategory> queryTreeListNoPage(QueryWrapper<CmSupplyProductCategory> queryWrapper);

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
