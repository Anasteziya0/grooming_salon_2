package ru.mirea.grooming.domain;
import jakarta.persistence.*; import java.time.OffsetDateTime; import java.util.*;
@Entity @Table(name="user_account") public class UserAccount {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(nullable=false,unique=true,length=254) private String email;
 @Column(name="full_name",nullable=false,length=120) private String fullName;
 @Column(name="password_hash",nullable=false,length=100) private String passwordHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Role role=Role.VIEWER;
 @Column(nullable=false) private boolean active=true; @Column(name="must_change_password",nullable=false) private boolean mustChangePassword=false;
 @Column(name="failed_login_attempts",nullable=false) private int failedLoginAttempts=0; @Column(name="locked_until") private OffsetDateTime lockedUntil;
 @Column(name="created_at",nullable=false,updatable=false) private OffsetDateTime createdAt=OffsetDateTime.now();
 public UUID getId(){return id;} public String getEmail(){return email;} public void setEmail(String v){email=v==null?null:v.trim().toLowerCase();} public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;} public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;} public Role getRole(){return role;} public void setRole(Role v){role=v;} public boolean isActive(){return active;} public void setActive(boolean v){active=v;} public boolean isMustChangePassword(){return mustChangePassword;} public void setMustChangePassword(boolean v){mustChangePassword=v;} public int getFailedLoginAttempts(){return failedLoginAttempts;} public void setFailedLoginAttempts(int v){failedLoginAttempts=v;} public OffsetDateTime getLockedUntil(){return lockedUntil;} public void setLockedUntil(OffsetDateTime v){lockedUntil=v;} public OffsetDateTime getCreatedAt(){return createdAt;}
}
