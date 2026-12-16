package com.controleFinanceiro.financeiro.config;

import com.controleFinanceiro.financeiro.usuario.Usuario;
import com.controleFinanceiro.financeiro.usuario.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UsuariosIniciais implements CommandLineRunner {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public UsuariosIniciais(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, Environment environment) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }
    @Override
    public void run(String... args) throws Exception {
        for(int i=1; i<=2;i++){
            String base = "app.usuario"+i+".";
            String email = environment.getRequiredProperty(base+"email");
            if (usuarioRepository.findByEmail(email).isEmpty()) {
                usuarioRepository.save(new Usuario(environment.getRequiredProperty(base + "nome"), email,
                        passwordEncoder.encode(environment.getRequiredProperty(base + "senha"))));
            }

        }
    }
}
