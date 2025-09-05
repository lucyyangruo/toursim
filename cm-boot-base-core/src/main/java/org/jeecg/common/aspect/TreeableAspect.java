package org.jeecg.common.aspect;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.jeecg.common.aspect.annotation.Treeable;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

@Aspect
@Component
public class TreeableAspect {

    @Around("@annotation(treeable)")
    public Object buildTree(ProceedingJoinPoint joinPoint, Treeable treeable) throws Throwable {
        Object result = joinPoint.proceed();
        // 检查返回值是否为List
        if (!(result instanceof List)) {
            throw new IllegalArgumentException("The method annotated with @Treeable must return a List");
        }
        List<?> allItems = (List<?>) result;
        String rootId = treeable.rootId();
        String parentIdField = treeable.parentIdField();
        String idField = treeable.idField();
        String childrenField = treeable.childrenField();
        //构建树形结构
        return buildTree(allItems, rootId, parentIdField, idField, childrenField);
    }

    public static <T> List<JSONObject> buildTree(List<T> allItems, String rootId, String parentIdField, String idField, String childrenField) {
        Map<String, JSONObject> itemMap = allItems.stream()
                .map(item -> JSON.parseObject(JSON.toJSONString(item)))
                .collect(Collectors.toMap(item -> item.getString(idField), item -> item));

        Map<String, List<JSONObject>> childMap = new HashMap<>();
        for (JSONObject item : itemMap.values()) {
            String parentId = item.getString(parentIdField);
            if (parentId == null) {
                parentId = "";
            }
            childMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(item);
        }

        List<JSONObject> rootItems = childMap.getOrDefault(rootId, Collections.emptyList());
        return rootItems.stream().map(item -> buildSubTree(item, childMap, childrenField,idField)).collect(Collectors.toList());
    }

    private static JSONObject buildSubTree(JSONObject currentItem, Map<String, List<JSONObject>> childMap, String childrenField,String idField) {
        List<JSONObject> children = childMap.getOrDefault(currentItem.getString(idField), Collections.emptyList());
        currentItem.put(childrenField, children.stream().map(child -> buildSubTree(child, childMap, childrenField,idField)).collect(Collectors.toList()));
        return currentItem;
    }

}
