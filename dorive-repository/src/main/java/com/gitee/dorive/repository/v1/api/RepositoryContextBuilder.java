/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.repository.v1.api;

import com.gitee.dorive.base.v1.binder.api.BinderExecutor;
import com.gitee.dorive.base.v1.definition.entity.EntityElement;
import com.gitee.dorive.base.v1.executor.api.Executor;
import com.gitee.dorive.base.v1.repository.api.RepositoryContext;
import com.gitee.dorive.base.v1.repository.api.RepositoryEle;

/**
 * 仓储上下文构建器。
 * <p>
 * 负责仓储上下文的创建流程：准备上下文、判定事件发布、创建仓储元素、绑定执行器与执行器，并完成初始化。
 */
public interface RepositoryContextBuilder {

    /**
     * 准备仓储上下文。
     *
     * @param repositoryContext 仓储上下文
     */
    void prepare(RepositoryContext repositoryContext);

    /**
     * 判定是否启用事件发布。
     *
     * @param repositoryContext 仓储上下文
     */
    void determineEnableEventPublish(RepositoryContext repositoryContext);

    /**
     * 创建仓储元素。
     *
     * @param repositoryContext 仓储上下文
     * @param entityElement     实体元素
     * @return 仓储元素
     */
    RepositoryEle newRepositoryEle(RepositoryContext repositoryContext, EntityElement entityElement);

    /**
     * 创建绑定执行器。
     *
     * @param repositoryContext 仓储上下文
     * @param entityElement     实体元素
     * @return 绑定执行器
     */
    BinderExecutor newBinderExecutor(RepositoryContext repositoryContext, EntityElement entityElement);

    /**
     * 创建执行器。
     *
     * @param repositoryContext 仓储上下文
     * @return 执行器
     */
    Executor newExecutor(RepositoryContext repositoryContext);

    /**
     * 初始化仓储上下文。
     *
     * @param repositoryContext 仓储上下文
     */
    void initialize(RepositoryContext repositoryContext);

}
