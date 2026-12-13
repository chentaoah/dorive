/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */
package com.gitee.dorive.factory.v1.api;

/**
 * 可初始化对象。
 * <p>
 * 由需要在创建后执行初始化逻辑的对象实现。
 */
public interface InitializingObject {

    /**
     * 执行初始化。
     */
    void initialize();

}
