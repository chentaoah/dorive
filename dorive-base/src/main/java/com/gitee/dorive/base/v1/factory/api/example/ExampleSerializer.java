/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.factory.api.example;

import com.gitee.dorive.base.v1.executor.api.Context;
import com.gitee.dorive.base.v1.executor.entity.qry.Criterion;
import com.gitee.dorive.base.v1.executor.entity.qry.Example;

import java.util.List;

/**
 * 查询条件序列化器。
 * <p>
 * 将查询条件中的实体字段名与字段值转换为持久层可用的列名与值，覆盖查询列、条件、排序等。
 */
public interface ExampleSerializer {

    /**
     * 序列化查询条件对象。
     *
     * @param context 执行上下文
     * @param example 查询条件
     */
    void serialize(Context context, Example example);

    /**
     * 序列化条件列表。
     *
     * @param context  执行上下文
     * @param criteria 条件列表
     */
    void serialize(Context context, List<Criterion> criteria);

}
