/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.mybatis.plus.v1.api;

import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.gitee.dorive.base.v1.executor.entity.qry.Example;

/**
 * 条件追加器。
 * <p>
 * 将查询条件追加到 MyBatis-Plus 的条件构造器中。
 */
public interface CriterionAppender {

    /**
     * 追加单个查询条件。
     *
     * @param wrapper  条件构造器
     * @param example  查询条件
     * @param property 属性名
     * @param value    属性值
     */
    void appendCriterion(AbstractWrapper<?, String, ?> wrapper, Example example, String property, Object value);

}
