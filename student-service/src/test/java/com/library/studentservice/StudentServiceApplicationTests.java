package com.library.studentservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class StudentServiceApplicationTests {

    @Autowired
    private LoadBalancerClient loadBalancerClient;

    @Test
    void contextLoads() {
        assertNotNull(loadBalancerClient, "Spring Cloud LoadBalancer must be available for service-name Feign calls");
    }
}
