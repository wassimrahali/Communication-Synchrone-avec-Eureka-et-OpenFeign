package tn.awd.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Bean;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Profile;
import tn.awd.lbconfig.CandidatLoadBalancerConfig;

@SpringBootApplication
@EnableDiscoveryClient
// Partie 3 - Q3 : stratégie Random appliquée UNIQUEMENT au service "candidat".
// Commentez cette ligne pour revenir au Round Robin par défaut (Q2.b).
@LoadBalancerClient(name = "candidat", configuration = CandidatLoadBalancerConfig.class)
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    /**
     * Partie 2 - Méthode 1 (statique, via classe Java).
     * Activée avec le profil "static-java" :  --spring.profiles.active=static-java
     */
    @Bean
    @Profile("static-java")
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("Candidat", r -> r.path("/candidat/**")
                        .filters(f -> f.rewritePath("/candidat/v3/api-docs", "/v3/api-docs"))
                        .uri("http://localhost:8082"))
                .route("Job", r -> r.path("/jobs/**")
                        .filters(f -> f.rewritePath("/jobs/v3/api-docs", "/v3/api-docs"))
                        .uri("http://localhost:8081"))
                .route("Candidature", r -> r.path("/mic3/**")
                        .filters(f -> f.rewritePath("/mic3/v3/api-docs", "/v3/api-docs"))
                        .uri("http://localhost:8086"))
                .build();
    }

    /**
     * Partie 3 - Méthode 1 (dynamique, via classe Java, lb://).
     * Activée avec le profil "dynamic-java".
     */
    @Bean
    @Profile("dynamic-java")
    public RouteLocator dynamicGatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("Candidat", r -> r.path("/candidat/**")
                        .filters(f -> f.rewritePath("/candidat/v3/api-docs", "/v3/api-docs"))
                        .uri("lb://candidat"))
                .route("Job", r -> r.path("/jobs/**")
                        .filters(f -> f.rewritePath("/jobs/v3/api-docs", "/v3/api-docs"))
                        .uri("lb://job"))
                .route("Candidature", r -> r.path("/mic3/**")
                        .filters(f -> f.rewritePath("/mic3/v3/api-docs", "/v3/api-docs"))
                        .uri("lb://candidature"))
                .build();
    }
}
