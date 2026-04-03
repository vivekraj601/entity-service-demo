// package com.recvue.portal.config;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// import org.springframework.security.web.SecurityFilterChain;

// @Configuration
// @EnableWebSecurity
// public class SecurityFilter {

//   @Bean
//   public SecurityFilterChain localSecurityFilterChain(HttpSecurity http) throws Exception {
//     return http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
//         .csrf(csrf -> csrf.disable()) // optional, for Postman/curl POST/PUT/DELETE
//         .oauth2ResourceServer(oauth2 -> oauth2.disable()) // skip JWT validation
//         .build();
//   }
// }
