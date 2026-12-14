package com.psyduck.myDesk.persistenz;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psyduck.myDesk.security.AktuellerBenutzerService;

@Service
public class NachrichtService {

    private final NachrichtRepository nachrichtRepository;
    private final AnhangRepository anhangRepository;
    private final DemoSessionRepository demoSessionRepository;
    private final AktuellerBenutzerService aktuellerBenutzerService;

    public NachrichtService(
            NachrichtRepository nachrichtRepository,
            AnhangRepository anhangRepository,
            DemoSessionRepository demoSessionRepository,
            AktuellerBenutzerService aktuellerBenutzerService) {
        this.nachrichtRepository = nachrichtRepository;
        this.anhangRepository = anhangRepository;
        this.demoSessionRepository = demoSessionRepository;
        this.aktuellerBenutzerService = aktuellerBenutzerService;
    }

    // Bestehende Funktionen für reguläre Benutzer
    public List<Nachricht> getNachrichten(Benutzer empfaenger) {
        return nachrichtRepository.findByEmpfaenger(empfaenger);
    }

    public List<Nachricht> getGesendeteNachrichten(Benutzer absender) {
        if (absender == null) return List.of();
        return nachrichtRepository.findByAbsender(absender);
    }

    public boolean hatNeueNachricht(Benutzer empfaenger) {
        return nachrichtRepository.countByEmpfaengerAndGelesenFalse(empfaenger) > 0;
    }

    public long getAnzahlUngeleseneNachrichten(Benutzer empfaenger) {
        return nachrichtRepository.countByEmpfaengerAndGelesenFalse(empfaenger);
    }

    public Nachricht speichern(Benutzer absender, Benutzer empfaenger, String titel, String inhalt) {
        Nachricht nachricht = new Nachricht(absender, empfaenger, titel, inhalt, LocalDateTime.now());
        return nachrichtRepository.save(nachricht);
    }

    // Gast: persönliches Postfach, Absender und Empfänger sind die Demo-Session selbst.
    @Transactional
    public Nachricht speichernDemo(String titel, String inhalt, List<Anhang> anhaenge) {
        UUID sessionId = aktuellerBenutzerService.getAktiveDemoSessionId();
        DemoSession session = demoSessionRepository.findById(sessionId)
                .orElseThrow(() -> new AccessDeniedException("Demo-Session nicht gefunden."));

        Nachricht nachricht = new Nachricht(null, null, titel, inhalt, LocalDateTime.now());
        nachricht.setDemoSession(session);
        if (anhaenge != null) {
            for (Anhang anhang : anhaenge) nachricht.addAnhang(anhang);
        }
        return nachrichtRepository.save(nachricht);
    }

    @Transactional(readOnly = true)
    public List<Nachricht> getDemoNachrichten() {
        UUID sessionId = aktuellerBenutzerService.getAktiveDemoSessionId();
        return nachrichtRepository.findByDemoSession_Id(sessionId);
    }

    @Transactional(readOnly = true)
    public long getAnzahlUngeleseneDemoNachrichten() {
        UUID sessionId = aktuellerBenutzerService.getAktiveDemoSessionId();
        return nachrichtRepository.countByDemoSession_IdAndGelesenFalse(sessionId);
    }

    @Transactional
    public void alsGelesenMarkieren(Nachricht nachricht) {
        Nachricht eigene = getEigeneNachricht(nachricht.getId());
        eigene.setGelesen(true);
        nachrichtRepository.save(eigene);
    }

    @Transactional(readOnly = true)
    public Nachricht getEigeneNachricht(Integer id) {
        if (aktuellerBenutzerService.istGast()) {
            UUID sessionId = aktuellerBenutzerService.getAktiveDemoSessionId();
            return nachrichtRepository.findByIdAndDemoSession_Id(id, sessionId)
                    .orElseThrow(() -> new AccessDeniedException("Zugriff auf diese Nachricht nicht erlaubt."));
        }

        Benutzer benutzer = aktuellerBenutzerService.getAktuellerBenutzer();
        if (benutzer == null) throw new AccessDeniedException("Keine gültige Anmeldung vorhanden.");
        return nachrichtRepository.findByIdAndEmpfaenger(id, benutzer)
                .or(() -> nachrichtRepository.findByIdAndAbsender(id, benutzer))
                .orElseThrow(() -> new AccessDeniedException("Zugriff auf diese Nachricht nicht erlaubt."));
    }

    @Transactional(readOnly = true)
    public Anhang getAnhangFuerAktuellenBenutzer(Integer anhangId) {
        Anhang anhang = anhangRepository.findById(anhangId)
                .orElseThrow(() -> new AccessDeniedException("Anhang nicht gefunden."));
        Nachricht nachricht = anhang.getNachricht();
        if (nachricht == null) throw new AccessDeniedException("Anhang ist keiner Nachricht zugeordnet.");

        if (aktuellerBenutzerService.istGast()) {
            UUID sessionId = aktuellerBenutzerService.getAktiveDemoSessionId();
            if (nachricht.getDemoSession() == null || !sessionId.equals(nachricht.getDemoSession().getId())) {
                throw new AccessDeniedException("Zugriff auf diesen Anhang nicht erlaubt.");
            }
        } else {
            Benutzer benutzer = aktuellerBenutzerService.getAktuellerBenutzer();
            if (benutzer == null) throw new AccessDeniedException("Keine gültige Anmeldung vorhanden.");
            boolean absender = nachricht.getAbsender() != null && benutzer.getId().equals(nachricht.getAbsender().getId());
            boolean empfaenger = nachricht.getEmpfaenger() != null && benutzer.getId().equals(nachricht.getEmpfaenger().getId());
            if (!absender && !empfaenger) throw new AccessDeniedException("Zugriff auf diesen Anhang nicht erlaubt.");
        }
        return anhang;
    }

    public Nachricht getNachrichtFürEmpfaenger(Integer id, Benutzer empfaenger) {
        return nachrichtRepository.findByIdAndEmpfaenger(id, empfaenger).orElse(null);
    }
}
