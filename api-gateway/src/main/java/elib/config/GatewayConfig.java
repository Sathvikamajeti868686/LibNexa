package elib.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;

import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.stripPrefix;
import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;

@Configuration
public class GatewayConfig {

    @Bean
    public RouterFunction<ServerResponse> gatewayRoutes() {

        // Book Service
        return GatewayRouterFunctions.route("book-service")
                .GET("/book-service/**", HandlerFunctions.http())
                .before(stripPrefix(1))
                .filter(lb("book-service"))
                .build()

                // Auth Register
                .and(
                    GatewayRouterFunctions.route("auth-register")
                        .POST("/auth-service/api/auth/register", HandlerFunctions.http())
                        .before(stripPrefix(1))
                        .filter(lb("auth-service"))
                        .build()
                )

                // Auth Login
                .and(
                    GatewayRouterFunctions.route("auth-login")
                        .POST("/auth-service/api/auth/login", HandlerFunctions.http())
                        .before(stripPrefix(1))
                        .filter(lb("auth-service"))
                        .build()
                )

                // Borrow Service
                .and(
                    GatewayRouterFunctions.route("borrow-service")
                        .GET("/borrow-service/**", HandlerFunctions.http())
                        .POST("/borrow-service/**", HandlerFunctions.http())
                        .PUT("/borrow-service/**", HandlerFunctions.http())
                        .before(stripPrefix(1))
                        .filter(lb("borrow-service"))
                        .build()
                )

                // Fine Service
                .and(
                    GatewayRouterFunctions.route("fine-service")
                        .GET("/fine-service/**", HandlerFunctions.http())
                        .POST("/fine-service/**", HandlerFunctions.http())
                        .PUT("/fine-service/**", HandlerFunctions.http())
                        .before(stripPrefix(1))
                        .filter(lb("fine-service"))
                        .build()
                );
    }
}