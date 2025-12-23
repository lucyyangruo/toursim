package org.jeecg.inventory.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.system.vo.SelectTreeModel;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.inventory.entity.CategoryTree;
import org.jeecg.inventory.entity.CmInventoryProductCategory;
import org.jeecg.inventory.mapper.CmInventoryProductCategoryMapper;
import org.jeecg.inventory.params.CategoryTreeModel;
import org.jeecg.inventory.service.ICmInventoryProductCategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 商品分类表
 * @Author: jeecg-boot
 * @Date: 2024-08-26
 * @Version: V1.0
 */
@Service
public class CmInventoryProductCategoryServiceImpl extends ServiceImpl<CmInventoryProductCategoryMapper, CmInventoryProductCategory> implements ICmInventoryProductCategoryService {

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public void addCmInventoryProductCategory(CmInventoryProductCategory cmShopProductCategory) {
        String id = String.valueOf(IdWorker.getId());
        cmShopProductCategory.setId(id);
        //新增时设置hasChild为0
        cmShopProductCategory.setHasChild(ICmInventoryProductCategoryService.NOCHILD);
        if (oConvertUtils.isEmpty(cmShopProductCategory.getParentId())) {
            cmShopProductCategory.setParentId(ICmInventoryProductCategoryService.ROOT_PID_VALUE);
            cmShopProductCategory.setParentIds(ICmInventoryProductCategoryService.ROOT_PID_VALUE + "," + id);
        } else {
            //如果当前节点父ID不为空 则设置父节点的hasChildren 为1
            CmInventoryProductCategory parent = baseMapper.selectById(cmShopProductCategory.getParentId());
            if (parent != null && !"1".equals(parent.getHasChild())) {
                parent.setHasChild("1");
                baseMapper.updateById(parent);
            }
            cmShopProductCategory.setParentIds(parent.getParentIds() + "," + id);
        }
        baseMapper.insert(cmShopProductCategory);
        initProductCategoryRedis(cmShopProductCategory.getType());
    }

    @Override
    public void updateCmInventoryProductCategory(CmInventoryProductCategory cmShopProductCategory) {
        CmInventoryProductCategory entity = this.getById(cmShopProductCategory.getId());
        if (entity == null) {
            throw new JeecgBootException("未找到对应实体");
        }
        String old_pid = entity.getParentId().toString();
        String new_pid = cmShopProductCategory.getParentId().toString();
        if (!old_pid.equals(new_pid)) {
            updateOldParentNode(old_pid);
            if (oConvertUtils.isEmpty(new_pid)) {
                cmShopProductCategory.setParentId(ICmInventoryProductCategoryService.ROOT_PID_VALUE);
            }
            if (!ICmInventoryProductCategoryService.ROOT_PID_VALUE.equals(cmShopProductCategory.getParentId())) {
                baseMapper.updateTreeNodeStatus(cmShopProductCategory.getParentId().toString(), ICmInventoryProductCategoryService.HASCHILD);
            }
        }
        baseMapper.updateById(cmShopProductCategory);
        initProductCategoryRedis(cmShopProductCategory.getType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCmInventoryProductCategory(String id) throws JeecgBootException {
        //查询选中节点下所有子节点一并删除
        id = this.queryTreeChildIds(id);
        if (id.indexOf(",") > 0) {
            StringBuffer sb = new StringBuffer();
            String[] idArr = id.split(",");
            String type = "";
            for (String idVal : idArr) {
                if (idVal != null) {
                    CmInventoryProductCategory cmShopProductCategory = this.getById(idVal);
                    String pidVal = cmShopProductCategory.getParentId().toString();
                    type = cmShopProductCategory.getType();
                    //查询此节点上一级是否还有其他子节点
                    List<CmInventoryProductCategory> dataList = baseMapper.selectList(new QueryWrapper<CmInventoryProductCategory>().eq("parent_id", pidVal).notIn("id", Arrays.asList(idArr)));
                    boolean flag = (dataList == null || dataList.size() == 0) && !Arrays.asList(idArr).contains(pidVal) && !sb.toString().contains(pidVal);
                    if (flag) {
                        //如果当前节点原本有子节点 现在木有了，更新状态
                        sb.append(pidVal).append(",");
                    }
                }
            }
            //批量删除节点
            baseMapper.deleteBatchIds(Arrays.asList(idArr));
            //修改已无子节点的标识
            String[] pidArr = sb.toString().split(",");
            for (String pid : pidArr) {
                this.updateOldParentNode(pid);
            }
            initProductCategoryRedis(type);
        } else {
            CmInventoryProductCategory cmShopProductCategory = this.getById(id);
            if (cmShopProductCategory == null) {
                throw new JeecgBootException("未找到对应实体");
            }
            updateOldParentNode(cmShopProductCategory.getParentId().toString());
            baseMapper.deleteById(id);
            initProductCategoryRedis(cmShopProductCategory.getType());
        }
    }

    @Override
    public List<CmInventoryProductCategory> queryTreeListNoPage(QueryWrapper<CmInventoryProductCategory> queryWrapper) {
        List<CmInventoryProductCategory> dataList = baseMapper.selectList(queryWrapper);
        List<CmInventoryProductCategory> mapList = new ArrayList<>();
        for (CmInventoryProductCategory data : dataList) {
            String pidVal = data.getParentId().toString();
            //递归查询子节点的根节点
            if (pidVal != null && !ICmInventoryProductCategoryService.NOCHILD.equals(pidVal)) {
                CmInventoryProductCategory rootVal = this.getTreeRoot(pidVal);
                if (rootVal != null && !mapList.contains(rootVal)) {
                    mapList.add(rootVal);
                }
            } else {
                if (!mapList.contains(data)) {
                    mapList.add(data);
                }
            }
        }
        return mapList;
    }

    @Override
    public List<SelectTreeModel> queryListByCode(String parentCode) {
        String pid = ROOT_PID_VALUE;
        if (oConvertUtils.isNotEmpty(parentCode)) {
            LambdaQueryWrapper<CmInventoryProductCategory> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(CmInventoryProductCategory::getParentId, parentCode);
            List<CmInventoryProductCategory> list = baseMapper.selectList(queryWrapper);
            if (list == null || list.size() == 0) {
                throw new JeecgBootException("该编码【" + parentCode + "】不存在，请核实!");
            }
            if (list.size() > 1) {
                throw new JeecgBootException("该编码【" + parentCode + "】存在多个，请核实!");
            }
            pid = list.get(0).getId().toString();
        }
        return baseMapper.queryListByPid(pid, null);
    }

    @Override
    public List<SelectTreeModel> queryListByPid(String pid) {
        if (oConvertUtils.isEmpty(pid)) {
            pid = ROOT_PID_VALUE;
        }
        return baseMapper.queryListByPid(pid, null);
    }


    /**
     * 根据所传pid查询旧的父级节点的子节点并修改相应状态值
     *
     * @param pid
     */
    private void updateOldParentNode(String pid) {
        if (!ICmInventoryProductCategoryService.ROOT_PID_VALUE.equals(pid)) {
            Long count = baseMapper.selectCount(new QueryWrapper<CmInventoryProductCategory>().eq("parent_id", pid));
            if (count == null || count <= 1) {
                baseMapper.updateTreeNodeStatus(pid, ICmInventoryProductCategoryService.NOCHILD);
            }
        }
    }

    /**
     * 递归查询节点的根节点
     *
     * @param pidVal
     * @return
     */
    private CmInventoryProductCategory getTreeRoot(String pidVal) {
        CmInventoryProductCategory data = baseMapper.selectById(pidVal);
        if (data != null && !ICmInventoryProductCategoryService.ROOT_PID_VALUE.equals(data.getParentId())) {
            return this.getTreeRoot(data.getParentId().toString());
        } else {
            return data;
        }
    }

    /**
     * 根据id查询所有子节点id
     *
     * @param ids
     * @return
     */
    private String queryTreeChildIds(String ids) {
        //获取id数组
        String[] idArr = ids.split(",");
        StringBuffer sb = new StringBuffer();
        for (String pidVal : idArr) {
            if (pidVal != null) {
                if (!sb.toString().contains(pidVal)) {
                    if (sb.toString().length() > 0) {
                        sb.append(",");
                    }
                    sb.append(pidVal);
                    this.getTreeChildIds(pidVal, sb);
                }
            }
        }
        return sb.toString();
    }

    /**
     * 递归查询所有子节点
     *
     * @param pidVal
     * @param sb
     * @return
     */
    private StringBuffer getTreeChildIds(String pidVal, StringBuffer sb) {
        List<CmInventoryProductCategory> dataList = baseMapper.selectList(new QueryWrapper<CmInventoryProductCategory>().eq("parent_id", pidVal));
        if (dataList != null && dataList.size() > 0) {
            for (CmInventoryProductCategory tree : dataList) {
                if (!sb.toString().contains(tree.getId().toString())) {
                    sb.append(",").append(tree.getId());
                }
                this.getTreeChildIds(tree.getId().toString(), sb);
            }
        }
        return sb;
    }

    @Override
    public List<CategoryTree> queryCategoryTreeList(String type) {
        String cacheKey = String.format("product.inventory.category.data:%s",type);
        Object object = redisTemplate.opsForValue().get(cacheKey);
        if(object != null){
            return JSONObject.parseArray(JSONObject.toJSONString(object), CategoryTree.class);
        }
        List<CmInventoryProductCategory> filteredCategoryList = list(new LambdaQueryWrapper<CmInventoryProductCategory>()
                .eq(CmInventoryProductCategory::getType, type)
                .eq(CmInventoryProductCategory::getDelFlag, CommonConstant.DEL_FLAG_0));
        List<CategoryTree> result = filteredCategoryList.stream().filter((item) -> ROOT_PID_VALUE.equals(item.getParentId())).map((map) -> {
            CategoryTree ct = new CategoryTree();
            BeanUtils.copyProperties(map, ct);
            ct.setChildren(getChildren(ct, filteredCategoryList));
            return ct;
        }).collect(Collectors.toList());
        if(!CollectionUtils.isEmpty(result)){
            redisTemplate.opsForValue().set(cacheKey, result);
        }
        return result;
    }

    private List<CategoryTree> getChildren(CategoryTree currentMenu, List<CmInventoryProductCategory> allMenu) {
        return allMenu.stream().filter(item -> currentMenu.getId().equals(item.getParentId())).map((m) -> {
            CategoryTree ct = new CategoryTree();
            BeanUtils.copyProperties(m, ct);
            ct.setChildren(getChildren(ct, allMenu));
            return ct;
        }).collect(Collectors.toList());
    }

    public List<String> queryCategoryIdList(CategoryTree root) {
        List<String> ids = new ArrayList<>();
        collectCategoryIds(root, ids);
        return ids;
    }

    private void collectCategoryIds(CategoryTree node, List<String> ids) {
        if (node != null) {
            ids.add(node.getId());
            List<CategoryTree> children = node.getChildren();
            if (oConvertUtils.isNotEmpty(children)){
                for (CategoryTree child : node.getChildren()) {
                    collectCategoryIds(child, ids);
                }
            }
        }
    }

    public String getAncestorIds(String categoryId) {
        List<CmInventoryProductCategory> categoryList = list();
        Map<String, CmInventoryProductCategory> categoryMap = categoryList.stream()
                .collect(Collectors.toMap(CmInventoryProductCategory::getId, category -> category));
        List<String> ancestorIdsList = getAncestorIdsRecursive(categoryId, categoryMap);

        // 逆序拼接结果
        StringBuilder result = new StringBuilder();
        for (int i = ancestorIdsList.size() - 1; i >= 0; i--) {
            if (result.length() > 0) {
                result.append("/");
            }
            result.append(ancestorIdsList.get(i));
        }

        return result.toString();
    }

    @Override
    public List<CategoryTree> queryTopCategoryList(String type) {
        return queryCategoryListByParentId(ROOT_PID_VALUE,type);
    }

    @Override
    public List<CategoryTree> queryCategoryListById(String parentId,String type) {
        return queryCategoryListByParentId(parentId,type);
    }

    @Override
    public List<CategoryTree> queryRestaurantTypeList(String type) {
        return queryCategoryListByParentId(ROOT_PID_VALUE,type);
    }

    /**
     * 树结构
     */
    @Override
    public List<CategoryTreeModel> getProductCategoryTreeList(String parentId, String primaryKey) {
        // 查询所有未删除的商品分类
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<CmInventoryProductCategory> list = baseMapper.selectList(
                new LambdaQueryWrapper<CmInventoryProductCategory>()
                        .eq(CmInventoryProductCategory::getDelFlag, CommonConstant.DEL_FLAG_0)
                        // 数据隔离
                        .eq(CmInventoryProductCategory::getCreateBy, user.getUsername())
                        .orderByDesc(CmInventoryProductCategory::getSort)
        );

        // 建立ID与模型的映射
        Map<String, CategoryTreeModel> treeModelMap = new HashMap<>();
        List<CategoryTreeModel> allNodes = new ArrayList<>();
        for (CmInventoryProductCategory category : list) {
            CategoryTreeModel treeModel = new CategoryTreeModel(category);
            treeModelMap.put(category.getId(), treeModel);
            allNodes.add(treeModel);
        }

        // 构建父子关系
        List<CategoryTreeModel> rootNodes = new ArrayList<>();
        if (!CollectionUtils.isEmpty(allNodes)) {
            for (CategoryTreeModel node : allNodes) {
                String nodeParentId = node.getParentId();
                // 匹配当前层级的根节点
                if (ROOT_PID_VALUE.equals(nodeParentId)) {
                    rootNodes.add(node);
                } else {
                    // 查找父节点，添加当前节点到父节点的子列表
                    CategoryTreeModel parentNode = treeModelMap.get(nodeParentId);
                    if (parentNode != null) {
                        parentNode.getChildren().add(node);
                        // 子节点按sort升序排序
                        parentNode.getChildren().sort(Comparator.comparingInt(CategoryTreeModel::getSort));
                    }
                }
            }
        }

        // 根节点按sort升序排序
        rootNodes.sort(Comparator.comparingInt(CategoryTreeModel::getSort));

        return rootNodes;
    }

    private List<CategoryTree> queryCategoryListByParentId(String parentId,String type) {
        LambdaQueryWrapper<CmInventoryProductCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CmInventoryProductCategory::getParentId, parentId);
        queryWrapper.eq(CmInventoryProductCategory::getType, type);
        queryWrapper.orderByAsc(CmInventoryProductCategory::getSort);
        return this.list(queryWrapper).stream().map(this::convertToCategoryTree).collect(Collectors.toList());
    }

    private CategoryTree convertToCategoryTree(CmInventoryProductCategory item) {
        CategoryTree tree = new CategoryTree();
        BeanUtils.copyProperties(item, tree);
        return tree;
    }

    private List<String> getAncestorIdsRecursive(String categoryId, Map<String, CmInventoryProductCategory> categoryMap) {
        List<String> ids = new ArrayList<>();
        String currentId = categoryId;

        while (currentId != null && !currentId.isEmpty()) {
            CmInventoryProductCategory currentCategory = categoryMap.get(currentId);
            if (currentCategory == null) {
                break;
            }

            ids.add(currentCategory.getId());
            currentId = currentCategory.getParentId();
        }

        return ids;
    }

    //将商品/餐饮树存入redis
    private void initProductCategoryRedis(String type) {
        String cacheKey = String.format("product.inventory.category.data:%s",type);
        redisTemplate.delete(cacheKey);
        queryCategoryTreeList(type);
    }
}
