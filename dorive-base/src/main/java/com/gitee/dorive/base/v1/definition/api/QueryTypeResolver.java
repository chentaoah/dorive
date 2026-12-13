/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.definition.api;

import com.gitee.dorive.base.v1.definition.entity.QueryDefinition;

/**
 * 查询类型解析器。
 * <p>
 * 将查询接口或查询类型解析为查询定义，供查询执行使用。
 */
public interface QueryTypeResolver {

    /**
     * 解析查询类型。
     *
     * @param queryType 查询类型
     * @return 查询定义
     */
    QueryDefinition resolve(Class<?> queryType);

}
