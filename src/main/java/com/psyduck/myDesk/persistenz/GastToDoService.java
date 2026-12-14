package com.psyduck.myDesk.persistenz;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psyduck.myDesk.security.AktuellerBenutzerService;

@Service
public class GastToDoService {

    private final ToDoRepository toDoRepository;
    private final DemoSessionRepository demoSessionRepository;
    private final AktuellerBenutzerService aktuellerBenutzerService;

    public GastToDoService(
            ToDoRepository toDoRepository,
            DemoSessionRepository demoSessionRepository,
            AktuellerBenutzerService aktuellerBenutzerService) {

        this.toDoRepository = toDoRepository;
        this.demoSessionRepository = demoSessionRepository;
        this.aktuellerBenutzerService = aktuellerBenutzerService;
    }

    @Transactional(readOnly = true)
    public List<ToDo> getAufgaben() {

        UUID sessionId =
                aktuellerBenutzerService.getAktiveDemoSessionId();

        return toDoRepository.findByDemoSession_Id(sessionId);
    }

    @Transactional
    public void hinzufuegen(ToDo aufgabe) {

        UUID sessionId =
                aktuellerBenutzerService.getAktiveDemoSessionId();

        DemoSession session = demoSessionRepository
                .findById(sessionId)
                .orElseThrow(() -> new AccessDeniedException(
                        "Demo-Session nicht gefunden."
                ));

        aufgabe.setBenutzer(null);
        aufgabe.setDemoSession(session);

        toDoRepository.save(aufgabe);
    }

    @Transactional
    public void speichern(ToDo aufgabe) {

        UUID sessionId =
                aktuellerBenutzerService.getAktiveDemoSessionId();

        if (aufgabe.getId() == null) {
            throw new AccessDeniedException(
                    "Aufgabe besitzt keine gültige ID."
            );
        }

        ToDo eigeneAufgabe = toDoRepository
                .findByIdAndDemoSession_Id(
                        aufgabe.getId(),
                        sessionId
                )
                .orElseThrow(() -> new AccessDeniedException(
                        "Zugriff auf diese Aufgabe nicht erlaubt."
                ));

        eigeneAufgabe.setText(aufgabe.getText());
        eigeneAufgabe.setErledigt(aufgabe.isErledigt());
        eigeneAufgabe.setFaelligAm(aufgabe.getFaelligAm());
    }

    @Transactional
    public void loeschen(ToDo aufgabe) {

        UUID sessionId =
                aktuellerBenutzerService.getAktiveDemoSessionId();

        if (aufgabe.getId() == null) {
            return;
        }

        ToDo eigeneAufgabe = toDoRepository
                .findByIdAndDemoSession_Id(
                        aufgabe.getId(),
                        sessionId
                )
                .orElseThrow(() -> new AccessDeniedException(
                        "Zugriff auf diese Aufgabe nicht erlaubt."
                ));

        toDoRepository.delete(eigeneAufgabe);
    }

    @Transactional(readOnly = true)
    public boolean istEigeneAufgabe(ToDo aufgabe) {

        UUID sessionId =
                aktuellerBenutzerService.getAktiveDemoSessionId();

        return aufgabe.getId() != null
                && toDoRepository.existsByIdAndDemoSession_Id(
                        aufgabe.getId(),
                        sessionId
                );
    }
}