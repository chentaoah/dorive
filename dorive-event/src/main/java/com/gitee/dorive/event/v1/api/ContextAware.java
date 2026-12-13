/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.event.v1.api;

import com.gitee.dorive.base.v1.executor.api.Context;

/**
 * 上下文感知。
 * <p>
 * 由事件对象实现，用于在事件发布时接收本次操作的执行上下文。
 */
public interface ContextAware {

    /**
     * 设置执行上下文。
     *
     * @param context 执行上下文
     */
    void setContext(Context context);

}
