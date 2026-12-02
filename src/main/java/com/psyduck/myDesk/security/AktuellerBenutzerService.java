
package com.psyduck.myDesk.security;

import com.psyduck.myDesk.persistenz.Benutzer;
import com.vaadin.flow.spring.security.AuthenticationContext;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AktuellerBenutzerService {

    private final AuthenticationContext authenticationContext;

    public AktuellerBenutzerService(
            AuthenticationContext authenticationContext) {

        this.authenticationContext = authenticationContext;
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
