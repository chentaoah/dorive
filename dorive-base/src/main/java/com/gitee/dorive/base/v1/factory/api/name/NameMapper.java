/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.factory.api.name;

/**
 * 名称映射器。
 * <p>
 * 同时具备名称序列化与反序列化能力，用于实体字段名与持久层列名之间的双向转换。
 */
public interface NameMapper extends NameDeserializer, NameSerializer {
}
