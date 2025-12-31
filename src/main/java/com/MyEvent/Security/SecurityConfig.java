package  com.MyEvent.Security;

import com.MyEvent.PublicViews.ui.LoginView;
import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AndRequestMatcher;

@EnableWebSecurity
@Configuration
class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Configure Vaadin's security using VaadinSecurityConfigurer
        http.with(VaadinSecurityConfigurer.vaadin(), configurer -> {
            configurer.loginView(LoginView.class);
        });
        http.formLogin( form -> form.successHandler(
                (request, response, authentication) -> {
                    var authorities = authentication.getAuthorities();

                    String targetUrl = "/";

                    if(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))){
                        targetUrl = "/admin/dashboard";
                    } else if(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ORGANIZER"))){
                        targetUrl = "/organizer/dashboard";
                    } else {
                        targetUrl = "/dashboard";
                    }

                    response.sendRedirect(targetUrl);
                })
        );

        http.with(VaadinSecurityConfigurer.vaadin(), configurer -> {
            configurer.loginView(LoginView.class, "/");
        });

        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers("/h2-console/**").permitAll();
        });

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
}