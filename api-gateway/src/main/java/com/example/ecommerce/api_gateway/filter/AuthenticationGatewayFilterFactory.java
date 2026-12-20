package com.example.ecommerce.api_gateway.filter;

import com.example.ecommerce.api_gateway.service.JwtService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.JwtException;

import java.util.Objects;

@Component
@Slf4j
public class AuthenticationGatewayFilterFactory extends AbstractGatewayFilterFactory<AuthenticationGatewayFilterFactory.Config> {

    private final JwtService jwtService;

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) ->{

            String authorizationHeaders= exchange.getRequest().getHeaders().getFirst("Authorization");

            if(authorizationHeaders==null || !authorizationHeaders.startsWith("Bearer ")){
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }


            String token = authorizationHeaders.substring(7);

            Long userId;
            try {
                userId = jwtService.getUserIdFromToken(token);
            } catch (JwtException | IllegalArgumentException ex) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            var mutatedExchange = exchange.mutate()
                    .request(
                            exchange.getRequest()
                                    .mutate()
                                    .header("X-User-Id", userId.toString())
                                    .build()
                    )
                    .build();


            return chain.filter(mutatedExchange);
        } ;
    }

    public AuthenticationGatewayFilterFactory(JwtService jwtService) {
        super(Config.class);
        this.jwtService=jwtService;
    }

    @Data
    public static class Config{
        private boolean isEnabled;
    }

}
