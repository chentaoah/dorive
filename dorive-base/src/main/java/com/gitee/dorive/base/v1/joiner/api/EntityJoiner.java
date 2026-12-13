/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.joiner.api;

import com.gitee.dorive.base.v1.executor.api.Context;

import java.util.List;

/**
 * 实体连接器。
 * <p>
 * 将两次查询得到的实体列表按绑定字段进行关联，并把结果回填到实体上。
 */
public interface EntityJoiner {

    /**
     * 关联并回填实体。
     *
     * @param context   执行上下文
     * @param entities1 第一组实体
     * @param entities2 第二组实体
     */
    void join(Context context, List<Object> entities1, List<Object> entities2);

}
