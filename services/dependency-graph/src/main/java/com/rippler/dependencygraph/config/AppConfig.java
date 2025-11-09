package com.rippler.dependencygraph.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Application configuration properties.
 */
@Configuration
@Getter
public class AppConfig {

    @Value("${launchpad.url}")
    private String launchpadUrl;

    @Value("${launchpad.api-key}")
    private String launchpadApiKey;

    @Value("${graph.max-depth}")
    private int maxGraphDepth;

    @Value("${graph.enable-circular-detection}")
    private boolean enableCircularDetection;

    @Value("${graph.refresh-interval}")
    private long refreshInterval;

    @Value("${spring.application.name}")
    private String serviceName;
}
