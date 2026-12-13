/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.factory.api.name;

/**
 * 名称序列化器。
 * <p>
 * 将实体字段名转换为持久层列名或别名。
 */
public interface NameSerializer {

    /**
     * 序列化字段名。
     *
     * @param name 字段名
     * @return 列名或别名
     */
    String serialize(String name);

}
