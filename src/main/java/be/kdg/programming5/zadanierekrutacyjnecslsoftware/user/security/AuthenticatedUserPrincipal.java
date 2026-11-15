package be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.domain.UserId;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.UUID;

/**
 * Spring Security principal for the authenticated user.
 *
 * <p>This is not a domain user. It adapts the persisted user record to
 * {@link UserDetails} and carries the database id needed by controllers to
 * load only the current user's messages.</p>
 */
@NullMarked
@RequiredArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
public final class AuthenticatedUserPrincipal implements UserDetails {
    @Getter
    @ToString.Include
    @NonNull
    private final UUID id;

    @ToString.Include
    @NonNull
    private final String username;

    @NonNull
    private final String encodedPassword;

    @NonNull
    private final Collection<? extends GrantedAuthority> authorities;

    public UserId getUserId() {
        return UserId.of(id);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return encodedPassword;
    }

    @Override
    public String getUsername() {
        return username;
    }
}
