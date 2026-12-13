/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.module.v1.api;

import com.gitee.dorive.module.v1.entity.ModuleBeanDescriptor;
import org.springframework.beans.factory.config.DependencyDescriptor;

import java.util.Map;

/**
 * 暴露 Bean 过滤器。
 * <p>
 * 在模块间依赖注入时过滤可暴露给注入点的候选 Bean。
 */
public interface ExposedBeanFilter {

    /**
     * 过滤可暴露的候选 Bean。
     *
     * @param descriptor       依赖描述
     * @param beanDescriptor   当前 Bean 描述
     * @param exposedCandidates 可暴露的候选 Bean 映射
     */
    void filterExposedCandidates(DependencyDescriptor descriptor, ModuleBeanDescriptor beanDescriptor, Map<String, ModuleBeanDescriptor> exposedCandidates);

}
