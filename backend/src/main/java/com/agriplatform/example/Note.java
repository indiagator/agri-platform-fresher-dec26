package com.agriplatform.example;

import com.agriplatform.shared.BaseRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "example_notes")
class Note extends BaseRecord {

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "price_minor", nullable = false)
    private long priceMinor;

    @Column(nullable = false, length = 3)
    private String currency = "INR";

    /** A list of short texts in a {@code VARCHAR(40)[]} column (docs/contracts.md, section 1). */
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(nullable = false)
    private List<String> tags = new ArrayList<>();

    protected Note() {}

    Note(String title, long priceMinor) {
        this.title = title;
        this.priceMinor = priceMinor;
    }

    /** A sample row with a fixed id (docs/contracts.md, section 7): the id goes to {@code BaseRecord}'s protected constructor. */
    Note(UUID id, String title, long priceMinor, List<String> tags) {
        super(id);
        this.title = title;
        this.priceMinor = priceMinor;
        this.tags = new ArrayList<>(tags);
    }

    String getTitle() { return title; }
    long getPriceMinor() { return priceMinor; }
    String getCurrency() { return currency; }
    List<String> getTags() { return List.copyOf(tags); }
}
