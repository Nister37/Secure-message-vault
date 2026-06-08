package be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.persistence.AppUserRepository;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@NullMarked
public class DatabaseUserDetailsService implements UserDetailsService {
    private final AppUserRepository userRepository;

    public DatabaseUserDetailsService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return userRepository.findByUsername(normalizeUsername(username))
                .map(user -> new AuthenticatedUser(
                        user.getId(),
                        user.getUsername(),
                        user.getPasswordHash()
                ))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    public static String normalizeUsername(@Nullable String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}
