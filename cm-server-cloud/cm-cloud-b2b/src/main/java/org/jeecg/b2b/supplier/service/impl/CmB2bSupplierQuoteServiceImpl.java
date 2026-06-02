package org.jeecg.b2b.supplier.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.common.service.B2bDisplayNameService;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierProduct;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierQuote;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierQuoteTier;
import org.jeecg.b2b.supplier.mapper.CmB2bSupplierQuoteMapper;
import org.jeecg.b2b.supplier.mapper.CmB2bSupplierQuoteTierMapper;
import org.jeecg.b2b.supplier.service.ICmB2bSupplierProductService;
import org.jeecg.b2b.supplier.service.ICmB2bSupplierQuoteService;
import org.jeecg.b2b.supplier.vo.QuoteSubmitVO;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CmB2bSupplierQuoteServiceImpl extends ServiceImpl<CmB2bSupplierQuoteMapper, CmB2bSupplierQuote>
        implements ICmB2bSupplierQuoteService {

    @Autowired
    private CmB2bSupplierQuoteTierMapper quoteTierMapper;

    @Autowired
    private ICmB2bSupplierProductService productService;

    @Autowired
    private B2bDisplayNameService displayNameService;

    /**
     * 提交供应商报价单。
     * 校验商品归属该供应商、有效期合法、阶梯 minQty 严格递增且区间不重叠，保存报价及阶梯。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submit(QuoteSubmitVO vo) {
        // 校验商品属于该供应商
        CmB2bSupplierProduct product = productService.getById(vo.getProductId());
        if (product == null || !vo.getSupplierId().equals(product.getSupplierId())) {
            throw new JeecgBootException("商品不存在或不属于该供应商");
        }

        // 校验有效期
        if (!vo.getValidFrom().before(vo.getValidTo())) {
            throw new JeecgBootException("报价有效期开始时间必须早于结束时间");
        }

        // 校验阶梯连续不重叠（minQty 升序，maxQty 与下一条 minQty 衔接）
        List<QuoteSubmitVO.TierVO> tiers = vo.getTiers();
        if (tiers != null && !tiers.isEmpty()) {
            for (int i = 1; i < tiers.size(); i++) {
                QuoteSubmitVO.TierVO prev = tiers.get(i - 1);
                QuoteSubmitVO.TierVO curr = tiers.get(i);
                if (prev.getMinQty() >= curr.getMinQty()) {
                    throw new JeecgBootException("阶梯 minQty 必须严格递增");
                }
                if (prev.getMaxQty() != null && prev.getMaxQty() >= curr.getMinQty()) {
                    throw new JeecgBootException("阶梯区间存在重叠，请检查 maxQty 与 minQty 的衔接关系");
                }
            }
        }

        // 保存报价单
        CmB2bSupplierQuote quote = new CmB2bSupplierQuote();
        quote.setSupplierId(vo.getSupplierId());
        quote.setProductId(vo.getProductId());
        quote.setMinOrderQty(vo.getMinOrderQty());
        quote.setBasePrice(vo.getBasePrice());
        quote.setCurrency(vo.getCurrency() != null ? vo.getCurrency() : "CNY");
        quote.setValidFrom(vo.getValidFrom());
        quote.setValidTo(vo.getValidTo());
        quote.setLeadTimeDays(vo.getLeadTimeDays() != null ? vo.getLeadTimeDays() : 3);
        quote.setRemark(vo.getRemark());
        quote.setStatus(0);
        quote.setCreateTime(new Date());
        save(quote);

        // 批量保存阶梯
        if (tiers != null && !tiers.isEmpty()) {
            List<CmB2bSupplierQuoteTier> tierEntities = tiers.stream().map(t -> {
                CmB2bSupplierQuoteTier tier = new CmB2bSupplierQuoteTier();
                tier.setQuoteId(quote.getId());
                tier.setMinQty(t.getMinQty());
                tier.setMaxQty(t.getMaxQty());
                tier.setUnitPrice(t.getUnitPrice());
                tier.setCreateTime(new Date());
                return tier;
            }).collect(Collectors.toList());
            tierEntities.forEach(quoteTierMapper::insert);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("quoteId", quote.getId());
        result.put("status", 0);
        result.put("statusLabel", "待平台审核");
        return result;
    }

    /** 审核报价单；通过（status=1）时若存在重叠有效期的已生效报价，warn 提示但不阻断。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(String id, Integer status, String reviewRemark) {
        CmB2bSupplierQuote quote = getById(id);
        if (quote == null) {
            throw new JeecgBootException("报价单不存在");
        }
        if (quote.getStatus() != 0) {
            throw new JeecgBootException("只能审核状态为【待审核】的报价单");
        }

        quote.setStatus(status);
        quote.setReviewRemark(reviewRemark);
        quote.setUpdateTime(new Date());

        if (status == 1) {
            // 检查是否有重叠的已生效报价（提示，不阻断）
            QueryWrapper<CmB2bSupplierQuote> qw = new QueryWrapper<>();
            qw.eq("supplier_id", quote.getSupplierId())
              .eq("product_id", quote.getProductId())
              .eq("status", 1)
              .eq("del_flag", 0)
              .ne("id", id);
            long overlapCount = count(qw);
            if (overlapCount > 0) {
                log.warn("报价单[{}]审核通过，但存在{}条已生效的重叠报价，请人工确认", id, overlapCount);
            }
        }

        updateById(quote);
    }

    /** 撤回待审报价（status=0），更新为已撤回（status=3）。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdraw(String id) {
        CmB2bSupplierQuote quote = getById(id);
        if (quote == null) {
            throw new JeecgBootException("报价单不存在");
        }
        if (quote.getStatus() != 0) {
            throw new JeecgBootException("只能撤回状态为【待审核】的报价单");
        }
        quote.setStatus(3);
        quote.setUpdateTime(new Date());
        updateById(quote);
    }

    /** 平台撤回已生效报价（status=1），更新为已撤回（status=3）。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminWithdraw(String id, String reviewRemark) {
        CmB2bSupplierQuote quote = getById(id);
        if (quote == null) {
            throw new JeecgBootException("报价单不存在");
        }
        if (quote.getStatus() != 1) {
            throw new JeecgBootException("只能撤回状态为【已生效】的报价单");
        }
        quote.setStatus(3);
        quote.setReviewRemark(reviewRemark);
        quote.setUpdateTime(new Date());
        updateById(quote);
    }

    /** 查询报价列表并追加每条报价的阶梯价信息，结果以 {quote, tiers} 结构返回。 */
    @Override
    public List<Map<String, Object>> listWithTiers(String supplierId, Integer status) {
        List<CmB2bSupplierQuote> quotes = baseMapper.selectBySupplierIdWithStatus(supplierId, status);
        if (quotes.isEmpty()) {
            return Collections.emptyList();
        }
        displayNameService.enrichQuotes(quotes);

        List<String> quoteIds = quotes.stream().map(CmB2bSupplierQuote::getId).collect(Collectors.toList());
        List<CmB2bSupplierQuoteTier> allTiers = quoteTierMapper.selectByQuoteIds(quoteIds);

        Map<String, List<CmB2bSupplierQuoteTier>> tierMap = allTiers.stream()
                .collect(Collectors.groupingBy(CmB2bSupplierQuoteTier::getQuoteId));

        return quotes.stream().map(q -> {
            Map<String, Object> item = new HashMap<>();
            item.put("quote", q);
            item.put("tiers", tierMap.getOrDefault(q.getId(), Collections.emptyList()));
            return item;
        }).collect(Collectors.toList());
    }
}
