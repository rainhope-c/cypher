package com.example.Cypher;

import com.example.Cypher.service.AIAnalysisService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication(exclude = {
		DataSourceAutoConfiguration.class,
		HibernateJpaAutoConfiguration.class
}) //暂时忽略数据库内容
@EnableAsync
@EntityScan("com.example.Cypher.model")

public class CypherApplication {

	public static void main(String[] args) {
		SpringApplication.run(CypherApplication.class, args);
	}

	@Bean
	public CommandLineRunner testStructuredAnalysis(AIAnalysisService aiService) {
		return args -> {
			aiService.testStructuredAnalysis();  // 调用刚写的 test 方法
		};
	}
}
