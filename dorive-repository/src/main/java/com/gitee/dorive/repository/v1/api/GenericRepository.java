/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.repository.v1.api;

import com.gitee.dorive.base.v1.executor.entity.qry.Example;

import java.util.List;

/**
 * 通用仓储接口。
 * <p>
 * 在列表仓储能力之上，提供基于条件的查询、计数、存在性判断以及保存与删除等常用操作。
 *
 * @param <E>  实体类型
 * @param <PK> 主键类型
 */
public interface GenericRepository<E, PK> extends ListableRepository<E, PK> {

    /**
     * 根据主键查询实体。
     *
     * @param id 主键
     * @return 实体
     */
    E findOneById(PK id);

    /**
     * 根据条件查询单个实体。
     *
     * @param example 条件
     * @return 实体
     */
    E findOne(Example example);

    /**
     * 根据条件查询实体列表。
     *
     * @param example 条件
     * @return 实体列表
     */
    List<E> find(Example example);

    /**
     * 查询全部实体。
     *
     * @return 实体列表
     */
    List<E> findAll();

    /**
     * 根据条件计数。
     *
     * @param example 条件
     * @return 计数
     */
    long count(Example example);

    /**
     * 判断是否存在满足条件的实体。
     *
     * @param example 条件
     * @return 存在返回 true
     */
    boolean exist(Example example);

    /**
     * 保存单个实体（插入或更新）。
     *
     * @param entity 实体
     * @return 成功返回 true
     */
    boolean save(E entity);

    /**
     * 批量保存实体（插入或更新）。
     *
     * @param entities 实体列表
     * @return 成功返回 true
     */
    boolean save(List<E> entities);

    /**
     * 根据主键删除实体。
     *
     * @param id 主键
     * @return 成功返回 true
     */
    boolean deleteById(PK id);

    /**
     * 删除单个实体。
     *
     * @param entity 实体
     * @return 成功返回 true
     */
    boolean delete(E entity);

    /**
     * 批量删除实体。
     *
     * @param entities 实体列表
     * @return 成功返回 true
     */
    boolean delete(List<E> entities);

}
