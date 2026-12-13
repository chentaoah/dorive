/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.binder.api;

import com.gitee.dorive.base.v1.binder.enums.JoinType;
import com.gitee.dorive.base.v1.executor.api.Context;
import com.gitee.dorive.base.v1.executor.entity.qry.Example;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 绑定执行器。
 * <p>
 * 管理仓储的绑定关系（强绑定、值路由绑定、值过滤绑定等），并负责查询条件拼接、过滤值与绑定值填充。
 */
public interface BinderExecutor {

    /**
     * 获取强绑定列表。
     *
     * @return 强绑定列表
     */
    List<Binder> getStrongBinders();

    /**
     * 获取值路由绑定列表。
     *
     * @return 值路由绑定列表
     */
    List<Binder> getValueRouteBinders();

    /**
     * 获取值过滤绑定列表。
     *
     * @return 值过滤绑定列表
     */
    List<Binder> getValueFilterBinders();

    /**
     * 获取按访问路径分组的强绑定映射。
     *
     * @return 强绑定映射
     */
    Map<String, List<Binder>> getMergedStrongBindersMap();

    /**
     * 获取按访问路径分组的值路由绑定映射。
     *
     * @return 值路由绑定映射
     */
    Map<String, List<Binder>> getMergedValueRouteBindersMap();

    /**
     * 获取自身字段列表。
     *
     * @return 字段列表
     */
    List<String> getSelfFields();

    /**
     * 获取连接类型。
     *
     * @return 连接类型
     */
    JoinType getJoinType();

    /**
     * 获取根级强绑定列表。
     *
     * @return 根级强绑定列表
     */
    List<Binder> getRootStrongBinders();

    /**
     * 是否存在值路由绑定。
     *
     * @return 存在返回 true
     */
    boolean hasValueRouteBinders();

    /**
     * 向查询条件追加过滤条件。
     *
     * @param context 执行上下文
     * @param example 查询条件
     */
    void appendFilterCriteria(Context context, Example example);

    /**
     * 向查询条件追加过滤值。
     *
     * @param context 执行上下文
     * @param example 查询条件
     */
    void appendFilterValue(Context context, Example example);

    /**
     * 为实体集合填充绑定值。
     *
     * @param context    执行上下文
     * @param rootEntity 根实体
     * @param entities   实体集合
     */
    void getBoundValue(Context context, Object rootEntity, Collection<?> entities);

    /**
     * 将实体的主键回写到根实体。
     *
     * @param context    执行上下文
     * @param rootEntity 根实体
     * @param entity     实体
     */
    void setBoundId(Context context, Object rootEntity, Object entity);

}
