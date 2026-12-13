/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.mybatis.api;

import java.util.List;
import java.util.Map;

/**
 * SQL 执行器。
 * <p>
 * 直接执行原生 SQL，用于计数查询等无法通过映射方法完成的场景。
 */
public interface SqlRunner {

    /**
     * 执行计数 SQL。
     *
     * @param sql  SQL 语句
     * @param args 参数
     * @return 计数结果
     */
    long selectCount(String sql, Object... args);

    /**
     * 执行查询 SQL。
     *
     * @param sql  SQL 语句
     * @param args 参数
     * @return 结果行列表，每行以列名到值的映射表示
     */
    List<Map<String, Object>> selectList(String sql, Object... args);

}
