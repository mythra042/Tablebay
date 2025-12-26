package fr.univartois.cril.tablebay.authentication;

import java.util.Optional;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import fr.univartois.cril.tablebay.entities.user.User;
import fr.univartois.cril.tablebay.repositories.user.UserRepository;

@Service
public class AuthenticationService {

    private UserRepository utilisateurRepository;

    private AuthenticationManager authManager;

    private PasswordEncoder passwordEncoder;

    public AuthenticationService(UserRepository utilisateurRepository,
            AuthenticationManager authManager, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.authManager = authManager;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(User utilisateur) {
        return utilisateurRepository.save(utilisateur);
    }

    public Optional<User> authenticate(String nom, String motDePasse) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(nom, motDePasse));
        return utilisateurRepository.findByUsername(nom);
    }

    /**
     * @param user
     */
    public void authenticate(User user) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));
    }

}
