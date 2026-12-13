/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.binder.api;

import com.gitee.dorive.base.v1.executor.api.Context;
import com.gitee.dorive.base.v1.executor.entity.qry.Example;

import java.util.List;

/**
 * 查询条件构建器。
 * <p>
 * 根据实体列表，按绑定字段的取值构造子仓储查询所需的条件。
 */
public interface ExampleBuilder {

    /**
     * 根据实体列表构造查询条件。
     *
     * @param context  执行上下文
     * @param entities 实体列表
     * @return 查询条件
     */
    Example newExample(Context context, List<Object> entities);

}
