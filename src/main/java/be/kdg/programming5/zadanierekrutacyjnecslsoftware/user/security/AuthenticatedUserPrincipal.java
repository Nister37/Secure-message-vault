package be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security;

import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@NullMarked
public final class AuthenticatedUserPrincipal implements UserDetails {
    private static final List<GrantedAuthority> AUTHORITIES =
            List.of(new SimpleGrantedAuthority("ROLE_USER"));

    private final UUID id;
    private final String username;
    private final String encodedPassword;

    public AuthenticatedUserPrincipal(UUID id, String username, String encodedPassword) {
        this.id = Objects.requireNonNull(id);
        this.username = Objects.requireNonNull(username);
        this.encodedPassword = Objects.requireNonNull(encodedPassword);
    }

    public UUID id() {
        return id;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return AUTHORITIES;
    }

    @Override
    public String getPassword() {
        return encodedPassword;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String toString() {
        return "AuthenticatedUserPrincipal{" +
                "id=" + id +
                ", username='" + username + '\'' +
                '}';
    }
}
