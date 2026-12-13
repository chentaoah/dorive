/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.factory.api.entity;

import com.gitee.dorive.base.v1.executor.api.Context;

/**
 * 实体反序列化器。
 * <p>
 * 将持久层数据转换为实体对象。
 */
public interface EntityDeserializer {

    /**
     * 反序列化实体。
     *
     * @param context 执行上下文
     * @param object  持久层数据
     * @return 实体对象
     */
    Object deserialize(Context context, Object object);

}
