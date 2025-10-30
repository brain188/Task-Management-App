package com.taskapp.task_management_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.context.annotation.ComponentScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
@Configuration
@ComponentScan(basePackages = "com.taskapp.task_management_app")
@EnableTransactionManagement
@EntityScan("com.taskapp.task_management_app.model")
@EnableJpaRepositories(basePackages = "com.taskapp.task_management_app.repository")
public class TaskManagementAppApplication {

	private static final Logger logger = LoggerFactory.getLogger(TaskManagementAppApplication.class);

	public static void main(String[] args) {
		logger.info("Starting Task Management Application...");
		try {
			SpringApplication.run(TaskManagementAppApplication.class, args);
			logger.info("Task Management Application started successfully!");
		} catch (Exception e) {
			logger.error("Application failed to start: {}", e.getMessage());
			throw e;
		}
	}

}
