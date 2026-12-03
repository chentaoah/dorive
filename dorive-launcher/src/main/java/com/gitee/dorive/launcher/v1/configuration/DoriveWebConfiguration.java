/*
 * Copyright 2026 Digital Engine
 * SPDX-License-Identifier: Apache-2.0
 */

package com.gitee.dorive.launcher.v1.configuration;

import com.gitee.dorive.web.v1.impl.banner.BannerPrinter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DoriveWebConfiguration {

    @Bean("bannerPrinterV3")
    public static BannerPrinter bannerPrinter() {
        return new BannerPrinter();
    }

}
