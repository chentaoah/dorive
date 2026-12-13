/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.mybatis.api;

import com.gitee.dorive.base.v1.executor.api.Context;
import com.gitee.dorive.base.v1.mybatis.entity.CountQuery;

import java.util.Map;

/**
 * 分组计数查询器。
 * <p>
 * 按指定字段分组并统计数量，返回分组键到计数的映射。
 */
public interface CountQuerier {

    /**
     * 查询分组计数。
     *
     * @param context    执行上下文
     * @param countQuery 计数查询
     * @return 分组键到计数的映射
     */
    Map<String, Long> selectCountMap(Context context, CountQuery countQuery);

}
