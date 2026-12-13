/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.query.v2.api;

import com.gitee.dorive.base.v1.executor.api.Context;

/**
 * 查询解析器。
 * <p>
 * 将查询对象解析为查询片段信息，供后续构建并执行查询。
 */
public interface QueryResolver {

    /**
     * 解析查询对象。
     *
     * @param context 执行上下文
     * @param query   查询对象
     * @return 解析结果（通常为查询片段信息）
     */
    Object resolve(Context context, Object query);

}
