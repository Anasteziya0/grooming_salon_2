package ru.mirea.grooming.domain;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import java.util.UUID;
@Entity @Table(name="pet") public class Pet {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="customer_id",nullable=false) private Customer customer;
 @NotBlank @Size(max=100) @Column(nullable=false,length=100) private String name;
 @NotBlank @Size(max=60) @Column(nullable=false,length=60) private String species;
 @Size(max=100) private String breed;
 @Size(max=20) private String sex;
 @Min(0) @Max(100) private Integer ageYears;
 @Column(nullable=false) private boolean archived=false;
 public UUID getId(){return id;} public Customer getCustomer(){return customer;} public void setCustomer(Customer v){customer=v;} public String getName(){return name;} public void setName(String v){name=v;} public String getSpecies(){return species;} public void setSpecies(String v){species=v;} public String getBreed(){return breed;} public void setBreed(String v){breed=v;} public String getSex(){return sex;} public void setSex(String v){sex=v;} public Integer getAgeYears(){return ageYears;} public void setAgeYears(Integer v){ageYears=v;} public boolean isArchived(){return archived;} public void setArchived(boolean v){archived=v;}
}
