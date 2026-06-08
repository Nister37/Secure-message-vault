package be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.controller;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.controller.dto.CsrfTokenResponse;
import org.springframework.http.MediaType;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/csrf", produces = MediaType.APPLICATION_JSON_VALUE)
public class CsrfController {

    @GetMapping
    public CsrfTokenResponse csrf(CsrfToken csrfToken) {
        return new CsrfTokenResponse(
                csrfToken.getHeaderName(),
                csrfToken.getToken()
        );
    }
}
