/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.mybatis.plus.v1.api;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.Collection;

/**
 * 增强的通用 Mapper。
 * <p>
 * 在 MyBatis-Plus 通用 Mapper 基础上扩展批量操作能力。
 *
 * @param <T> 实体类型
 */
public interface EasyBaseMapper<T> extends BaseMapper<T> {

    /**
     * 批量插入实体（仅插入非空字段）。
     *
     * @param entityList 实体集合
     * @return 插入数量
     */
    Integer insertBatchSomeColumn(Collection<T> entityList);

}
