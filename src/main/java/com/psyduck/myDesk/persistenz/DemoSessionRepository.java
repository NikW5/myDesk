
package com.psyduck.myDesk.persistenz;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface DemoSessionRepository
        extends JpaRepository<DemoSession, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT d
        FROM DemoSession d
        WHERE d.id = :id
        """)
    Optional<DemoSession> findeMitSperre(
            @Param("id") UUID id
    );
}
