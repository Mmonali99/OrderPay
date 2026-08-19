package com.orderpay.apigateway.config;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;

@Configuration
public class AuthorizationForwardFilter {

    @Bean
    public GlobalFilter forwardAuthorizationHeader() {

        return (exchange, chain) -> {

            String authorization =
                    exchange.getRequest()
                            .getHeaders()
                            .getFirst(HttpHeaders.AUTHORIZATION);

            if (authorization != null && !authorization.isBlank()) {

                var mutatedExchange =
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

                return chain.filter(mutatedExchange);
            }

            return chain.filter(exchange);
        };
    }
}