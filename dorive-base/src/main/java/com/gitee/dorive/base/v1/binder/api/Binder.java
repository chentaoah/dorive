/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.binder.api;

import com.gitee.dorive.base.v1.executor.api.Context;

/**
 * 字段绑定器。
 * <p>
 * 描述源字段与目标字段之间的绑定关系，负责两侧字段的取值与赋值，并可通过处理器加工绑定值。
 */
public interface Binder extends Processor {

    /**
     * 获取源字段名。
     *
     * @return 源字段名
     */
    String getSourceField();

    /**
     * 获取目标字段名。
     *
     * @return 目标字段名
     */
    String getTargetField();

    /**
     * 获取源字段值。
     *
     * @param context 执行上下文
     * @param entity  实体
     * @return 源字段值
     */
    Object getSourceFieldValue(Context context, Object entity);

    /**
     * 设置源字段值。
     *
     * @param context 执行上下文
     * @param entity  实体
     * @param value   字段值
     */
    void setSourceFieldValue(Context context, Object entity, Object value);

    /**
     * 获取目标字段值。
     *
     * @param context 执行上下文
     * @param entity  实体
     * @return 目标字段值
     */
    Object getTargetFieldValue(Context context, Object entity);

    /**
     * 设置目标字段值。
     *
     * @param context 执行上下文
     * @param entity  实体
     * @param value   字段值
     */
    void setTargetFieldValue(Context context, Object entity, Object value);

}
