package com.real_estate.main;

import com.real_estate.main.models.entities.User;
import com.real_estate.main.models.enums.Role;
import com.real_estate.main.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@RequiredArgsConstructor
public class Main implements CommandLineRunner {
	private final PasswordEncoder passwordEncoder;
	private final UserRepository userRepository;
	private final UserDetailsService userDetailsService;
	public static void main(String[] args) {
		SpringApplication.run(Main.class, args);
	}

	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}

	@Override
	public void run(String... args) throws Exception {
		createAdmin();
	}

	private void createAdmin(){
		String email = "admin@gmail.com";

		try {
			userDetailsService.loadUserByUsername(email);
		}
		catch (Exception e){
			User user = User.builder()
					.email(email)
					.password(passwordEncoder.encode("admin"))
					.fullName("Adminov admin")
					.phoneNumber("+996777887799")
					.role(Role.ADMIN)
					.build();

			userRepository.save(user);
		}
	}
}
