/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.joiner.v1.api;

import com.gitee.dorive.base.v1.executor.api.Context;

/**
 * 键生成器。
 * <p>
 * 根据实体生成用于关联匹配的键。
 */
public interface KeyGenerator {

    /**
     * 生成实体键。
     *
     * @param context 执行上下文
     * @param entity  实体
     * @return 键
     */
    String generate(Context context, Object entity);

}
