/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.factory.api.value;

/**
 * 值映射器。
 * <p>
 * 同时具备值序列化与反序列化能力，用于实体值与持久层值之间的双向转换。
 */
public interface ValueMapper extends ValueDeserializer, ValueSerializer {
}
