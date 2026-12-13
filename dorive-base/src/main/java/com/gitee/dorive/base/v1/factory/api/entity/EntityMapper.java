/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.factory.api.entity;

import com.gitee.dorive.base.v1.factory.api.name.NameMapper;
import com.gitee.dorive.base.v1.factory.api.value.ValueMapper;

import java.util.List;
import java.util.Set;

/**
 * 实体映射器。
 * <p>
 * 组合名称映射与值映射能力，并支持批量字段名的序列化，供实体与持久层之间转换使用。
 */
public interface EntityMapper extends NameMapper, ValueMapper {

    /**
     * 批量序列化字段名。
     *
     * @param names 字段名列表
     * @return 列名或别名列表
     */
    List<String> serialize(List<String> names);

    /**
     * 批量序列化字段名。
     *
     * @param names 字段名集合
     * @return 列名或别名集合
     */
    Set<String> serialize(Set<String> names);

}
