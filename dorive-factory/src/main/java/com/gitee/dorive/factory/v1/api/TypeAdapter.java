/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.factory.v1.api;

/**
 * 类型适配器。
 * <p>
 * 根据持久层数据推断其对应的具体 Java 类型，用于多态场景下的类型还原。
 */
public interface TypeAdapter {

    /**
     * 判定持久层数据对应的具体类型。
     *
     * @param persistent 持久层数据
     * @return 具体类型
     */
    Class<?> determineType(Object persistent);

}
