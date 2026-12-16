package com.ngay3.Ngay3;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.ngay3.Ngay3.entity.User;
import com.ngay3.Ngay3.repository.UserRepository;

@SpringBootApplication
public class Ngay3Application {

	public static void main(String[] args) {
		SpringApplication.run(Ngay3Application.class, args);
	}

	@Bean
	CommandLineRunner initData(UserRepository userRepository) {
		return args -> userRepository.saveAll(User.sampleUsers());
	}
}
