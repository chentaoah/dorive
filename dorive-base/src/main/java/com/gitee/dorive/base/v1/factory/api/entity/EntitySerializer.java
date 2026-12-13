/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.factory.api.entity;

import com.gitee.dorive.base.v1.executor.api.Context;

/**
 * 实体序列化器。
 * <p>
 * 将实体对象转换为持久层可接受的形式。
 */
public interface EntitySerializer {

    /**
     * 序列化实体。
     *
     * @param context 执行上下文
     * @param object  实体对象
     * @return 序列化结果
     */
    Object serialize(Context context, Object object);

}
