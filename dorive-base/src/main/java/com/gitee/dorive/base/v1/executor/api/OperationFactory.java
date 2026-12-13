/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.executor.api;

import com.gitee.dorive.base.v1.executor.entity.cop.Query;
import com.gitee.dorive.base.v1.executor.entity.op.Operation;
import com.gitee.dorive.base.v1.executor.entity.qry.Example;

import java.util.List;

/**
 * 操作工厂。
 * <p>
 * 根据主键、条件或实体列表构建查询与各类实体操作对象。
 */
public interface OperationFactory {

    /**
     * 根据主键构建查询。
     *
     * @param primaryKey 主键
     * @return 查询
     */
    Query buildQueryByPK(Object primaryKey);

    /**
     * 根据条件构建查询。
     *
     * @param example 条件
     * @return 查询
     */
    Query buildQueryByExample(Example example);

    /**
     * 构建插入操作。
     *
     * @param entities 实体列表
     * @return 操作
     */
    Operation buildInsert(List<?> entities);

    /**
     * 构建更新操作。
     *
     * @param entities 实体列表
     * @return 操作
     */
    Operation buildUpdate(List<?> entities);

    /**
     * 根据条件构建更新操作。
     *
     * @param entity  实体
     * @param example 条件
     * @return 操作
     */
    Operation buildUpdateByExample(Object entity, Example example);

    /**
     * 构建插入或更新操作。
     *
     * @param entities 实体列表
     * @return 操作
     */
    Operation buildInsertOrUpdate(List<?> entities);

    /**
     * 构建删除操作。
     *
     * @param entities 实体列表
     * @return 操作
     */
    Operation buildDelete(List<?> entities);

    /**
     * 根据条件构建删除操作。
     *
     * @param example 条件
     * @return 操作
     */
    Operation buildDeleteByExample(Example example);

}
