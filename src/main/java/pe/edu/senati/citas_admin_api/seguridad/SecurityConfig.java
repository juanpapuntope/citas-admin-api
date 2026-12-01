package pe.edu.senati.citas_admin_api.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import pe.edu.senati.citas_admin_api.roles.repository.RolRepository;
import pe.edu.senati.citas_admin_api.usuarios.repository.UsuarioRepository;

/** VERSIÓN 1 (temporal): autenticación básica (correo y contraseña en cada petición). */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Cómo encuentra Spring Security a un usuario: por correo, en la tabla usuarios. */
    @Bean
    public UserDetailsService usuariosDeLaBase(UsuarioRepository usuarios, RolRepository roles) {
        return email -> usuarios.findByEmail(email)
                .map(u -> User.withUsername(u.getEmail())
                        .password(u.getPassword()) // el hash BCrypt
                        .roles(u.getRol() != null ? u.getRol().getNombre() : (u.getRolId() != null ? roles.findById(u.getRolId()).map(r -> r.getNombre()).orElse("") : ""))
                        .disabled(!Boolean.TRUE.equals(u.getActivo()))
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("No existe " + email));
    }

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // API REST sin formularios ni cookies
                .httpBasic(Customizer.withDefaults()) // Authorization: Basic base64(correo:clave)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/error", "/api/auth/login").permitAll()
                        .requestMatchers("/api/**").hasRole("ADMIN")
                        .anyRequest().authenticated());
        return http.build();
    }
}
