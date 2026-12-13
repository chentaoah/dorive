/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.repository.api;

import com.gitee.dorive.base.v1.definition.entity.EntityElement;
import com.gitee.dorive.base.v1.executor.api.OperationFactory;
import com.gitee.dorive.base.v1.executor.api.Executor;

/**
 * 仓储元素。
 * <p>
 * 仓储上下文与仓储项的共同基础，提供实体元素、操作工厂、执行器与实体类型等能力。
 */
public interface RepositoryEle extends Properties, Executor {

    /**
     * 获取实体元素。
     *
     * @return 实体元素
     */
    EntityElement getEntityElement();

    /**
     * 获取操作工厂。
     *
     * @return 操作工厂
     */
    OperationFactory getOperationFactory();

    /**
     * 获取执行器。
     *
     * @return 执行器
     */
    Executor getExecutor();

    /**
     * 获取实体类型。
     *
     * @return 实体类型
     */
    Class<?> getEntityClass();

}
