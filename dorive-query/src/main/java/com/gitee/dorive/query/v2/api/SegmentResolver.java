/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.query.v2.api;

import com.gitee.dorive.base.v1.executor.entity.qry.Example;
import com.gitee.dorive.base.v1.repository.api.RepositoryContext;
import com.gitee.dorive.query.v2.entity.segment.JoinInfo;

import java.util.List;
import java.util.Map;

/**
 * 查询片段解析器。
 * <p>
 * 依据仓储别名、连接信息与各仓储的查询条件解析出可执行的查询片段。
 */
public interface SegmentResolver {

    /**
     * 解析查询片段。
     *
     * @param repositoryAliasMap     仓储上下文到别名的映射
     * @param joinInfos              连接信息列表
     * @param repositoryExampleMap   仓储上下文到查询条件的映射
     * @param repositoryContext      当前仓储上下文
     * @param example                查询条件
     * @return 查询片段
     */
    Object resolve(Map<RepositoryContext, String> repositoryAliasMap,
                   List<JoinInfo> joinInfos,
                   Map<RepositoryContext, Example> repositoryExampleMap,
                   RepositoryContext repositoryContext,
                   Example example);

}
