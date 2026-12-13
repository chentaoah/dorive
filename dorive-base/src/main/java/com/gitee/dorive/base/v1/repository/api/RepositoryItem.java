/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.repository.api;

import com.gitee.dorive.base.v1.binder.api.BinderExecutor;
import com.gitee.dorive.base.v1.executor.api.Options;
import com.gitee.dorive.base.v1.executor.entity.qry.Example;

import java.util.List;

/**
 * 仓储项。
 * <p>
 * 描述聚合内的单个仓储节点（根仓储或子仓储），提供其所属上下文、访问路径、绑定执行器以及按条件查询的能力。
 */
public interface RepositoryItem extends RepositoryEle {

    /**
     * 获取所属仓储上下文。
     *
     * @return 仓储上下文
     */
    RepositoryContext getRepositoryContext();

    /**
     * 获取仓储名称。
     *
     * @return 名称
     */
    String getName();

    /**
     * 是否为集合类型（一对多）。
     *
     * @return 是集合返回 true
     */
    boolean isCollection();

    /**
     * 获取访问路径。
     *
     * @return 访问路径
     */
    String getAccessPath();

    /**
     * 是否为根仓储。
     *
     * @return 是根仓储返回 true
     */
    boolean isRoot();

    /**
     * 是否为聚合仓储。
     *
     * @return 是聚合仓储返回 true
     */
    boolean isAggregated();

    /**
     * 获取绑定执行器。
     *
     * @return 绑定执行器
     */
    BinderExecutor getBinderExecutor();

    /**
     * 根据条件查询实体列表。
     *
     * @param options 可选项
     * @param example 条件
     * @return 实体列表
     */
    List<Object> selectByExample(Options options, Example example);

    /**
     * 根据条件查询计数。
     *
     * @param options 可选项
     * @param example 条件
     * @return 计数
     */
    long selectCountByExample(Options options, Example example);

}
