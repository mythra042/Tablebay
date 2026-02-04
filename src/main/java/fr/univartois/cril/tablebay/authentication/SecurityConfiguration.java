
package fr.univartois.cril.tablebay.authentication;

import static fr.univartois.cril.tablebay.entities.user.Permission.CREATE_CALENDAR_WEEK;
import static fr.univartois.cril.tablebay.entities.user.Permission.CREATE_COURSE;
import static fr.univartois.cril.tablebay.entities.user.Permission.CREATE_ROOM;
import static fr.univartois.cril.tablebay.entities.user.Permission.CREATE_STUDENT_GROUP;
import static fr.univartois.cril.tablebay.entities.user.Permission.CREATE_TEACHER;
import static fr.univartois.cril.tablebay.entities.user.Permission.CREATE_USER;
import static fr.univartois.cril.tablebay.entities.user.Permission.EDIT_COURSE;
import static fr.univartois.cril.tablebay.entities.user.Permission.EDIT_ROOM;
import static fr.univartois.cril.tablebay.entities.user.Permission.EDIT_STUDENT_GROUP;
import static fr.univartois.cril.tablebay.entities.user.Permission.EDIT_TEACHER;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import fr.univartois.cril.tablebay.services.user.LogoutService;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    private LogoutService logoutService;

    private AuthenticationProvider authenticationProvider;

    private JwtAuthenticationFilter jwtFilter;

    public SecurityConfiguration(JwtAuthenticationFilter jwtFilter,
            AuthenticationProvider authenticationProvider,
            LogoutService logoutService) {
        this.authenticationProvider = authenticationProvider;
        this.jwtFilter = jwtFilter;
        this.logoutService = logoutService ;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(r -> r.requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "swagger-ui/**").permitAll()
                        .requestMatchers(POST, "/api/course").hasAnyAuthority(CREATE_COURSE.name())
                        .requestMatchers(DELETE, "/api/course/**").hasAnyAuthority(EDIT_COURSE.name())
                        .requestMatchers(POST, "/api/group").hasAnyAuthority(CREATE_STUDENT_GROUP.name())
                        .requestMatchers(DELETE, "/api/group/**").hasAnyAuthority(EDIT_STUDENT_GROUP.name())
                        .requestMatchers(POST, "/api/room").hasAnyAuthority(CREATE_ROOM.name())
                        .requestMatchers(PUT, "/api/room").hasAnyAuthority(EDIT_ROOM.name())
                        .requestMatchers(DELETE, "/api/room/**").hasAnyAuthority(EDIT_ROOM.name())
                        .requestMatchers(POST, "/api/teacher").hasAnyAuthority(CREATE_TEACHER.name())
                        .requestMatchers(DELETE, "/api/teacher/**").hasAnyAuthority(EDIT_TEACHER.name())
                        .requestMatchers(POST, "/api/user").hasAnyAuthority(CREATE_USER.name())
                        .requestMatchers(POST, "/api/week/**").hasAnyAuthority(CREATE_CALENDAR_WEEK.name())
                        .anyRequest().authenticated())
                .logout(logout -> logout.logoutUrl("/api/auth/logout")
                        .addLogoutHandler(logoutService)
                        .logoutSuccessHandler((req, resp, auth) -> SecurityContextHolder.clearContext()))

                .build();
    }

}
