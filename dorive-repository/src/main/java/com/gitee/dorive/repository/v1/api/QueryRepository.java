/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.repository.v1.api;

import com.gitee.dorive.base.v1.executor.api.Options;
import com.gitee.dorive.base.v1.executor.entity.qry.Page;

import java.util.List;

/**
 * 查询仓储接口。
 * <p>
 * 按查询对象执行列表查询、分页查询与计数查询。
 *
 * @param <E>  实体类型
 * @param <PK> 主键类型
 */
public interface QueryRepository<E, PK> {

    /**
     * 按查询对象查询实体列表。
     *
     * @param options 可选项
     * @param query   查询对象
     * @return 实体列表
     */
    List<E> selectByQuery(Options options, Object query);

    /**
     * 按查询对象分页查询。
     *
     * @param options 可选项
     * @param query   查询对象
     * @return 分页结果
     */
    Page<E> selectPageByQuery(Options options, Object query);

    /**
     * 按查询对象查询计数。
     *
     * @param options 可选项
     * @param query   查询对象
     * @return 计数
     */
    long selectCountByQuery(Options options, Object query);

}
