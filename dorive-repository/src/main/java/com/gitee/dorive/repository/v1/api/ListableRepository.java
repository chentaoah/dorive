/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.repository.v1.api;

import com.gitee.dorive.base.v1.executor.api.Options;
import com.gitee.dorive.base.v1.repository.api.Repository;

import java.util.List;

/**
 * 列表仓储接口。
 * <p>
 * 在基础仓储能力之上，提供实体的批量插入、更新、插入或更新与删除操作。
 *
 * @param <E>  实体类型
 * @param <PK> 主键类型
 */
public interface ListableRepository<E, PK> extends Repository<E, PK> {

    /**
     * 批量插入实体。
     *
     * @param options  可选项
     * @param entities 实体列表
     * @return 操作数
     */
    int insertList(Options options, List<E> entities);

    /**
     * 批量更新实体。
     *
     * @param options  可选项
     * @param entities 实体列表
     * @return 操作数
     */
    int updateList(Options options, List<E> entities);

    /**
     * 批量插入或更新实体。
     *
     * @param options  可选项
     * @param entities 实体列表
     * @return 操作数
     */
    int insertOrUpdateList(Options options, List<E> entities);

    /**
     * 批量删除实体。
     *
     * @param options  可选项
     * @param entities 实体列表
     * @return 操作数
     */
    int deleteList(Options options, List<E> entities);

}
