/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.factory.api.value;

/**
 * 值反序列化器。
 * <p>
 * 将持久层或查询结果中的值转换为实体字段值。
 */
public interface ValueDeserializer {

    /**
     * 反序列化字段值。
     *
     * @param name  字段名
     * @param value 持久层的值
     * @return 实体字段值
     */
    Object deserialize(String name, Object value);

}
