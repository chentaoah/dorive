/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.executor.api;

import com.gitee.dorive.base.v1.executor.entity.eop.EntityOp;

/**
 * 实体操作处理器。
 * <p>
 * 处理实体的插入、更新、删除等实体操作。
 */
public interface EntityOpHandler {

    /**
     * 处理实体操作。
     *
     * @param context  执行上下文
     * @param entityOp 实体操作
     * @return 受影响的操作数
     */
    long handle(Context context, EntityOp entityOp);

}
