package com.tiny.netmodel.matrixlink.backendmvc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MatrixLinkBackendMvcApplication {

	public static void main(String[] args) {

//		SpringApplication.run(MatrixLinkBackendMvcApplication.class, args);

		// 打印 Java 版本，验证环境
		System.out.println("=========================================");
		System.out.println("Matrix MVC Backend Started!");
		System.out.println("Java Version: " + System.getProperty("java.version"));
		System.out.println("Spring Boot Version: " + org.springframework.boot.SpringBootVersion.getVersion());
		System.out.println("=========================================");

		SpringApplication.run(MatrixLinkBackendMvcApplication.class, args);
	}

}
