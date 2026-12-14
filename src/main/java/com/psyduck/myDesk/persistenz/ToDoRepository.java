package com.psyduck.myDesk.persistenz;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ToDoRepository extends JpaRepository<ToDo, Integer> {

    // Reguläre Benutzer
    List<ToDo> findByBenutzer(Benutzer benutzer);

    Optional<ToDo> findByIdAndBenutzer(
            Integer id,
            Benutzer benutzer
    );

    long countByBenutzerAndErledigtFalse(Benutzer benutzer);

    long countByBenutzerAndFaelligAm(
            Benutzer benutzer,
            LocalDate faelligAm
    );

    void deleteByBenutzer(Benutzer benutzer);

    // Demo-Sessions
    List<ToDo> findByDemoSession_Id(UUID demoSessionId);

    Optional<ToDo> findByIdAndDemoSession_Id(
            Integer id,
            UUID demoSessionId
    );

    boolean existsByIdAndDemoSession_Id(
            Integer id,
            UUID demoSessionId
    );
}