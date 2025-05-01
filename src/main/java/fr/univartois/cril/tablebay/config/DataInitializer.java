package fr.univartois.cril.tablebay.config;

import fr.univartois.cril.tablebay.model.user.User;
import fr.univartois.cril.tablebay.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User(
                    "admin",
                    passwordEncoder.encode("admin"),
                    "ROLE_ADMIN"
                );
                userRepository.save(admin);
                System.out.println("✔ Utilisateur admin/admin créé.");
            }
    
            if (userRepository.findByUsername("user").isEmpty()) {
                User simpleUser = new User(
                    "user",
                    passwordEncoder.encode("user"),
                    "ROLE_USER"
                );
                userRepository.save(simpleUser);
                System.out.println("✔ Utilisateur user/user créé.");
            }
        };
    }
    
}
