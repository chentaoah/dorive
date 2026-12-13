/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.executor.api;

import com.gitee.dorive.base.v1.executor.entity.op.Result;
import com.gitee.dorive.base.v1.executor.entity.op.Operation;
import com.gitee.dorive.base.v1.executor.entity.cop.Query;

/**
 * 执行器。
 * <p>
 * 对仓储执行查询、计数与操作，是仓储访问底层持久能力的统一抽象。
 */
public interface Executor {

    /**
     * 执行查询。
     *
     * @param context 执行上下文
     * @param query   查询
     * @return 查询结果
     */
    Result<Object> executeQuery(Context context, Query query);

    /**
     * 执行计数。
     *
     * @param context 执行上下文
     * @param query   查询
     * @return 计数
     */
    long executeCount(Context context, Query query);

    /**
     * 执行操作。
     *
     * @param context   执行上下文
     * @param operation 操作
     * @return 受影响的操作数
     */
    int execute(Context context, Operation operation);

}
