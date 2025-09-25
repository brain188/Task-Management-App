package com.taskapp.task_management_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@Configuration
@ComponentScan(basePackages = "com.taskapp.task_management_app")
@EnableTransactionManagement
@EntityScan("com.taskapp.task_management_app.model")
@EnableJpaRepositories(basePackages = "com.taskapp.task_management_app.repository")
public class TaskManagementAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(TaskManagementAppApplication.class, args);
	}

}
