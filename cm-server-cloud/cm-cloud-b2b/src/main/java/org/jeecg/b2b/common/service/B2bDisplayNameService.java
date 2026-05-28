package org.jeecg.b2b.common.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveOrderItem;
import org.jeecg.b2b.collective.entity.CmB2bDelivery;
import org.jeecg.b2b.collective.mapper.CmB2bCollectiveOrderItemMapper;
import org.jeecg.b2b.settlement.entity.CmB2bProfitRecord;
import org.jeecg.b2b.settlement.entity.CmB2bStoreSettlement;
import org.jeecg.b2b.settlement.entity.CmB2bSupplierSettlement;
import org.jeecg.b2b.stock.entity.CmB2bStockLog;
import org.jeecg.b2b.stock.entity.CmB2bSupplierStock;
import org.jeecg.b2b.supplier.entity.CmB2bSupplier;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierProduct;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierQuote;
import org.jeecg.b2b.supplier.mapper.CmB2bSupplierMapper;
import org.jeecg.b2b.supplier.mapper.CmB2bSupplierProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class B2bDisplayNameService {

    @Autowired
    private CmB2bSupplierMapper supplierMapper;

    @Autowired
    private CmB2bSupplierProductMapper supplierProductMapper;

    @Autowired
    private CmB2bCollectiveOrderItemMapper collectiveOrderItemMapper;

    public void enrichQuoteItems(List<Map<String, Object>> quoteItems) {
        if (quoteItems == null || quoteItems.isEmpty()) {
            return;
        }
        List<CmB2bSupplierQuote> quotes = quoteItems.stream()
                .map(item -> item.get("quote"))
                .filter(CmB2bSupplierQuote.class::isInstance)
                .map(CmB2bSupplierQuote.class::cast)
                .collect(Collectors.toList());
        enrichQuotes(quotes);
    }

    public void enrichQuotes(Collection<CmB2bSupplierQuote> quotes) {
        if (quotes == null || quotes.isEmpty()) {
            return;
        }
        Map<String, String> supplierNames = supplierNames(quotes.stream()
                .map(CmB2bSupplierQuote::getSupplierId).collect(Collectors.toSet()));
        Map<String, String> productNames = productNames(quotes.stream()
                .map(CmB2bSupplierQuote::getProductId).collect(Collectors.toSet()));
        quotes.forEach(q -> {
            q.setSupplierName(supplierNames.get(q.getSupplierId()));
            q.setProductName(productNames.get(q.getProductId()));
        });
    }

    public void enrichSupplierStockPage(IPage<CmB2bSupplierStock> page) {
        if (page == null) {
            return;
        }
        List<CmB2bSupplierStock> records = page.getRecords();
        Map<String, String> supplierNames = supplierNames(records.stream()
                .map(CmB2bSupplierStock::getSupplierId).collect(Collectors.toSet()));
        Map<String, String> productNames = productNames(records.stream()
                .map(CmB2bSupplierStock::getProductId).collect(Collectors.toSet()));
        records.forEach(s -> {
            s.setSupplierName(supplierNames.get(s.getSupplierId()));
            s.setProductName(productNames.get(s.getProductId()));
        });
    }

    public void enrichStockLogPage(IPage<CmB2bStockLog> page) {
        if (page == null) {
            return;
        }
        List<CmB2bStockLog> records = page.getRecords();
        Map<String, String> supplierNames = supplierNames(records.stream()
                .map(CmB2bStockLog::getSupplierId).collect(Collectors.toSet()));
        Map<String, String> productNames = productNames(records.stream()
                .map(CmB2bStockLog::getProductId).collect(Collectors.toSet()));
        records.forEach(l -> {
            l.setSupplierName(supplierNames.get(l.getSupplierId()));
            l.setProductName(productNames.get(l.getProductId()));
        });
    }

    public void enrichDeliveries(Collection<CmB2bDelivery> deliveries) {
        if (deliveries == null || deliveries.isEmpty()) {
            return;
        }
        Map<String, String> supplierNames = supplierNames(deliveries.stream()
                .map(CmB2bDelivery::getSupplierId).collect(Collectors.toSet()));
        Map<String, CmB2bCollectiveOrderItem> itemMap = collectiveItemMap(deliveries.stream()
                .map(CmB2bDelivery::getCollectiveItemId).collect(Collectors.toSet()));
        deliveries.forEach(d -> {
            d.setSupplierName(supplierNames.get(d.getSupplierId()));
            CmB2bCollectiveOrderItem item = itemMap.get(d.getCollectiveItemId());
            if (item != null) {
                d.setProductName(item.getProductName());
            }
        });
    }

    public void enrichSupplierSettlementPage(IPage<CmB2bSupplierSettlement> page) {
        if (page == null) {
            return;
        }
        List<CmB2bSupplierSettlement> records = page.getRecords();
        Map<String, String> supplierNames = supplierNames(records.stream()
                .map(CmB2bSupplierSettlement::getSupplierId).collect(Collectors.toSet()));
        Map<String, List<CmB2bCollectiveOrderItem>> orderItems = collectiveItemsByOrderId(records.stream()
                .map(CmB2bSupplierSettlement::getCollectiveOrderId).collect(Collectors.toSet()));
        records.forEach(s -> {
            s.setSupplierName(supplierNames.get(s.getSupplierId()));
            s.setProductName(joinNames(orderItems.get(s.getCollectiveOrderId()),
                    CmB2bCollectiveOrderItem::getProductName));
        });
    }

    public void enrichStoreSettlementPage(IPage<CmB2bStoreSettlement> page) {
        if (page == null) {
            return;
        }
        List<CmB2bStoreSettlement> records = page.getRecords();
        Map<String, List<CmB2bCollectiveOrderItem>> orderItems = collectiveItemsByOrderId(records.stream()
                .map(CmB2bStoreSettlement::getCollectiveOrderId).collect(Collectors.toSet()));
        Set<String> supplierIds = orderItems.values().stream()
                .flatMap(Collection::stream)
                .map(CmB2bCollectiveOrderItem::getSupplierId)
                .collect(Collectors.toSet());
        Map<String, String> supplierNames = supplierNames(supplierIds);
        records.forEach(s -> {
            List<CmB2bCollectiveOrderItem> items = orderItems.get(s.getCollectiveOrderId());
            s.setProductName(joinNames(items, CmB2bCollectiveOrderItem::getProductName));
            s.setSupplierName(joinNames(items, item -> supplierNames.get(item.getSupplierId())));
        });
    }

    public void enrichProfitRecordPage(IPage<CmB2bProfitRecord> page) {
        if (page == null) {
            return;
        }
        List<CmB2bProfitRecord> records = page.getRecords();
        Map<String, List<CmB2bCollectiveOrderItem>> orderItems = collectiveItemsByOrderId(records.stream()
                .map(CmB2bProfitRecord::getCollectiveOrderId).collect(Collectors.toSet()));
        Set<String> supplierIds = orderItems.values().stream()
                .flatMap(Collection::stream)
                .map(CmB2bCollectiveOrderItem::getSupplierId)
                .collect(Collectors.toSet());
        Map<String, String> supplierNames = supplierNames(supplierIds);
        records.forEach(r -> {
            List<CmB2bCollectiveOrderItem> items = orderItems.get(r.getCollectiveOrderId());
            r.setProductName(joinNames(items, CmB2bCollectiveOrderItem::getProductName));
            r.setSupplierName(joinNames(items, item -> supplierNames.get(item.getSupplierId())));
        });
    }

    private Map<String, String> supplierNames(Collection<String> ids) {
        List<String> cleanIds = cleanIds(ids);
        if (cleanIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return supplierMapper.selectBatchIds(cleanIds).stream()
                .collect(Collectors.toMap(CmB2bSupplier::getId, CmB2bSupplier::getSupplierName, (a, b) -> a));
    }

    private Map<String, String> productNames(Collection<String> ids) {
        List<String> cleanIds = cleanIds(ids);
        if (cleanIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return supplierProductMapper.selectBatchIds(cleanIds).stream()
                .collect(Collectors.toMap(CmB2bSupplierProduct::getId, CmB2bSupplierProduct::getProductName, (a, b) -> a));
    }

    private Map<String, CmB2bCollectiveOrderItem> collectiveItemMap(Collection<String> ids) {
        List<String> cleanIds = cleanIds(ids);
        if (cleanIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return collectiveOrderItemMapper.selectBatchIds(cleanIds).stream()
                .collect(Collectors.toMap(CmB2bCollectiveOrderItem::getId, Function.identity(), (a, b) -> a));
    }

    private Map<String, List<CmB2bCollectiveOrderItem>> collectiveItemsByOrderId(Collection<String> orderIds) {
        List<String> cleanIds = cleanIds(orderIds);
        if (cleanIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return collectiveOrderItemMapper.selectByCollectiveOrderIds(cleanIds).stream()
                .collect(Collectors.groupingBy(CmB2bCollectiveOrderItem::getCollectiveOrderId));
    }

    private List<String> cleanIds(Collection<String> ids) {
        if (ids == null) {
            return Collections.emptyList();
        }
        return ids.stream()
                .filter(Objects::nonNull)
                .filter(id -> !id.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }

    private String joinNames(List<CmB2bCollectiveOrderItem> items, Function<CmB2bCollectiveOrderItem, String> mapper) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        LinkedHashSet<String> names = items.stream()
                .map(mapper)
                .filter(Objects::nonNull)
                .filter(name -> !name.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return names.isEmpty() ? null : String.join(",", new ArrayList<>(names));
    }
}
