
package com.psyduck.myDesk.security;

import com.psyduck.myDesk.persistenz.DemoSession;
import com.psyduck.myDesk.persistenz.DemoSessionService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GastLoginController {

    private final SecurityContextRepository securityContextRepository;
    private final DemoSessionService demoSessionService;

    public GastLoginController(
            SecurityContextRepository securityContextRepository,
            DemoSessionService demoSessionService) {

        this.securityContextRepository = securityContextRepository;
        this.demoSessionService = demoSessionService;
    }

    @PostMapping("/guest-login")
    public ResponseEntity<Void> gastLogin(
            HttpServletRequest request,
            HttpServletResponse response) {

        // HTTP-Session erstellen bzw. verwenden
        request.getSession(true);

        // Schutz gegen Session-Fixation
        request.changeSessionId();

        // Neue, leere Demo-Session erstellen
        DemoSession demoSession = demoSessionService.erstelleSession();

        // Gast erhält seine individuelle Session-ID
        GastUserDetails gastUserDetails = new GastUserDetails(demoSession.getId());

        var authentication = new UsernamePasswordAuthenticationToken(
                        gastUserDetails,
                        null,
                        gastUserDetails.getAuthorities()
                );

        SecurityContext context = SecurityContextHolder.createEmptyContext();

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
