/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.executor.api;

import com.gitee.dorive.base.v1.repository.api.RepositoryItem;

import java.util.List;

/**
 * 选择器。
 * <p>
 * 在匹配仓储项的基础上，进一步选择该仓储项需要查询的属性（列）。
 */
public interface Selector extends Matcher {

    /**
     * 选择仓储项需要查询的属性。
     *
     * @param repositoryItem 仓储项
     * @return 属性列表
     */
    List<String> select(RepositoryItem repositoryItem);

}
