package org.jeecg.b2b.supplier;

import org.jeecg.b2b.supplier.controller.CmB2bSupplierQuoteController;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
                .getResourceAsStream("org/jeecg/modules/b2b/xml/CmB2bSupplierQuoteMapper.xml");
        assertNotNull(stream, "CmB2bSupplierQuoteMapper.xml should exist in classpath");
        String mapperXml = readUtf8(stream);

        assertTrue(mapperXml.contains("<if test=\"supplierId != null and supplierId != ''\">"));
        assertTrue(mapperXml.contains("AND supplier_id = #{supplierId}"));
    }

    private String readUtf8(InputStream stream) throws Exception {
        try (InputStream input = stream; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = input.read(buffer)) != -1) {
                output.write(buffer, 0, len);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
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
