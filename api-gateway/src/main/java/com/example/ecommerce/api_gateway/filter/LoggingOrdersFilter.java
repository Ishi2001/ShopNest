package com.example.ecommerce.api_gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

@Component
public class LoggingOrdersFilter extends AbstractGatewayFilterFactory<LoggingOrdersFilter.Config> {

    private static final Logger log = LoggerFactory.getLogger(
            LoggingOrdersFilter.class
    );

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) ->
        {log.info("Order Filter pre: {}", exchange.getRequest().getURI());
            return chain.filter(exchange);
        };
    }

    public LoggingOrdersFilter() {
        super(Config.class);
    }

    public static class Config{

    }
}
