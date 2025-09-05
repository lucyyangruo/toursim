package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.common.system.vo.SelectTreeModel;
import org.jeecg.shop.constant.CommonRedisKey;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.CategoryTree;
import org.jeecg.shop.entity.CmShopProductCategory;
import org.jeecg.shop.mapper.CmShopProductCategoryMapper;
import org.jeecg.shop.service.ICmShopProductCategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 商品分类表
 * @Author: jeecg-boot
 * @Date: 2024-08-26
 * @Version: V1.0
 */
@Service
public class CmShopProductCategoryServiceImpl extends ServiceImpl<CmShopProductCategoryMapper, CmShopProductCategory> implements ICmShopProductCategoryService {

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public void addCmShopProductCategory(CmShopProductCategory cmShopProductCategory) {
        //新增时设置hasChild为0
        cmShopProductCategory.setHasChild(ICmShopProductCategoryService.NOCHILD);
        if (oConvertUtils.isEmpty(cmShopProductCategory.getParentId())) {
            cmShopProductCategory.setParentId(ICmShopProductCategoryService.ROOT_PID_VALUE);
        } else {
            //如果当前节点父ID不为空 则设置父节点的hasChildren 为1
            CmShopProductCategory parent = baseMapper.selectById(cmShopProductCategory.getParentId());
            if (parent != null && !"1".equals(parent.getHasChild())) {
                parent.setHasChild("1");
                baseMapper.updateById(parent);
            }
        }
        baseMapper.insert(cmShopProductCategory);
        initProductCategoryRedis(cmShopProductCategory.getType());
    }

    @Override
    public void updateCmShopProductCategory(CmShopProductCategory cmShopProductCategory) {
        CmShopProductCategory entity = this.getById(cmShopProductCategory.getId());
        if (entity == null) {
            throw new JeecgBootException("未找到对应实体");
        }
        String old_pid = entity.getParentId().toString();
        String new_pid = cmShopProductCategory.getParentId().toString();
        if (!old_pid.equals(new_pid)) {
            updateOldParentNode(old_pid);
            if (oConvertUtils.isEmpty(new_pid)) {
                cmShopProductCategory.setParentId(ICmShopProductCategoryService.ROOT_PID_VALUE);
            }
            if (!ICmShopProductCategoryService.ROOT_PID_VALUE.equals(cmShopProductCategory.getParentId())) {
                baseMapper.updateTreeNodeStatus(cmShopProductCategory.getParentId().toString(), ICmShopProductCategoryService.HASCHILD);
            }
        }
        baseMapper.updateById(cmShopProductCategory);
        initProductCategoryRedis(cmShopProductCategory.getType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCmShopProductCategory(String id) throws JeecgBootException {
        //查询选中节点下所有子节点一并删除
        id = this.queryTreeChildIds(id);
        if (id.indexOf(",") > 0) {
            StringBuffer sb = new StringBuffer();
            String[] idArr = id.split(",");
            String type = "";
            for (String idVal : idArr) {
                if (idVal != null) {
                    CmShopProductCategory cmShopProductCategory = this.getById(idVal);
                    String pidVal = cmShopProductCategory.getParentId().toString();
                    type = cmShopProductCategory.getType();
                    //查询此节点上一级是否还有其他子节点
                    List<CmShopProductCategory> dataList = baseMapper.selectList(new QueryWrapper<CmShopProductCategory>().eq("parent_id", pidVal).notIn("id", Arrays.asList(idArr)));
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
            CmShopProductCategory cmShopProductCategory = this.getById(id);
            if (cmShopProductCategory == null) {
                throw new JeecgBootException("未找到对应实体");
            }
            updateOldParentNode(cmShopProductCategory.getParentId().toString());
            baseMapper.deleteById(id);
            initProductCategoryRedis(cmShopProductCategory.getType());
        }
    }

    @Override
    public List<CmShopProductCategory> queryTreeListNoPage(QueryWrapper<CmShopProductCategory> queryWrapper) {
        List<CmShopProductCategory> dataList = baseMapper.selectList(queryWrapper);
        List<CmShopProductCategory> mapList = new ArrayList<>();
        for (CmShopProductCategory data : dataList) {
            String pidVal = data.getParentId().toString();
            //递归查询子节点的根节点
            if (pidVal != null && !ICmShopProductCategoryService.NOCHILD.equals(pidVal)) {
                CmShopProductCategory rootVal = this.getTreeRoot(pidVal);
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
            LambdaQueryWrapper<CmShopProductCategory> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(CmShopProductCategory::getParentId, parentCode);
            List<CmShopProductCategory> list = baseMapper.selectList(queryWrapper);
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
        if (!ICmShopProductCategoryService.ROOT_PID_VALUE.equals(pid)) {
            Long count = baseMapper.selectCount(new QueryWrapper<CmShopProductCategory>().eq("parent_id", pid));
            if (count == null || count <= 1) {
                baseMapper.updateTreeNodeStatus(pid, ICmShopProductCategoryService.NOCHILD);
            }
        }
    }

    /**
     * 递归查询节点的根节点
     *
     * @param pidVal
     * @return
     */
    private CmShopProductCategory getTreeRoot(String pidVal) {
        CmShopProductCategory data = baseMapper.selectById(pidVal);
        if (data != null && !ICmShopProductCategoryService.ROOT_PID_VALUE.equals(data.getParentId())) {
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
        List<CmShopProductCategory> dataList = baseMapper.selectList(new QueryWrapper<CmShopProductCategory>().eq("parent_id", pidVal));
        if (dataList != null && dataList.size() > 0) {
            for (CmShopProductCategory tree : dataList) {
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
        String cacheKey = String.format(CommonRedisKey.PRODUCT_CATEGORY_DATA,type);
        Object object = redisTemplate.opsForValue().get(cacheKey);
        if(object != null){
            return JSONObject.parseArray(JSONObject.toJSONString(object), CategoryTree.class);
        }
        List<CmShopProductCategory> filteredCategoryList = list(new LambdaQueryWrapper<CmShopProductCategory>()
                .eq(CmShopProductCategory::getType, type)
                .eq(CmShopProductCategory::getDelFlag, CommonConstant.DEL_FLAG_0));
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

    private List<CategoryTree> getChildren(CategoryTree currentMenu, List<CmShopProductCategory> allMenu) {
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
        List<CmShopProductCategory> categoryList = list();
        Map<String, CmShopProductCategory> categoryMap = categoryList.stream()
                .collect(Collectors.toMap(CmShopProductCategory::getId, category -> category));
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

    private List<CategoryTree> queryCategoryListByParentId(String parentId,String type) {
        LambdaQueryWrapper<CmShopProductCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CmShopProductCategory::getParentId, parentId);
        queryWrapper.eq(CmShopProductCategory::getType, type);
        queryWrapper.orderByAsc(CmShopProductCategory::getSort);
        return this.list(queryWrapper).stream().map(this::convertToCategoryTree).collect(Collectors.toList());
    }

    private CategoryTree convertToCategoryTree(CmShopProductCategory item) {
        CategoryTree tree = new CategoryTree();
        BeanUtils.copyProperties(item, tree);
        return tree;
    }

    private List<String> getAncestorIdsRecursive(String categoryId, Map<String, CmShopProductCategory> categoryMap) {
        List<String> ids = new ArrayList<>();
        String currentId = categoryId;

        while (currentId != null && !currentId.isEmpty()) {
            CmShopProductCategory currentCategory = categoryMap.get(currentId);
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
        String cacheKey = String.format(CommonRedisKey.PRODUCT_CATEGORY_DATA,type);
        redisTemplate.delete(cacheKey);
        queryCategoryTreeList(type);
    }
}