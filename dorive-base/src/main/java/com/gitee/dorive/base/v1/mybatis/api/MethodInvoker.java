/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.mybatis.api;

import java.util.Map;

/**
 * 映射方法调用器。
 * <p>
 * 按参数名组装参数并调用 Mapper 方法，同时支持分页参数的处理。
 */
public interface MethodInvoker {

    /**
     * 调用映射方法。
     *
     * @param params 参数名到参数值的映射
     * @return 方法返回值
     */
    Object invoke(Map<String, Object> params);

}
