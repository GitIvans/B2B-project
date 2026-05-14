package com.b2bautomation.gateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;

class RestClientConfigTest {

    @Test
    void createsRestTemplateBean() {
        RestTemplate restTemplate = new RestClientConfig().restTemplate();

        assertThat(restTemplate).isNotNull();
    }
}
