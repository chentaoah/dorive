/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.repository.v1.api;

import com.gitee.dorive.base.v1.definition.def.RepositoryDef;

/**
 * 仓储后处理器。
 * <p>
 * 在仓储定义解析完成后对其执行二次加工，便于扩展仓储的元数据配置。
 */
public interface RepositoryPostProcessor {

    /**
     * 后处理仓储定义。
     *
     * @param repositoryClass 仓储类
     * @param entityClass     实体类
     * @param repositoryDef   仓储定义
     */
    void postProcessRepositoryDef(Class<?> repositoryClass, Class<?> entityClass, RepositoryDef repositoryDef);

}
