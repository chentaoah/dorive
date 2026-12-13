/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.executor.api;

import java.util.List;

/**
 * 实体处理器。
 * <p>
 * 对实体列表进行加工处理，例如查询结果的值过滤、合并等。
 */
public interface EntityHandler {

    /**
     * 处理实体列表。
     *
     * @param context  执行上下文
     * @param entities 实体列表
     * @return 处理数量
     */
    long handle(Context context, List<Object> entities);

}
