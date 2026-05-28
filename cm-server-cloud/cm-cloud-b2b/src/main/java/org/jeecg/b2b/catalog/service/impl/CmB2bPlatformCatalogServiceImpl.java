package org.jeecg.b2b.catalog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.catalog.entity.CmB2bPlatformCatalog;
import org.jeecg.b2b.catalog.entity.CmB2bPlatformCatalogTier;
import org.jeecg.b2b.catalog.mapper.CmB2bPlatformCatalogMapper;
import org.jeecg.b2b.catalog.mapper.CmB2bPlatformCatalogTierMapper;
import org.jeecg.b2b.catalog.service.ICmB2bPlatformCatalogService;
import org.jeecg.b2b.catalog.vo.CatalogAddVO;
import org.jeecg.b2b.catalog.vo.CatalogAdminVO;
import org.jeecg.b2b.catalog.vo.CatalogStoreVO;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierQuote;
import org.jeecg.b2b.supplier.mapper.CmB2bSupplierQuoteMapper;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CmB2bPlatformCatalogServiceImpl extends ServiceImpl<CmB2bPlatformCatalogMapper, CmB2bPlatformCatalog>
        implements ICmB2bPlatformCatalogService {

    @Autowired
    private CmB2bPlatformCatalogTierMapper catalogTierMapper;

    @Autowired
    private CmB2bSupplierQuoteMapper supplierQuoteMapper;

    /** 新增目录商品，若请求体包含 catalogTiers 则一并保存阶梯价。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String add(CatalogAddVO vo) {
        CmB2bPlatformCatalog catalog = new CmB2bPlatformCatalog();
        BeanUtils.copyProperties(vo, catalog, "id", "catalogTiers");
        catalog.setStatus(catalog.getStatus() != null ? catalog.getStatus() : 0);
        catalog.setMinOrderQty(catalog.getMinOrderQty() != null ? catalog.getMinOrderQty() : 1);
        catalog.setCommissionRate(catalog.getCommissionRate() != null ? catalog.getCommissionRate() : BigDecimal.ZERO);
        catalog.setSortOrder(catalog.getSortOrder() != null ? catalog.getSortOrder() : 0);
        catalog.setCreateTime(new Date());
        save(catalog);

        saveTiers(catalog.getId(), vo.getCatalogTiers());
        return catalog.getId();
    }

    /** 编辑目录商品：更新主记录，先清除旧阶梯价再重新插入新阶梯。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(CatalogAddVO vo) {
        if (vo.getId() == null || vo.getId().isEmpty()) {
            throw new JeecgBootException("编辑时 id 不能为空");
        }
        CmB2bPlatformCatalog catalog = getById(vo.getId());
        if (catalog == null) {
            throw new JeecgBootException("目录商品不存在");
        }
        BeanUtils.copyProperties(vo, catalog, "catalogTiers");
        catalog.setUpdateTime(new Date());
        updateById(catalog);

        // 删除旧阶梯，重新插入
        QueryWrapper<CmB2bPlatformCatalogTier> delQw = new QueryWrapper<>();
        delQw.eq("catalog_id", vo.getId());
        catalogTierMapper.delete(delQw);
        saveTiers(vo.getId(), vo.getCatalogTiers());
    }

    /** 上下架目录商品（status：1=上架，0=下架）。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void shelf(String id, Integer status, String remark) {
        CmB2bPlatformCatalog catalog = getById(id);
        if (catalog == null) {
            throw new JeecgBootException("目录商品不存在");
        }
        catalog.setStatus(status);
        catalog.setUpdateTime(new Date());
        updateById(catalog);
    }

    /** 门店侧商品列表：仅返回 status=1 的上架商品，不含供应商报价等敏感字段。 */
    @Override
    public IPage<CatalogStoreVO> listForStore(CmB2bPlatformCatalog query, Page<CmB2bPlatformCatalog> page) {
        QueryWrapper<CmB2bPlatformCatalog> qw = new QueryWrapper<>();
        qw.eq("status", 1).eq("del_flag", 0).orderByAsc("sort_order");
        if (query.getProductName() != null && !query.getProductName().isEmpty()) {
            qw.like("product_name", query.getProductName());
        }
        if (query.getCategoryId() != null && !query.getCategoryId().isEmpty()) {
            qw.eq("category_id", query.getCategoryId());
        }

        IPage<CmB2bPlatformCatalog> rawPage = page(page, qw);
        return convertToStoreVO(rawPage);
    }

    /** 门店侧商品详情，追加阶梯价列表；商品下架或不存在时抛异常。 */
    @Override
    public CatalogStoreVO detailForStore(String id) {
        CmB2bPlatformCatalog catalog = getById(id);
        if (catalog == null || catalog.getStatus() != 1) {
            throw new JeecgBootException("商品不存在或已下架");
        }
        List<CmB2bPlatformCatalogTier> tiers = catalogTierMapper.selectByCatalogIds(Collections.singletonList(id));
        CatalogStoreVO vo = new CatalogStoreVO();
        BeanUtils.copyProperties(catalog, vo);
        vo.setCatalogTiers(tiers);
        return vo;
    }

    /** 管理员侧商品列表：额外返回供应商报价基准价（supplierBasePrice）和利润空间（margin = 刊价 - 供应商基础价）。 */
    @Override
    public IPage<CatalogAdminVO> listForAdmin(CmB2bPlatformCatalog query, Page<CmB2bPlatformCatalog> page) {
        QueryWrapper<CmB2bPlatformCatalog> qw = new QueryWrapper<>();
        qw.eq("del_flag", 0).orderByDesc("create_time");
        if (query.getProductName() != null && !query.getProductName().isEmpty()) {
            qw.like("product_name", query.getProductName());
        }
        if (query.getStatus() != null) {
            qw.eq("status", query.getStatus());
        }
        if (query.getCategoryId() != null && !query.getCategoryId().isEmpty()) {
            qw.eq("category_id", query.getCategoryId());
        }

        IPage<CmB2bPlatformCatalog> rawPage = page(page, qw);
        return convertToAdminVO(rawPage);
    }

    private IPage<CatalogStoreVO> convertToStoreVO(IPage<CmB2bPlatformCatalog> rawPage) {
        List<CmB2bPlatformCatalog> records = rawPage.getRecords();
        if (records.isEmpty()) {
            return rawPage.convert(c -> new CatalogStoreVO());
        }

        List<String> ids = records.stream().map(CmB2bPlatformCatalog::getId).collect(Collectors.toList());
        List<CmB2bPlatformCatalogTier> allTiers = catalogTierMapper.selectByCatalogIds(ids);
        Map<String, List<CmB2bPlatformCatalogTier>> tierMap = allTiers.stream()
                .collect(Collectors.groupingBy(CmB2bPlatformCatalogTier::getCatalogId));

        return rawPage.convert(catalog -> {
            CatalogStoreVO vo = new CatalogStoreVO();
            BeanUtils.copyProperties(catalog, vo);
            vo.setCatalogTiers(tierMap.getOrDefault(catalog.getId(), Collections.emptyList()));
            return vo;
        });
    }

    private IPage<CatalogAdminVO> convertToAdminVO(IPage<CmB2bPlatformCatalog> rawPage) {
        List<CmB2bPlatformCatalog> records = rawPage.getRecords();
        if (records.isEmpty()) {
            return rawPage.convert(c -> new CatalogAdminVO());
        }

        List<String> ids = records.stream().map(CmB2bPlatformCatalog::getId).collect(Collectors.toList());
        List<CmB2bPlatformCatalogTier> allTiers = catalogTierMapper.selectByCatalogIds(ids);
        Map<String, List<CmB2bPlatformCatalogTier>> tierMap = allTiers.stream()
                .collect(Collectors.groupingBy(CmB2bPlatformCatalogTier::getCatalogId));

        // 批量查询 preferredQuote 的供应商基础单价
        List<String> quoteIds = records.stream()
                .map(CmB2bPlatformCatalog::getPreferredQuoteId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<String, BigDecimal> quotePriceMap = new HashMap<>();
        if (!quoteIds.isEmpty()) {
            QueryWrapper<CmB2bSupplierQuote> qw = new QueryWrapper<>();
            qw.in("id", quoteIds);
            List<CmB2bSupplierQuote> quotes = supplierQuoteMapper.selectList(qw);
            quotePriceMap = quotes.stream()
                    .collect(Collectors.toMap(CmB2bSupplierQuote::getId, CmB2bSupplierQuote::getBasePrice));
        }
        final Map<String, BigDecimal> finalQuotePriceMap = quotePriceMap;

        return rawPage.convert(catalog -> {
            CatalogAdminVO vo = new CatalogAdminVO();
            BeanUtils.copyProperties(catalog, vo);
            vo.setCatalogTiers(tierMap.getOrDefault(catalog.getId(), Collections.emptyList()));
            if (catalog.getPreferredQuoteId() != null) {
                BigDecimal supplierBasePrice = finalQuotePriceMap.get(catalog.getPreferredQuoteId());
                vo.setSupplierBasePrice(supplierBasePrice);
                if (supplierBasePrice != null && catalog.getBasePrice() != null) {
                    vo.setMargin(catalog.getBasePrice().subtract(supplierBasePrice));
                }
            }
            return vo;
        });
    }

    private void saveTiers(String catalogId, List<CatalogAddVO.TierVO> tierVOs) {
        if (tierVOs == null || tierVOs.isEmpty()) {
            return;
        }
        tierVOs.forEach(t -> {
            CmB2bPlatformCatalogTier tier = new CmB2bPlatformCatalogTier();
            tier.setCatalogId(catalogId);
            tier.setMinQty(t.getMinQty());
            tier.setMaxQty(t.getMaxQty());
            tier.setUnitPrice(t.getUnitPrice());
            tier.setCreateTime(new Date());
            catalogTierMapper.insert(tier);
        });
    }
}
