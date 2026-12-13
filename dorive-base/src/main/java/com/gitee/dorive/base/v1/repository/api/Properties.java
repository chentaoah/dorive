/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.repository.api;

/**
 * 属性容器。
 * <p>
 * 按类型存取扩展属性，供仓储元素等对象挂载和复用组件实例。
 */
public interface Properties {

    /**
     * 设置属性。
     *
     * @param type     属性类型
     * @param instance 属性实例
     * @param <T>      属性类型
     */
    <T> void setProperty(Class<T> type, T instance);

    /**
     * 获取属性，不存在时抛出异常。
     *
     * @param type 属性类型
     * @param <T>  属性类型
     * @return 属性实例
     */
    <T> T getProperty(Class<T> type);

    /**
     * 获取属性，不存在时返回 null。
     *
     * @param type 属性类型
     * @param <T>  属性类型
     * @return 属性实例，可能为 null
     */
    <T> T tryGetProperty(Class<T> type);

}
