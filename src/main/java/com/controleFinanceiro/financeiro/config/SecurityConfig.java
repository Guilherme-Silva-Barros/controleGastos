package com.controleFinanceiro.financeiro.config;

import com.controleFinanceiro.financeiro.usuario.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http)throws Exception {
        http
                .authorizeHttpRequests(a->a
                        .requestMatchers("/login", "/app.css").permitAll()
                        .anyRequest().authenticated())
                .formLogin(f->f
                        .loginPage("/login")
                        .defaultSuccessUrl("/painel", true))
                .logout(l->l.logoutSuccessUrl("/login?logout"));
        return http.build();
    }
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    UserDetailsService userDetailsService(UsuarioRepository repository) {
        return email ->repository.findByEmail(email)
                .map(u->
                        User.withUsername(u.getEmail()).password(u.getSenha()).roles("USER").build())
                .orElseThrow(()->new UsernameNotFoundException("Usuário não encontrado!"));
    }
}
