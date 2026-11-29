package com.casajojo.pedido.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Value("${ms-menu.url}")
    private String menuUrl;

    @Value("${ms-menu.connect-timeout}")
    private int connectTimeout;

    @Value("${ms-menu.read-timeout}")
    private int readTimeout;

    // Configura el cliente HTTP para comunicarse con ms-menu.
    @Bean
    public RestClient menuRestClient() {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();

        // Configura los tiempos maximos de espera.
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);

        return RestClient.builder()
                .baseUrl(menuUrl)
                .requestFactory(requestFactory)
                .build();
    }

    // Configura la hora oficial utilizada por las reglas de negocio.
    @Bean
    public Clock pedidoClock() {
        return Clock.system(ZoneId.of("America/Santiago"));
    }

}