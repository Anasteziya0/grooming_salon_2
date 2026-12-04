package ru.mirea.grooming.domain;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import java.time.OffsetDateTime; import java.util.UUID;
@Entity @Table(name="customer") public class Customer {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @NotBlank @Size(max=120) @Column(nullable=false,length=120) private String fullName;
 @NotBlank @Pattern(regexp="[+0-9()\\- ]{5,32}") @Column(nullable=false,length=32) private String phone;
 @Email @Size(max=254) private String email;
 @Column(length=1000) private String notes;
 @Column(nullable=false) private boolean archived=false;
 @Column(nullable=false) private OffsetDateTime createdAt=OffsetDateTime.now();
 public UUID getId(){return id;} public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;} public String getPhone(){return phone;} public void setPhone(String v){phone=v;} public String getEmail(){return email;} public void setEmail(String v){email=v;} public String getNotes(){return notes;} public void setNotes(String v){notes=v;} public boolean isArchived(){return archived;} public void setArchived(boolean v){archived=v;} public OffsetDateTime getCreatedAt(){return createdAt;}
}
