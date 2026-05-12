package com.projectmanagement.dto;

import org.springframework.web.multipart.MultipartFile;

public class UserDetailsDTO {

    private String referredBy;
    private String firstName;
    private String lastName;
    private String dob;                  // ISO yyyy-MM-dd
    private String email;
    private String eadType;
    private String eadStartDate;
    private Boolean hasPriorExperience;
    private String priorExperienceDetails;
    private String programmingLanguage;

    private MultipartFile resumeFile;
    private MultipartFile eadFile;
    private MultipartFile idProofFile;

    // No-args constructor
    public UserDetailsDTO() {}

    // Getters & setters
    public String getReferredBy() { return referredBy; }
    public void setReferredBy(String referredBy) { this.referredBy = referredBy; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEadType() { return eadType; }
    public void setEadType(String eadType) { this.eadType = eadType; }

    public String getEadStartDate() { return eadStartDate; }
    public void setEadStartDate(String eadStartDate) { this.eadStartDate = eadStartDate; }

    public Boolean getHasPriorExperience() { return hasPriorExperience; }
    public void setHasPriorExperience(Boolean hasPriorExperience) { this.hasPriorExperience = hasPriorExperience; }

    public String getPriorExperienceDetails() { return priorExperienceDetails; }
    public void setPriorExperienceDetails(String priorExperienceDetails) { this.priorExperienceDetails = priorExperienceDetails; }

    public String getProgrammingLanguage() { return programmingLanguage; }
    public void setProgrammingLanguage(String programmingLanguage) { this.programmingLanguage = programmingLanguage; }

    public MultipartFile getResumeFile() { return resumeFile; }
    public void setResumeFile(MultipartFile resumeFile) { this.resumeFile = resumeFile; }

    public MultipartFile getEadFile() { return eadFile; }
    public void setEadFile(MultipartFile eadFile) { this.eadFile = eadFile; }

    public MultipartFile getIdProofFile() { return idProofFile; }
    public void setIdProofFile(MultipartFile idProofFile) { this.idProofFile = idProofFile; }
}
