package ru.mirea.grooming.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "appointment_note")
public class AppointmentNote {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;
    @Column(nullable = false, length = 2000)
    private String text;
    @Column(nullable = false, length = 120)
    private String author;
    @Column(nullable = false)
    private boolean pinned = false;
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();
    @Column(nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();
    @PreUpdate void touch() { updatedAt = OffsetDateTime.now(); }
    public UUID getId(){return id;} public Appointment getAppointment(){return appointment;} public void setAppointment(Appointment v){appointment=v;}
    public String getText(){return text;} public void setText(String v){text=v;} public String getAuthor(){return author;} public void setAuthor(String v){author=v;}
    public boolean isPinned(){return pinned;} public void setPinned(boolean v){pinned=v;} public OffsetDateTime getCreatedAt(){return createdAt;} public OffsetDateTime getUpdatedAt(){return updatedAt;}
}
