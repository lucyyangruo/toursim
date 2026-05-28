package org.jeecg.b2b.common;

import com.baomidou.mybatisplus.annotation.TableField;
import org.jeecg.b2b.collective.entity.CmB2bDelivery;
import org.jeecg.b2b.settlement.entity.CmB2bProfitRecord;
import org.jeecg.b2b.settlement.entity.CmB2bStoreSettlement;
import org.jeecg.b2b.settlement.entity.CmB2bSupplierSettlement;
import org.jeecg.b2b.stock.entity.CmB2bStockLog;
import org.jeecg.b2b.stock.entity.CmB2bSupplierStock;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierQuote;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;

class B2bDisplayNameContractTest {

    @Test
    void platformAndSupplierSideResponsesExposeDisplayNamesAsNonTableFields() throws Exception {
        assertDisplayFields(CmB2bSupplierQuote.class);
        assertDisplayFields(CmB2bSupplierStock.class);
        assertDisplayFields(CmB2bStockLog.class);
        assertDisplayFields(CmB2bDelivery.class);
        assertDisplayFields(CmB2bStoreSettlement.class);
        assertDisplayFields(CmB2bSupplierSettlement.class);
        assertDisplayFields(CmB2bProfitRecord.class);
    }

    private void assertDisplayFields(Class<?> type) throws Exception {
        assertNonTableField(type, "supplierName");
        assertNonTableField(type, "productName");
    }

    private void assertNonTableField(Class<?> type, String fieldName) throws Exception {
        Field field = type.getDeclaredField(fieldName);
        TableField tableField = field.getAnnotation(TableField.class);
        assertFalse(tableField.exist(), type.getSimpleName() + "." + fieldName + " must not map to a DB column");
    }
}
