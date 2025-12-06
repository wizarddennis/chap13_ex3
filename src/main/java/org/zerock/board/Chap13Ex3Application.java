package org.zerock.board;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class Chap13Ex3Application {

	public static void main(String[] args) {
		SpringApplication.run(Chap13Ex3Application.class, args);
	}

}
