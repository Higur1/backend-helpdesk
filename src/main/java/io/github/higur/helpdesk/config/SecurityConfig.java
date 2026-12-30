package io.github.higur.helpdesk.config;

import io.github.higur.helpdesk.security.AuthRateLimitFilter;
import io.github.higur.helpdesk.security.JWTAuthenticationFilter;
import io.github.higur.helpdesk.security.JWTAuthorizationFilter;
import io.github.higur.helpdesk.security.JWTUtils;
import io.github.higur.helpdesk.security.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final Environment env;
    private final JWTUtils jwtUtils;
    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(Environment env, JWTUtils jwtUtils, CustomUserDetailsService customUserDetailsService) {
        this.env = env;
        this.jwtUtils = jwtUtils;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Value("${cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        boolean testProfile = Arrays.asList(env.getActiveProfiles()).contains("test");
        if (testProfile) {
            http.headers().frameOptions().disable();
        }

        http.cors().and().csrf().disable();
        http.addFilterBefore(new AuthRateLimitFilter(), JWTAuthenticationFilter.class);
        http.addFilter(new JWTAuthenticationFilter(authenticationManager(), jwtUtils));
        http.addFilter(new JWTAuthorizationFilter(authenticationManager(), jwtUtils, customUserDetailsService));
        if (testProfile) {
            // The H2 console only exists in the test profile, so it is only
            // public there. Other profiles require authentication for it too.
            http.authorizeRequests()
                    .antMatchers(HttpMethod.GET, "/actuator/health", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                    .antMatchers(HttpMethod.POST, "/auth/forgot-password", "/auth/reset-password", "/auth/accept-invite", "/auth/confirm-email-change").permitAll()
                    .antMatchers("/h2-console/**").permitAll()
                    .anyRequest().authenticated();
        } else {
            http.authorizeRequests()
                    .antMatchers(HttpMethod.GET, "/actuator/health", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                    .antMatchers(HttpMethod.POST, "/auth/forgot-password", "/auth/reset-password", "/auth/accept-invite", "/auth/confirm-email-change").permitAll()
                    .anyRequest().authenticated();
        }

        http.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(customUserDetailsService).passwordEncoder(bCryptPasswordEncoder());
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(Arrays.asList("POST", "GET", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        configuration.setExposedHeaders(Arrays.asList("Authorization"));
        final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
