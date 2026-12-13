/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.binder.api;

import com.gitee.dorive.base.v1.executor.api.Context;

/**
 * 值处理器。
 * <p>
 * 在绑定值参与查询（input）或回写实体（output）时对值进行加工，例如按 SpEL 表达式求值。
 */
public interface Processor {

    /**
     * 加工输入值（参与查询前）。
     *
     * @param context 执行上下文
     * @param value   原始值
     * @return 加工后的值
     */
    Object input(Context context, Object value);

    /**
     * 加工输出值（回写实体前）。
     *
     * @param context 执行上下文
     * @param value   原始值
     * @return 加工后的值
     */
    Object output(Context context, Object value);

}
