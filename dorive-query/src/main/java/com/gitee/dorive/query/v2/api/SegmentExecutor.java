/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.query.v2.api;

import com.gitee.dorive.base.v1.executor.api.Context;
import com.gitee.dorive.base.v1.executor.entity.op.Result;
import com.gitee.dorive.query.v2.entity.segment.SegmentInfo;

/**
 * 查询片段执行器。
 * <p>
 * 负责构建查询片段的查询列、排序与分页，并执行查询与计数。
 */
public interface SegmentExecutor {

    /**
     * 构建查询列。
     *
     * @param segmentInfo 查询片段信息
     */
    void buildSelectColumns(SegmentInfo segmentInfo);

    /**
     * 执行计数。
     *
     * @param segmentInfo 查询片段信息
     * @return 计数
     */
    long executeCount(SegmentInfo segmentInfo);

    /**
     * 构建排序与分页。
     *
     * @param segmentInfo 查询片段信息
     */
    void buildOrderByAndPage(SegmentInfo segmentInfo);

    /**
     * 执行查询。
     *
     * @param context     执行上下文
     * @param segmentInfo 查询片段信息
     * @return 查询结果
     */
    Result<Object> executeQuery(Context context, SegmentInfo segmentInfo);

}
