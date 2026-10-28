package com.utp.restacontrol.config;

import com.utp.restacontrol.model.Rol;
import com.utp.restacontrol.model.Usuario;
import com.utp.restacontrol.repository.RolRepository;
import com.utp.restacontrol.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.UUID;

@Configuration
public class BootstrapAdminConfig {

    @Bean
    CommandLineRunner crearAdministradorInicial(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            String username = System.getenv("BOOTSTRAP_ADMIN_USERNAME");
            String password = System.getenv("BOOTSTRAP_ADMIN_PASSWORD");

            if (username == null || username.isBlank()
                    || password == null || password.isBlank()) {
                System.out.println("Sin credenciales iniciales; no se crea administrador.");
                return;
            }

            if (usuarioRepository.findByUsername(username).isPresent()) {
                System.out.println("El usuario inicial ya existe.");
                return;
            }

            Rol rolAdmin = rolRepository.findByNombre("ROLE_ADMIN")
                    .orElseGet(() -> {
                        Rol rol = new Rol();
                        rol.setId(UUID.randomUUID());
                        rol.setNombre("ROLE_ADMIN");
                        return rolRepository.save(rol);
                    });

            Usuario admin = new Usuario();
            admin.setCodigo("ADM001");
            admin.setNombres("Administrador");
            admin.setApellidos("Sistema");
            admin.setUsername(username);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setRol("ROLE_ADMIN");
            admin.setActivo(true);
            admin.setFechaCreacion(LocalDateTime.now());
            admin.setFechaActualizacion(LocalDateTime.now());
            admin.setRoles(new HashSet<>());
            admin.getRoles().add(rolAdmin);

            usuarioRepository.save(admin);
            System.out.println("Administrador inicial creado correctamente.");
        };
    }
}
