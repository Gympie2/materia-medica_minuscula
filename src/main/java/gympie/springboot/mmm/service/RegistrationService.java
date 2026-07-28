package gympie.springboot.mmm.service;

import gympie.springboot.mmm.dto.RegistrationForm;
import gympie.springboot.mmm.entity.AppUser;
import gympie.springboot.mmm.entity.Role;
import gympie.springboot.mmm.exception.RegistrationException;
import gympie.springboot.mmm.repository.AppUserRepository;
import java.util.Locale;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(RegistrationForm form) {
        String username = form.getUsername().trim();
        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new RegistrationException("That username is already in use.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new RegistrationException("That email address is already registered.");
        }
        userRepository.save(new AppUser(username, email, passwordEncoder.encode(form.getPassword()),
                form.getDisplayName().trim(), Set.of(Role.USER)));
    }
}
