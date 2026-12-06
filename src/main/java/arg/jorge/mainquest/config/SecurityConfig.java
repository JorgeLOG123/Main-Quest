package arg.jorge.mainquest.config;

import arg.jorge.mainquest.Enums.Rol;
import arg.jorge.mainquest.controllers.*;
import arg.jorge.mainquest.controllers.admins.AdminWebController;
import arg.jorge.mainquest.controllers.rest.BaseAPIController;
import arg.jorge.mainquest.controllers.rest.JugadorAPI;
import arg.jorge.mainquest.controllers.rest.LoginAPI;
import arg.jorge.mainquest.security.filters.JWTAuthorizationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Autowired
    private JWTAuthorizationFilter jwtFilter;


    @Bean
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {

        return http
                .securityMatcher(BaseAPIController.BASE_URL + "/**")
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(request -> request
                        .requestMatchers(LoginAPI.LOGIN_URL, JugadorAPI.SAVE_JUGADORES_URL).permitAll()
                        .anyRequest().authenticated())
                .csrf(csrf -> csrf.disable())
                .addFilterAfter(this.jwtFilter, BasicAuthenticationFilter.class)
                .build();

    }

    @Bean
    public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {

        return http
                .securityMatcher(BaseWebController.BASE_URL + "/**")
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .exceptionHandling(ex -> ex.accessDeniedHandler(accessDeniedHandler()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**").permitAll()
                        .requestMatchers("/").permitAll()
                        .requestMatchers(HomeWebController.HOME_URL, GameWebController.GAME_AS_GUEST_URL).permitAll()
                        .requestMatchers(LoginWebController.LOGIN_URL, LoginWebController.SIGN_IN_URL).permitAll()
                        .requestMatchers(RegistracionWebController.REGISTRACION_URL).permitAll()
                        .requestMatchers(AdminWebController.ADMIN_URL + "/**").hasAnyRole(Rol.ADMINISTRADOR.name(), Rol.ARBITRO.name())
                        .anyRequest().authenticated())
                .formLogin(page -> page.loginPage(LoginWebController.SIGN_IN_URL))
                .build();
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.sendRedirect(LoginWebController.SIGN_IN_URL);
        };
    }


}