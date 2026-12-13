/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.repository.v1.api;

import com.gitee.dorive.base.v1.executor.api.Options;

/**
 * 单个对象的引用操作接口。
 * <p>
 * 针对已绑定的单个对象执行查询、插入或更新与删除操作。
 */
public interface RefObj {

    /**
     * 查询并回填对象。
     *
     * @param options 可选项
     * @return 处理数量
     */
    long select(Options options);

    /**
     * 插入或更新对象。
     *
     * @param options 可选项
     * @return 操作数
     */
    int insertOrUpdate(Options options);

    /**
     * 删除对象。
     *
     * @param options 可选项
     * @return 操作数
     */
    int delete(Options options);

}
