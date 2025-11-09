package com.rippler.dependencygraph.service;

import com.rippler.dependencygraph.config.AppConfig;
import com.rippler.dependencygraph.model.ServiceInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Client for communicating with the Launchpad service registry.
 */
@Service
@Slf4j
public class LaunchpadClient {

    private final WebClient webClient;
    private final AppConfig appConfig;

    public LaunchpadClient(WebClient.Builder webClientBuilder, AppConfig appConfig) {
        this.appConfig = appConfig;
        this.webClient = webClientBuilder
                .baseUrl(appConfig.getLaunchpadUrl())
                .build();
    }

    /**
     * Fetch all registered services from Launchpad.
     */
    public List<ServiceInfo> fetchServices() {
        try {
            log.info("Fetching services from Launchpad at {}", appConfig.getLaunchpadUrl());
            
            List<ServiceInfo> services = webClient.get()
                    .uri("/api/v1/services")
                    .header("X-API-Key", appConfig.getLaunchpadApiKey())
                    .retrieve()
                    .bodyToFlux(ServiceInfo.class)
                    .collectList()
                    .timeout(Duration.ofSeconds(10))
                    .onErrorResume(e -> {
                        log.error("Error fetching services from Launchpad: {}", e.getMessage());
                        return Mono.just(getMockServices());
                    })
                    .block();

            log.info("Fetched {} services from Launchpad", services != null ? services.size() : 0);
            return services != null ? services : new ArrayList<>();
            
        } catch (Exception e) {
            log.error("Failed to fetch services from Launchpad", e);
            // Return mock data for development/testing
            return getMockServices();
        }
    }

    /**
     * Mock services for testing when Launchpad is unavailable.
     */
    private List<ServiceInfo> getMockServices() {
        log.warn("Using mock service data - Launchpad unavailable");
        
        List<ServiceInfo> mockServices = new ArrayList<>();
        
        mockServices.add(ServiceInfo.builder()
                .serviceId("api-gateway")
                .name("API Gateway")
                .version("1.0.0")
                .team("Platform")
                .dependencies(List.of("webhook-handler", "impact-analyzer"))
                .build());

        mockServices.add(ServiceInfo.builder()
                .serviceId("webhook-handler")
                .name("Webhook Handler")
                .version("1.0.0")
                .team("Platform")
                .dependencies(List.of("impact-analyzer", "notification-service"))
                .build());

        mockServices.add(ServiceInfo.builder()
                .serviceId("impact-analyzer")
                .name("Impact Analyzer")
                .version("1.0.0")
                .team("Analysis")
                .dependencies(List.of("embedding-server", "llm-service"))
                .build());

        mockServices.add(ServiceInfo.builder()
                .serviceId("embedding-server")
                .name("Embedding Server")
                .version("1.0.0")
                .team("ML")
                .dependencies(List.of())
                .build());

        mockServices.add(ServiceInfo.builder()
                .serviceId("llm-service")
                .name("LLM Service")
                .version("1.0.0")
                .team("ML")
                .dependencies(List.of())
                .build());

        mockServices.add(ServiceInfo.builder()
                .serviceId("notification-service")
                .name("Notification Service")
                .version("1.0.0")
                .team("Platform")
                .dependencies(List.of())
                .build());

        return mockServices;
    }
}
