package com.example.demo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Tabelle content_version: ein Fingerabdruck der zuletzt eingespielten Lerninhalte.
 * Stimmt er beim Start mit der Java-DSL überein, muss nichts neu eingespielt werden.
 */
@Entity
@Table(name = "content_version")
public class ContentVersion {

    static final int SINGLE_ROW = 1;

    @Id
    private int id;

    @Column(nullable = false, length = 64)
    private String fingerprint;

    @Column(nullable = false)
    private Instant seededAt;

    protected ContentVersion() {
    }

    ContentVersion(String fingerprint) {
        this.id = SINGLE_ROW;
        this.fingerprint = fingerprint;
        this.seededAt = Instant.now();
    }

    String getFingerprint() {
        return fingerprint;
    }
}
