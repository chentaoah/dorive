/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.repository.v1.api;

import com.gitee.dorive.repository.v1.impl.repository.AbstractQueryRepository;

/**
 * 仓储引用接口。
 * <p>
 * 包装底层仓储并暴露查询与批量操作能力，同时可针对单个对象创建操作视图。
 *
 * @param <E> 实体类型
 */
public interface Ref<E> extends QueryRepository<E, Object>, ListableRepository<E, Object> {

    /**
     * 获取底层仓储实现。
     *
     * @param <R> 仓储类型
     * @return 仓储实现
     */
    <R extends AbstractQueryRepository<?, ?>> R get();

    /**
     * 创建针对单个对象的操作视图。
     *
     * @param obj 对象
     * @return 对象操作视图
     */
    RefObj forObj(E obj);

}
