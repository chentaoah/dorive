/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.executor.api;

import com.gitee.dorive.base.v1.repository.api.RepositoryItem;

/**
 * 匹配器。
 * <p>
 * 判断仓储项是否参与当前查询或操作。
 */
public interface Matcher {

    /**
     * 判断仓储项是否匹配。
     *
     * @param repositoryItem 仓储项
     * @return 匹配返回 true
     */
    boolean matches(RepositoryItem repositoryItem);

}
