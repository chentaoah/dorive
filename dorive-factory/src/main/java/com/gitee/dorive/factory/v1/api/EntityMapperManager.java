/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.factory.v1.api;

import com.gitee.dorive.base.v1.factory.api.entity.EntityMapper;

import java.lang.reflect.Type;

/**
 * 实体映射管理器。
 * <p>
 * 管理数据库与 POJO 两套实体映射器，并提供值对象类型的判定能力。
 */
public interface EntityMapperManager {

    /**
     * 获取数据库实体映射器。
     *
     * @return 实体映射器
     */
    EntityMapper getDatabaseEntityMapper();

    /**
     * 获取 POJO 实体映射器。
     *
     * @return 实体映射器
     */
    EntityMapper getPojoEntityMapper();

    /**
     * 是否包含值对象字段。
     *
     * @return 包含返回 true
     */
    boolean containValueObj();

    /**
     * 判断类型是否为值对象类型。
     *
     * @param type 类型
     * @return 是值对象返回 true
     */
    boolean isValueObjType(Type type);

    /**
     * 是否包含需要匹配的值对象字段。
     *
     * @return 包含返回 true
     */
    boolean containMatchedValueObj();

}
