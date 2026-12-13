/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.factory.api.name;

/**
 * 名称反序列化器。
 * <p>
 * 将持久层列名或别名还原为实体字段名。
 */
public interface NameDeserializer {

    /**
     * 反序列化字段名。
     *
     * @param name 列名或别名
     * @return 实体字段名
     */
    String deserialize(String name);

}
