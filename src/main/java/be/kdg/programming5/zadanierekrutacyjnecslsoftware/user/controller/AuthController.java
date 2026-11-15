package be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.controller;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.controller.dto.AuthRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.controller.dto.AuthUserResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security.DatabaseUserDetailsService;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security.LoginAttemptRateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication", description = "Endpoints for user session management")
@RestController
@RequestMapping(path = "/api/auth", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final LoginAttemptRateLimiter loginAttemptRateLimiter;

    @Operation(summary = "Login", description = "Authenticates credentials and establishes a user session")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authenticated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "429", description = "Too many login attempts")
    })
    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public AuthUserResponse login(
            @Valid @RequestBody AuthRequest credentials,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        return authenticate(credentials, request, response);
    }

    @Operation(summary = "Logout", description = "Invalidates the current session and clears security context")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Logged out successfully")
    })
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    private AuthUserResponse authenticate(
            AuthRequest credentials,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String username = DatabaseUserDetailsService.normalizeUsername(credentials.username());
        String remoteAddress = request.getRemoteAddr();

        loginAttemptRateLimiter.ensureLoginAllowed(username, remoteAddress);

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            username,
                            credentials.password()
                    )
            );
        } catch (BadCredentialsException exception) {
            loginAttemptRateLimiter.recordFailedLogin(username, remoteAddress);
            throw exception;
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        loginAttemptRateLimiter.recordSuccessfulLogin(username, remoteAddress);
        return new AuthUserResponse(authentication.getName());
    }
}
