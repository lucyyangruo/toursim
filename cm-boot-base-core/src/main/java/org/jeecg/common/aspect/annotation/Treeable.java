package org.jeecg.common.aspect.annotation;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@Documented
public @interface Treeable {
    String rootId() default "0";
    String parentIdField() default "parentId";
    String idField() default "id";
    String childrenField() default "children";
}