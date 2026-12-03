/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.webmvc.v1.configuration;

import com.gitee.dorive.webmvc.v1.impl.advice.ParameterControllerAdvice;
import com.gitee.dorive.webmvc.v1.impl.mvc.ModuleRequestMappingHandlerMapping;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcRegistrations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

@Order(-100)
@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(RequestMappingHandlerMapping.class)
public class DoriveWebMvcConfiguration {

    @Bean("parameterControllerAdviceV3")
    public static ParameterControllerAdvice parameterControllerAdvice() {
        return new ParameterControllerAdvice();
    }

    @Bean("moduleWebMvcRegistrationsV3")
    @ConditionalOnProperty(prefix = "dorive.module", name = "enable", havingValue = "true")
    public static WebMvcRegistrations moduleWebMvcRegistrations() {
        return new WebMvcRegistrations() {
            @Override
            public RequestMappingHandlerMapping getRequestMappingHandlerMapping() {
                return new ModuleRequestMappingHandlerMapping();
            }
        };
    }

}
