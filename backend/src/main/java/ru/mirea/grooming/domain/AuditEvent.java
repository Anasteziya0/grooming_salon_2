package ru.mirea.grooming.domain;
import jakarta.persistence.*; import java.time.OffsetDateTime; import java.util.UUID;
@Entity @Table(name="audit_event") public class AuditEvent {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(name="user_id") private UUID userId;
 @Column private String username;
 @Column(name="event_type",nullable=false,length=60) private String eventType;
 @Column(name="entity_type",nullable=false,length=60) private String entityType;
 @Column(name="entity_id") private UUID entityId;
 @Column(length=1000) private String description;
 @Column(name="correlation_id",length=80) private String correlationId;
 @Column(name="created_at",nullable=false) private OffsetDateTime createdAt=OffsetDateTime.now();
 protected AuditEvent(){}
 public AuditEvent(UUID userId,String username,String eventType,String entityType,UUID entityId,String description,String correlationId){this.userId=userId;this.username=username;this.eventType=eventType;this.entityType=entityType;this.entityId=entityId;this.description=description;this.correlationId=correlationId;}
 public UUID getId(){return id;} public UUID getUserId(){return userId;} public String getUsername(){return username;} public String getEventType(){return eventType;} public String getEntityType(){return entityType;} public UUID getEntityId(){return entityId;} public String getDescription(){return description;} public String getCorrelationId(){return correlationId;} public OffsetDateTime getCreatedAt(){return createdAt;}
}
