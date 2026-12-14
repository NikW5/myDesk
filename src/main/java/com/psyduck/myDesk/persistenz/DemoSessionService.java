
package com.psyduck.myDesk.persistenz;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DemoSessionService {

    private static final Duration INAKTIVITAETSDAUER =
            Duration.ofHours(24);

    private final DemoSessionRepository demoSessionRepository;

    public DemoSessionService(
            DemoSessionRepository demoSessionRepository) {

        this.demoSessionRepository = demoSessionRepository;
    }

    @Transactional
    public DemoSession erstelleSession() {

        Instant jetzt = Instant.now();

        DemoSession session = new DemoSession(
                jetzt,
                jetzt.plus(INAKTIVITAETSDAUER)
        );

        return demoSessionRepository.save(session);
    }

    @Transactional
    public boolean aktualisiereAktivitaet(UUID sessionId) {

        Optional<DemoSession> optionalSession =
                demoSessionRepository.findeMitSperre(sessionId);

        if (optionalSession.isEmpty()) {
            return false;
        }

        DemoSession session = optionalSession.get();

        Instant jetzt = Instant.now();

        if (!session.istGueltig(jetzt)) {
            session.markiereAlsAbgelaufen();
            return false;
        }

        session.aktualisiereAktivitaet(
                jetzt,
                jetzt.plus(INAKTIVITAETSDAUER)
        );

        return true;
    }

    @Transactional(readOnly = true)
    public Optional<DemoSession> findeSession(UUID sessionId) {

        return demoSessionRepository.findById(sessionId);
    }
}
