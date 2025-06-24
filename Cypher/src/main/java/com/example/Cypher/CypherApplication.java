package com.example.Cypher;

import com.example.Cypher.service.AIAnalysisService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication(exclude = {
		DataSourceAutoConfiguration.class,
		HibernateJpaAutoConfiguration.class
}) //暂时忽略数据库内容
@EnableAsync
@EnableJpaRepositories("com.example.Cypher.repository")
@EntityScan("com.example.Cypher.model")

public class CypherApplication {

	public static void main(String[] args) {
		SpringApplication.run(CypherApplication.class, args);
	}

	@Bean
	public CommandLineRunner testAI(AIAnalysisService aiService) {
		return args -> {
			aiService.testAnalysis();  // 调用刚写的 test 方法
		};
	}
}
