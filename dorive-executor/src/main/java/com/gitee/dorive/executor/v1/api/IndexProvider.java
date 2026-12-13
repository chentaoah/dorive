/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.executor.v1.api;

import com.gitee.dorive.base.v1.repository.api.RepositoryItem;

/**
 * 索引提供者。
 * <p>
 * 提供仓储项在有序集合中的下标，用于与选择项等其他列表按位置对应。
 */
public interface IndexProvider {

    /**
     * 获取仓储项的下标。
     *
     * @param repositoryItem 仓储项
     * @return 下标，不存在时返回负数
     */
    int indexOf(RepositoryItem repositoryItem);

}
