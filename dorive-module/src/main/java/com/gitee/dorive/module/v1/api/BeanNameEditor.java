/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.module.v1.api;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;

/**
 * Bean 名称编辑器。
 * <p>
 * 在模块化场景下重新生成 Bean 名称，避免不同模块间的同名 Bean 冲突。
 */
public interface BeanNameEditor {

    /**
     * 重置 Bean 名称。
     *
     * @param beanName      原 Bean 名称
     * @param beanDefinition Bean 定义
     * @param registry      Bean 定义注册表
     * @return 新的 Bean 名称
     */
    String resetBeanName(String beanName, BeanDefinition beanDefinition, BeanDefinitionRegistry registry);

}
