/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.mybatis.api;

/**
 * SQL 格式化器。
 * <p>
 * 提供 LIKE 值拼接与 SQL 参数格式化等辅助能力，供构造原生 SQL 时使用。
 */
public interface SqlFormat {

    /**
     * 将值包装为 LIKE 匹配值（自动补充通配符）。
     *
     * @param value 原始值
     * @return 可用于 LIKE 的值
     */
    Object concatLike(Object value);

    /**
     * 格式化 SQL 参数。
     *
     * @param obj 参数对象
     * @return 格式化后的 SQL 片段
     */
    String sqlParam(Object obj);

}
