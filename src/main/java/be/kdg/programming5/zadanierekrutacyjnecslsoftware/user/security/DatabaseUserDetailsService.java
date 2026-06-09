package be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.persistence.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * Loads seeded application users for Spring Security authentication.
 *
 * <p>Usernames are normalized in one place so login and lookup use the same
 * lowercase, trimmed value. The app does not use role checks, so principals are
 * created with an empty authority list.</p>
 */
@Service
@NullMarked
@RequiredArgsConstructor
public class DatabaseUserDetailsService implements UserDetailsService {
    private final AppUserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        return userRepository.findByUsername(normalizeUsername(username))
                .map(user -> new AuthenticatedUserPrincipal(
                        user.getId(),
                        user.getUsername(),
                        user.getPasswordHash(),
                        List.<GrantedAuthority>of()
                ))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    public static String normalizeUsername(@Nullable String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}
