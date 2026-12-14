
package com.psyduck.myDesk.persistenz;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "demo_session")
public class DemoSession {

    public enum Status {
        ACTIVE,
        EXPIRED
    }

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "last_activity_at", nullable = false)
    private Instant lastActivityAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status;

    protected DemoSession() {
    }

    public DemoSession(Instant now, Instant expiresAt) {
        this.id = UUID.randomUUID();
        this.createdAt = now;
        this.lastActivityAt = now;
        this.expiresAt = expiresAt;
        this.status = Status.ACTIVE;
    }

    public UUID getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getLastActivityAt() {
        return lastActivityAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Status getStatus() {
        return status;
    }

    public void aktualisiereAktivitaet(
            Instant zeitpunkt,
            Instant neuerAblaufzeitpunkt) {

        this.lastActivityAt = zeitpunkt;
        this.expiresAt = neuerAblaufzeitpunkt;
    }

    public void markiereAlsAbgelaufen() {
        this.status = Status.EXPIRED;
    }

    public boolean istGueltig(Instant zeitpunkt) {
        return status == Status.ACTIVE
                && expiresAt.isAfter(zeitpunkt);
    }
}
