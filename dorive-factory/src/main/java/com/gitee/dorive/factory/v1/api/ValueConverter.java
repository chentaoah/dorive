/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.factory.v1.api;

/**
 * 值转换器。
 * <p>
 * 负责单个值在实体表示与持久层表示之间的双向转换。
 */
public interface ValueConverter {

    /**
     * 反序列化：持久层值转换为实体值。
     *
     * @param value 持久层值
     * @return 实体值
     */
    Object deserialize(Object value);

    /**
     * 序列化：实体值转换为持久层值。
     *
     * @param value 实体值
     * @return 持久层值
     */
    Object serialize(Object value);

}
