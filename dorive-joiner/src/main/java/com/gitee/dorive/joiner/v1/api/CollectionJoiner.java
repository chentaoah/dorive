/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.joiner.v1.api;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 集合连接器。
 * <p>
 * 按生成的键将两组实体关联起来，并把匹配结果回填到第一组实体上。
 */
public interface CollectionJoiner {

    /**
     * 关联并回填实体。
     *
     * @param entities1  第一组实体
     * @param keyGen1    第一组实体的键生成函数
     * @param entities2  第二组实体
     * @param keyGen2    第二组实体的键生成函数
     * @param collection 是否按集合回填（true 回填集合，false 回填单个对象）
     * @param setter     回填函数
     * @param <S>        第一组实体类型
     * @param <T>        第二组实体类型
     */
    <S, T> void joinAndSet(List<S> entities1, Function<S, String> keyGen1,
                           List<T> entities2, Function<T, String> keyGen2,
                           boolean collection, BiConsumer<S, Object> setter);

}