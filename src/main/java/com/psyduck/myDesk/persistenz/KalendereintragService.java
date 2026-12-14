package com.psyduck.myDesk.persistenz;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psyduck.myDesk.security.AktuellerBenutzerService;

@Service
@Transactional
public class KalendereintragService {

    private final KalendereintragRepository repository;
    private final DemoSessionRepository demoSessionRepository;
    private final AktuellerBenutzerService aktuellerBenutzerService;

    public KalendereintragService(KalendereintragRepository repository,
            DemoSessionRepository demoSessionRepository,
            AktuellerBenutzerService aktuellerBenutzerService) {

        this.repository = repository;
        this.demoSessionRepository = demoSessionRepository;
        this.aktuellerBenutzerService = aktuellerBenutzerService;
    }

    public List<Kalendereintrag> getEigeneEintraege() {

        if (aktuellerBenutzerService.istGast()) {
            UUID sessionId =
                    aktuellerBenutzerService.getAktiveDemoSessionId();

            return repository.findByDemoSession_Id(sessionId);
        }

        Benutzer benutzer =
                aktuellerBenutzerService.getAktuellerBenutzer();

        if (benutzer == null) {
            return List.of();
        }

        return repository.findByBenutzer(benutzer);
    }

    public Kalendereintrag getEigenerEintrag(Integer id) {
        return findeEigenenEintrag(id);
    }

    public Kalendereintrag speichern(Kalendereintrag eintrag) {

        pruefeEintrag(
                eintrag.getTitel(),
                eintrag.getDatum(),
                eintrag.getStartzeit(),
                eintrag.getEndzeit()
        );

        if (aktuellerBenutzerService.istGast()) {

            UUID sessionId =
                    aktuellerBenutzerService.getAktiveDemoSessionId();

            DemoSession session = demoSessionRepository
                    .findById(sessionId)
                    .orElseThrow(() -> new AccessDeniedException(
                            "Demo-Session nicht gefunden."
                    ));

            eintrag.setBenutzer(null);
            eintrag.setDemoSession(session);

        } else {

            Benutzer benutzer =
                    aktuellerBenutzerService.getAktuellerBenutzer();

            if (benutzer == null) {
                throw new AccessDeniedException(
                        "Keine gültige Anmeldung vorhanden."
                );
            }

            eintrag.setBenutzer(benutzer);
            eintrag.setDemoSession(null);
        }

        return repository.save(eintrag);
    }

    public Kalendereintrag aktualisieren(
            Integer id,
            String titel,
            String beschreibung,
            LocalDate datum,
            LocalTime startzeit,
            LocalTime endzeit) {

        Kalendereintrag eintrag = findeEigenenEintrag(id);

        pruefeEintrag(titel, datum, startzeit, endzeit);

        eintrag.setTitel(titel.trim());
        eintrag.setBeschreibung(
                beschreibung == null || beschreibung.isBlank()
                        ? null
                        : beschreibung.trim()
        );
        eintrag.setDatum(datum);
        eintrag.setStartzeit(startzeit);
        eintrag.setEndzeit(endzeit);

        return repository.save(eintrag);
    }

    public void loeschen(Integer id) {

        Kalendereintrag eintrag = findeEigenenEintrag(id);
        repository.delete(eintrag);
    }

    private Kalendereintrag findeEigenenEintrag(Integer id) {

        if (aktuellerBenutzerService.istGast()) {

            UUID sessionId =
                    aktuellerBenutzerService.getAktiveDemoSessionId();

            return repository
                    .findByIdAndDemoSession_Id(id, sessionId)
                    .orElseThrow(() -> new AccessDeniedException(
                            "Zugriff auf diesen Kalendereintrag nicht erlaubt."
                    ));
        }

        Benutzer benutzer =
                aktuellerBenutzerService.getAktuellerBenutzer();

        if (benutzer == null) {
            throw new AccessDeniedException(
                    "Keine gültige Anmeldung vorhanden."
            );
        }

        return repository.findByIdAndBenutzer(id, benutzer)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Kalendereintrag wurde nicht gefunden."
                ));
    }

    private void pruefeEintrag(
            String titel,
            LocalDate datum,
            LocalTime startzeit,
            LocalTime endzeit) {

        if (titel == null || titel.isBlank()) {
            throw new IllegalArgumentException(
                    "Der Titel darf nicht leer sein."
            );
        }

        if (datum == null) {
            throw new IllegalArgumentException(
                    "Das Datum muss angegeben werden."
            );
        }

        if ((startzeit == null) != (endzeit == null)) {
            throw new IllegalArgumentException(
                    "Start- und Endzeit müssen gemeinsam angegeben werden."
            );
        }

        if (startzeit != null && !endzeit.isAfter(startzeit)) {
            throw new IllegalArgumentException(
                    "Die Endzeit muss nach der Startzeit liegen."
            );
        }
    }
}