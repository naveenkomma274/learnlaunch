package com.learnlaunch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * LearnLaunch — Learning & Career Development Platform
 *
 * Modules:
 *  - User Auth & Profiles (Learner / Mentor / Admin)
 *  - Courses & Learning Paths
 *  - Skills & Certifications Tracking
 *  - Jobs / Internship Board & Applications
 *
 * Run with: mvn spring-boot:run -Dspring-boot.run.profiles=dev
 * H2 Console:  http://localhost:8080/h2-console
 * Swagger UI:  http://localhost:8080/swagger-ui.html
 */

@SpringBootApplication
public class LearnLaunchApplication {

	public static void main(String[] args) {
		SpringApplication.run(LearnLaunchApplication.class, args);
	}

}
