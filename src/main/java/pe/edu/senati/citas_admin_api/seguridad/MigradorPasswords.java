package pe.edu.senati.citas_admin_api.seguridad;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.edu.senati.citas_admin_api.usuarios.entity.Usuario;
import pe.edu.senati.citas_admin_api.usuarios.repository.UsuarioRepository;

/**
 * Se ejecuta UNA vez cada vez que arranca la API.
 * Cifra con BCrypt las contraseñas que todavía estén en texto plano.
 * Un hash de BCrypt siempre empieza con "$2": esas ya están cifradas y no se tocan.
 */
@Component
public class MigradorPasswords implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public MigradorPasswords(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        int cifradas = 0;
        for (Usuario u : usuarios.findAll()) {
            if (!u.getPassword().startsWith("$2")) {
                u.setPassword(encoder.encode(u.getPassword())); // "Clave123" -> "$2a$10$..."
                usuarios.save(u);
                cifradas++;
            }
        }
        System.out.println("MigradorPasswords: " + cifradas + " contraseñas cifradas con BCrypt");
    }
}
