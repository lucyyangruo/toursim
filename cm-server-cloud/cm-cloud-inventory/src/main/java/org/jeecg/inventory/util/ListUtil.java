package org.jeecg.inventory.util;

import org.springframework.beans.BeanUtils;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * 实体类List转换工具类（基于Spring的BeanUtils实现字段复制）
 */
public class ListUtil {

    /**
     * 将源List转换为目标类型List（默认使用无参构造器创建目标对象）
     * @param sourceList 源对象List
     * @param targetClass 目标对象的Class
     * @param <S> 源对象类型
     * @param <T> 目标对象类型
     * @return 转换后的目标List
     */
    public static <S, T> List<T> convert(List<S> sourceList, Class<T> targetClass) {
        if (sourceList == null || sourceList.isEmpty()) {
            return new ArrayList<>(0); // 返回空集合而非null，避免NPE
        }

        List<T> targetList = new ArrayList<>(sourceList.size());
        for (S source : sourceList) {
            T target = createTargetInstance(targetClass);
            if (target != null) {
                BeanUtils.copyProperties(source, target); // 复制相同字段的值
                targetList.add(target);
            }
        }
        return targetList;
    }

    /**
     * 带自定义转换逻辑的List转换（适用于需要特殊处理的字段）
     * @param sourceList 源对象List
     * @param mapper 自定义转换函数（将单个源对象转换为目标对象）
     * @param <S> 源对象类型
     * @param <T> 目标对象类型
     * @return 转换后的目标List
     */
    public static <S, T> List<T> convert(List<S> sourceList, Function<S, T> mapper) {
        if (sourceList == null || sourceList.isEmpty()) {
            return new ArrayList<>(0);
        }

        List<T> targetList = new ArrayList<>(sourceList.size());
        for (S source : sourceList) {
            targetList.add(mapper.apply(source)); // 应用自定义转换逻辑
        }
        return targetList;
    }

    /**
     * 创建目标对象实例（通过无参构造器）
     */
    private static <T> T createTargetInstance(Class<T> targetClass) {
        try {
            return targetClass.getDeclaredConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException("创建目标对象实例失败：" + targetClass.getName(), e);
        }
    }
}