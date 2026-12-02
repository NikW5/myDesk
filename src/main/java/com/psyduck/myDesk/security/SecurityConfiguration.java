
package com.psyduck.myDesk.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import com.psyduck.myDesk.benutzerschnittstelle.LoginView;
import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;

@Configuration
public class SecurityConfiguration {

    @Bean
    public SecurityContextRepository securityContextRepository() {

        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository)
            throws Exception {

        http.securityContext(context -> context
                .securityContextRepository(securityContextRepository)
        );

        http.sessionManagement(session -> session
                .sessionFixation(fixation -> fixation.changeSessionId())
        );

        http.csrf(csrf -> csrf
                .ignoringRequestMatchers("/guest-login")
        );

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/images/**").permitAll()
                .requestMatchers("/guest-login").permitAll()
        );

        http.with(
                VaadinSecurityConfigurer.vaadin(),
                vaadin -> vaadin.loginView(LoginView.class)
        );

        return http.build();
    }
}
