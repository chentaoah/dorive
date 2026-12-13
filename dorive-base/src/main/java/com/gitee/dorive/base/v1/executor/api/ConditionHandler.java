/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.executor.api;

import com.gitee.dorive.base.v1.executor.entity.cop.Condition;

/**
 * 条件操作处理器。
 * <p>
 * 处理按条件批量更新或删除的请求，并在聚合内各仓储上执行相应操作。
 */
public interface ConditionHandler {

    /**
     * 处理条件操作。
     *
     * @param context   执行上下文
     * @param condition 条件操作
     * @return 受影响的操作数
     */
    long handle(Context context, Condition condition);

}
