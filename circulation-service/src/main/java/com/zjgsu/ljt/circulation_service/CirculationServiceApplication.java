package com.zjgsu.ljt.circulation_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.zjgsu.ljt.circulation_service.client")  // 明确指定包路径
public class CirculationServiceApplication {

	@Bean
	@LoadBalanced
	public RestTemplate restTemplate() {
		// 使用 HttpComponentsClientHttpRequestFactory 以支持 PATCH 方法
		HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory();
		requestFactory.setConnectTimeout(5000); // 5秒连接超时
		requestFactory.setReadTimeout(5000);    // 5秒读取超时
		return new RestTemplate(requestFactory);
	}

	public static void main(String[] args) {
		SpringApplication.run(CirculationServiceApplication.class, args);
	}
}