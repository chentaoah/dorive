/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.binder.v1.api;

import com.gitee.dorive.base.v1.definition.entity.FieldDefinition;

/**
 * 字段端点。
 * <p>
 * 抽象实体字段的访问方式，负责按字段定义读写实体上的值，供绑定器统一调用。
 */
public interface Endpoint {

    /**
     * 获取字段定义。
     *
     * @return 字段定义
     */
    FieldDefinition getFieldDefinition();

    /**
     * 获取实体上的字段值。
     *
     * @param entity 实体
     * @return 字段值
     */
    Object getValue(Object entity);

    /**
     * 设置实体上的字段值。
     *
     * @param entity 实体
     * @param value  字段值
     */
    void setValue(Object entity, Object value);

}
