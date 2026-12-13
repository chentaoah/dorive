/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.repository.v1.api;

import com.gitee.dorive.base.v1.mybatis.api.CountQuerier;

/**
 * 基础仓储接口。
 * <p>
 * 聚合通用仓储、查询仓储与分组计数能力，是业务仓储的推荐父接口。
 *
 * @param <E>  实体类型
 * @param <PK> 主键类型
 */
public interface BaseRepository<E, PK> extends GenericRepository<E, PK>, QueryRepository<E, PK>, CountQuerier {
}
