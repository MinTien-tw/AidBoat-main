package com.example.AidLink;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.example.AidLink.config.CwaProps;

@SpringBootApplication
@EnableConfigurationProperties(CwaProps.class)
public class AidLinkApplication {

	public static void main(String[] args) {
		// 測試自動編譯功能
		SpringApplication.run(AidLinkApplication.class, args);
	}

}
