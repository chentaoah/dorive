/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.executor.api;

import com.gitee.dorive.base.v1.executor.entity.ctx.DefaultOptions;
import com.gitee.dorive.base.v1.executor.impl.matcher.AllMatcher;
import com.gitee.dorive.base.v1.executor.impl.matcher.NoneMatcher;
import com.gitee.dorive.base.v1.executor.impl.matcher.RootMatcher;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 可选项容器。
 * <p>
 * 按类型存放执行期可选项（如匹配器），并提供 NONE、ROOT、ALL 三种预置可选项。
 */
public interface Options {

    /**
     * 不匹配任何仓储项。
     */
    Options NONE = new DefaultOptions(Collections.singletonMap(Matcher.class, new NoneMatcher()));

    /**
     * 仅匹配根仓储项。
     */
    Options ROOT = new DefaultOptions(Collections.singletonMap(Matcher.class, new RootMatcher()));

    /**
     * 匹配所有仓储项。
     */
    Options ALL = new DefaultOptions(Collections.singletonMap(Matcher.class, new AllMatcher()));

    /**
     * 获取全部可选项。
     *
     * @return 类型到可选项的映射
     */
    Map<Class<?>, Object> getMap();

    /**
     * 设置可选项。
     *
     * @param type  可选项类型
     * @param value 可选项值
     * @param <T>   可选项类型
     */
    <T> void setOption(Class<T> type, T value);

    /**
     * 获取可选项。
     *
     * @param type 可选项类型
     * @param <T>  可选项类型
     * @return 可选项值
     */
    <T> T getOption(Class<T> type);

    /**
     * 按主类型或备选类型获取可选项。
     *
     * @param type1 主类型
     * @param type2 备选类型
     * @param <T>   可选项类型
     * @return 可选项值
     */
    <T> T getOption(Class<T> type1, Class<? extends T> type2);

    /**
     * 按多个备选类型获取可选项。
     *
     * @param type1 主类型
     * @param type2 备选类型
     * @param types 其余备选类型
     * @param <T>   可选项类型
     * @return 可选项值
     */
    <T> T getOption(Class<T> type1, Class<? extends T> type2, Class<?>... types);

    /**
     * 设置可选项列表。
     *
     * @param type  可选项类型
     * @param value 可选项值列表
     * @param <T>   可选项类型
     */
    <T> void setOptions(Class<T> type, List<T> value);

    /**
     * 获取可选项列表。
     *
     * @param type 可选项类型
     * @param <T>  可选项类型
     * @return 可选项值列表
     */
    <T> List<T> getOptions(Class<T> type);

    /**
     * 移除可选项。
     *
     * @param type 可选项类型
     */
    void remove(Class<?> type);

}
