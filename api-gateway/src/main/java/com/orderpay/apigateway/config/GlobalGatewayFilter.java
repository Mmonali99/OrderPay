package com.orderpay.apigateway.config;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.server.ServerWebExchange;

@Configuration
public class GlobalGatewayFilter {

    @Bean
    public GlobalFilter authorizationHeaderForwarder() {

        return (exchange, chain) -> {

            String authorization =
                    exchange.getRequest()
                            .getHeaders()
                            .getFirst(HttpHeaders.AUTHORIZATION);

            if (authorization == null) {
                return chain.filter(exchange);
            }

            ServerWebExchange modifiedExchange =
                    exchange.mutate()
                            .request(request ->
                                    request.headers(headers ->
                                            headers.set(
                                                    HttpHeaders.AUTHORIZATION,
                                                    authorization
                                            )
                                    )
                            )
                            .build();

            return chain.filter(modifiedExchange);
        };
    }
}