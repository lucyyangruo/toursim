package org.jeecg.b2b.supplier;

import org.jeecg.b2b.supplier.controller.CmB2bSupplierQuoteController;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CmB2bSupplierQuoteListContractTest {

    @Test
    void quoteListAllowsAdminToOmitSupplierId() throws Exception {
        Method listMethod = CmB2bSupplierQuoteController.class.getMethod("list", String.class, Integer.class);
        RequestParam supplierIdParam = findRequestParam(listMethod.getParameterAnnotations()[0]);

        assertFalse(supplierIdParam.required());
    }

    @Test
    void quoteListOnlyFiltersBySupplierIdWhenProvided() throws Exception {
        InputStream stream = getClass().getClassLoader()
                .getResourceAsStream("mapper/supplier/CmB2bSupplierQuoteMapper.xml");
        String mapperXml = new String(stream.readAllBytes(), StandardCharsets.UTF_8);

        assertTrue(mapperXml.contains("<if test=\"supplierId != null and supplierId != ''\">"));
        assertTrue(mapperXml.contains("AND supplier_id = #{supplierId}"));
    }

    private RequestParam findRequestParam(Annotation[] annotations) {
        for (Annotation annotation : annotations) {
            if (annotation instanceof RequestParam) {
                return (RequestParam) annotation;
            }
        }
        throw new AssertionError("supplierId parameter should be annotated with @RequestParam");
    }
}
