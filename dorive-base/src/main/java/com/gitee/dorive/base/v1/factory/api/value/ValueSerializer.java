/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.factory.api.value;

/**
 * 值序列化器。
 * <p>
 * 将实体字段值转换为持久层或查询所需的值（例如 Java 类型到数据库类型）。
 */
public interface ValueSerializer {

    /**
     * 序列化字段值。
     *
     * @param name  字段名
     * @param value 原始值
     * @return 序列化后的值
     */
    Object serialize(String name, Object value);

}
