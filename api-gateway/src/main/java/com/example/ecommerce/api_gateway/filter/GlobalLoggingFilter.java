package com.example.ecommerce.api_gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

@Component
public class GlobalLoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(
            GlobalLoggingFilter.class
    );

    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain){

        //pre-filter
        log.info("Logging from Global pre: {}",exchange.getRequest().getURI());

     return chain.filter(exchange).then(Mono.fromRunnable(() -> {
         log.info("Logging from Global Post: {}", exchange.getResponse().getStatusCode());
     }));
    }

    @Override
    public int getOrder() {
        return 5;
    }
}
