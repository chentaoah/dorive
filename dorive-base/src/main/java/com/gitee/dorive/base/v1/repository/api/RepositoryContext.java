/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.repository.api;

import com.gitee.dorive.base.v1.definition.def.RepositoryDef;
import com.gitee.dorive.base.v1.event.api.EventPublisher;
import com.gitee.dorive.base.v1.executor.api.Options;
import com.gitee.dorive.base.v1.executor.entity.op.Operation;
import org.springframework.context.ApplicationContext;

import java.util.List;
import java.util.Map;

/**
 * 仓储上下文。
 * <p>
 * 持有仓储定义、仓储项映射以及根仓储与子仓储列表，负责聚合内仓储的匹配、访问与事件发布。
 */
public interface RepositoryContext extends RepositoryEle {

    /**
     * 获取 Spring 应用上下文。
     *
     * @return 应用上下文
     */
    ApplicationContext getApplicationContext();

    /**
     * 获取仓储定义。
     *
     * @return 仓储定义
     */
    RepositoryDef getRepositoryDef();

    /**
     * 获取仓储项映射。
     *
     * @return 名称到仓储项的映射
     */
    Map<String, RepositoryItem> getRepositoryMap();

    /**
     * 获取根仓储项。
     *
     * @return 根仓储项
     */
    RepositoryItem getRootRepository();

    /**
     * 获取子仓储项列表。
     *
     * @return 子仓储项列表
     */
    List<RepositoryItem> getSubRepositories();

    /**
     * 获取按执行顺序排列的仓储项列表。
     *
     * @return 仓储项列表
     */
    List<RepositoryItem> getOrderedRepositories();

    /**
     * 判断仓储项是否匹配当前可选项与操作。
     *
     * @param options        可选项
     * @param operation      操作，可为空
     * @param repositoryItem 仓储项
     * @return 匹配返回 true
     */
    boolean matches(Options options, Operation operation, RepositoryItem repositoryItem);

    /**
     * 获取执行器事件发布器。
     *
     * @return 事件发布器
     */
    EventPublisher getExecutorEventPublisher();

    /**
     * 获取仓储事件发布器。
     *
     * @return 事件发布器
     */
    EventPublisher getRepositoryEventPublisher();

}
