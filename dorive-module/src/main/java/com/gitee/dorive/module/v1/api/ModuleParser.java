/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.module.v1.api;

import com.gitee.dorive.module.v1.entity.ModuleDefinition;
import org.springframework.boot.ApplicationArguments;

import java.net.URI;
import java.util.List;
import java.util.Set;

/**
 * 模块解析器。
 * <p>
 * 解析并管理各模块的定义，提供模块查找、扫描包判断等能力。
 */
public interface ModuleParser {

    /**
     * 解析模块定义。
     *
     * @param classLoader 类加载器
     * @param args        应用启动参数
     */
    void parse(ClassLoader classLoader, ApplicationArguments args);

    /**
     * 获取全部模块名称。
     *
     * @return 模块名称集合
     */
    Set<String> getModuleNames();

    /**
     * 按名称获取模块定义。
     *
     * @param name 模块名称
     * @return 模块定义
     */
    ModuleDefinition getModuleDefinition(String name);

    /**
     * 获取全部模块定义。
     *
     * @return 模块定义列表
     */
    List<ModuleDefinition> getModuleDefinitions();

    /**
     * 判断类是否位于扫描包下。
     *
     * @param className 类名
     * @return 位于扫描包下返回 true
     */
    boolean isUnderScanPackage(String className);

    /**
     * 按资源 URI 查找模块定义。
     *
     * @param uri 资源 URI
     * @return 模块定义，未找到时返回 null
     */
    ModuleDefinition findModuleDefinition(URI uri);

    /**
     * 按类查找模块定义。
     *
     * @param clazz 类
     * @return 模块定义，未找到时返回 null
     */
    ModuleDefinition findModuleDefinition(Class<?> clazz);

    /**
     * 按配置名查找模块定义。
     *
     * @param configName 配置名
     * @return 模块定义，未找到时返回 null
     */
    ModuleDefinition findModuleDefinitionByConfigName(String configName);

}
