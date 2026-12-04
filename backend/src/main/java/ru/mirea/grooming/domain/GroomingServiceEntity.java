package ru.mirea.grooming.domain;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.util.UUID;
@Entity @Table(name="grooming_service") public class GroomingServiceEntity {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @NotBlank @Size(max=140) @Column(nullable=false,length=140) private String name;
 @NotNull @DecimalMin("0.00") @Digits(integer=8,fraction=2) @Column(nullable=false,precision=10,scale=2) private BigDecimal price;
 @NotNull @Min(5) @Max(600) @Column(nullable=false) private Integer durationMinutes;
 @Column(length=1000) private String description;
 @Column(nullable=false) private boolean active=true;
 public UUID getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;} public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal v){price=v;} public Integer getDurationMinutes(){return durationMinutes;} public void setDurationMinutes(Integer v){durationMinutes=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;} public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
