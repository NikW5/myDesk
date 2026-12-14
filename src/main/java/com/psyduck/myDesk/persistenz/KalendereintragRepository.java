package com.psyduck.myDesk.persistenz;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface KalendereintragRepository
        extends JpaRepository<Kalendereintrag, Integer> {

    // Reguläre Benutzer
    List<Kalendereintrag> findByBenutzer(Benutzer benutzer);

    Optional<Kalendereintrag> findByIdAndBenutzer(
            Integer id,
            Benutzer benutzer
    );

    // Demo-Sessions
    List<Kalendereintrag> findByDemoSession_Id(UUID demoSessionId);

    Optional<Kalendereintrag> findByIdAndDemoSession_Id(
            Integer id,
            UUID demoSessionId
    );
}