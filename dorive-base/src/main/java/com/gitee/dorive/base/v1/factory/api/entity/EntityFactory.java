/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.factory.api.entity;

/**
 * 实体工厂。
 * <p>
 * 同时具备实体序列化与反序列化能力，是实体与持久层数据相互转换的统一入口。
 */
public interface EntityFactory extends EntityDeserializer, EntitySerializer {
}
