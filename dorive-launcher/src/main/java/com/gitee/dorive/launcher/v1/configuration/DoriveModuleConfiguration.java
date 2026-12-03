/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.launcher.v1.configuration;

import com.gitee.dorive.module.v1.impl.inject.ModuleAutowiredBeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Order(-100)
@Configuration
@ConditionalOnProperty(prefix = "dorive.module", name = "enable", havingValue = "true")
public class DoriveModuleConfiguration {

    @Bean("moduleAutowiredBeanPostProcessorV3")
    @ConditionalOnMissingClass
    public static ModuleAutowiredBeanPostProcessor moduleAutowiredBeanPostProcessor() {
        return new ModuleAutowiredBeanPostProcessor();
    }

}
