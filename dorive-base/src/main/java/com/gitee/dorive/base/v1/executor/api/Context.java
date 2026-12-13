/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.base.v1.executor.api;

import java.util.Map;

/**
 * 执行上下文。
 * <p>
 * 在可选项基础上提供附件数据的存取，用于在一次执行过程中共享临时数据。
 */
public interface Context extends Options {

    /**
     * 获取全部附件。
     *
     * @return 附件映射
     */
    Map<String, Object> getAttachments();

    /**
     * 设置附件。
     *
     * @param name  附件名称
     * @param value 附件值
     */
    void setAttachment(String name, Object value);

    /**
     * 获取附件。
     *
     * @param name 附件名称
     * @return 附件值
     */
    Object getAttachment(String name);

    /**
     * 移除附件。
     *
     * @param name 附件名称
     */
    void removeAttachment(String name);

}
