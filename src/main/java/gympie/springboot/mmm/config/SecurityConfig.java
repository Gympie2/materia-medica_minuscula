package gympie.springboot.mmm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            CredentialAwareAuthenticationFailureHandler failureHandler) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/", "/login", "/signup", "/sources", "/error", "/css/**", "/images/**", "/uploads/**", "/js/**", "/h2-console/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/herbs/**", "/remedies/**", "/api/herbs/**",
                                "/api/use-cases/**", "/api/recipes/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/admin/herbs/new").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/admin/herbs").hasRole("ADMIN")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/herbs/**", "/api/use-cases/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/herbs/**", "/api/use-cases/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/herbs/**", "/api/use-cases/**").hasRole("ADMIN")
                        .requestMatchers("/api/users/**").hasRole("ADMIN")
                        .requestMatchers("/api/recipes/**", "/api/notes/**").authenticated()
                        .anyRequest().authenticated())
                .formLogin(login -> login.loginPage("/login")
                        .failureHandler(failureHandler)
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .rememberMe(rememberMe -> rememberMe
                        .rememberMeParameter("remember-me")
                        .tokenValiditySeconds(30 * 24 * 60 * 60))
                .logout(logout -> logout.logoutSuccessUrl("/").permitAll())
                .exceptionHandling(exceptions -> exceptions.accessDeniedPage("/access-denied"))
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
