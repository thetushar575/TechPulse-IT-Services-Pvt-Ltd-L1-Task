package com.wallet.system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.wallet.system.security.JwtFilter;
import com.wallet.system.security.JwtUtil;

@Configuration
public class SecurityConfig {
	private final JwtUtil jwtUtil;
	public SecurityConfig(JwtUtil jwtUtil) {
		this.jwtUtil=jwtUtil;
		
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

	    http.csrf(csrf -> csrf.disable())
	        .authorizeHttpRequests(auth -> auth
	            .requestMatchers("/auth/**", "/h2-console/**").permitAll()
	            .requestMatchers("/admin/**").hasRole("ADMIN")
	            .anyRequest().authenticated()
	        )
	        .addFilterBefore(new JwtFilter(jwtUtil),
	                UsernamePasswordAuthenticationFilter.class)
	        .headers(headers -> headers.frameOptions(frame -> frame.disable()));

	    return http.build();
	}

}
