package be.kdg.programming5.zadanierekrutacyjnecslsoftware.test;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security.AuthenticatedUserPrincipal;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithSecurityContextFactory;

import java.util.List;
import java.util.UUID;

/**
 * Factory creating security context with {@link AuthenticatedUserPrincipal} from {@link WithMockCustomUser}.
 */
public class WithMockCustomUserSecurityContextFactory implements WithSecurityContextFactory<WithMockCustomUser> {

    @Override
    public SecurityContext createSecurityContext(WithMockCustomUser annotation) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        UUID ownerUuid = UUID.fromString(annotation.userId());
        AuthenticatedUserPrincipal principal = new AuthenticatedUserPrincipal(
                ownerUuid,
                annotation.username(),
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_" + annotation.role()))
        );
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                principal,
                "password",
                principal.getAuthorities()
        );
        context.setAuthentication(authentication);
        return context;
    }
}
