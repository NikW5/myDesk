package com.psyduck.myDesk.security;

import java.util.UUID;

import com.psyduck.myDesk.persistenz.Benutzer;
import com.psyduck.myDesk.persistenz.DemoSessionService;
import com.vaadin.flow.spring.security.AuthenticationContext;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AktuellerBenutzerService {

    private final AuthenticationContext authenticationContext;
    private final DemoSessionService demoSessionService;

    public AktuellerBenutzerService(
            AuthenticationContext authenticationContext,
            DemoSessionService demoSessionService) {

        this.authenticationContext = authenticationContext;
        this.demoSessionService = demoSessionService;
    }

    public Benutzer getAktuellerBenutzer() {

        if (istGast()) {
            return null;
        }

        return authenticationContext
                .getAuthenticatedUser(MyDeskUserDetails.class)
                .map(MyDeskUserDetails::getBenutzer)
                .orElse(null);
    }

    public UUID getAktiveDemoSessionId() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal()
                        instanceof GastUserDetails gastUserDetails)) {

            throw new AccessDeniedException(
                    "Keine gültige Demo-Anmeldung."
            );
        }

        UUID sessionId = gastUserDetails.getDemoSessionId();

        if (!demoSessionService.aktualisiereAktivitaet(sessionId)) {
            throw new AccessDeniedException(
                    "Die Demo-Session ist abgelaufen."
            );
        }

        return sessionId;
    }

    public boolean istGast() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority()
                                        .equals("ROLE_GUEST")
                        );
    }

    public boolean istAngemeldet() {
        return getAktuellerBenutzer() != null || istGast();
    }

    public void abmelden() {
        authenticationContext.logout();
    }
}