/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.definition.api;

import com.gitee.dorive.base.v1.definition.entity.EntityElement;

import java.util.List;

/**
 * 实体类型解析器。
 * <p>
 * 将实体类型解析为聚合内的实体元素列表，描述实体在聚合中的结构与访问路径。
 */
public interface EntityTypeResolver {

    /**
     * 解析实体类型。
     *
     * @param entityType 实体类型
     * @return 实体元素列表
     */
    List<EntityElement> resolve(Class<?> entityType);

}
