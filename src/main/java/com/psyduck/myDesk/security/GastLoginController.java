
package com.psyduck.myDesk.security;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GastLoginController {

    private final SecurityContextRepository securityContextRepository;

    public GastLoginController(
            SecurityContextRepository securityContextRepository) {

        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/guest-login")
    public ResponseEntity<Void> gastLogin(
            HttpServletRequest request,
            HttpServletResponse response) {

        // Neue bzw. bestehende HTTP-Session verwenden
        request.getSession(true);

        // Schutz gegen Session-Fixation
        request.changeSessionId();

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "guest",
                        null,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_GUEST")
                        )
                );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(
                context,
                request,
                response
        );

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }
}
