/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.module.v1.api;

/**
 * 模块检查器。
 * <p>
 * 校验模块间的依赖注入是否合法，例如是否违反模块可见性约束。
 */
public interface ModuleChecker {

    /**
     * 检查注入是否合法。
     *
     * @param type         注入点类型
     * @param injectedType 被注入的类型
     * @param injectedBean 被注入的 Bean
     */
    void checkInjection(Class<?> type, Class<?> injectedType, Object injectedBean);

}
