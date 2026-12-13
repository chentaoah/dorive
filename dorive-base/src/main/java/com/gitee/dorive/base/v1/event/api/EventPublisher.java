/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.event.api;

import com.gitee.dorive.base.v1.executor.api.Context;
import com.gitee.dorive.base.v1.executor.entity.eop.EntityOp;

/**
 * 实体事件发布器。
 * <p>
 * 在实体操作（插入、更新、删除）完成后发布对应事件，供外部监听与扩展。
 */
public interface EventPublisher {

    /**
     * 发布实体操作事件。
     *
     * @param entityClass 实体类型
     * @param context     执行上下文
     * @param entityOp    实体操作对象
     */
    void publishEvent(Class<?> entityClass, Context context, EntityOp entityOp);

}
