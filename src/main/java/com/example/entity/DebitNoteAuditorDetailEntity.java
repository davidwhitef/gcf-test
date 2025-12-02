package com.example.entity;

/**
 * Entity representing the debit note auditor detail.
 */
public class DebitNoteAuditorDetailEntity {

    private MedicalAccountAuditorDetailTechnologyEntity medicalAccountAuditorDetailTechnology;

    public DebitNoteAuditorDetailEntity() {
    }

    public DebitNoteAuditorDetailEntity(MedicalAccountAuditorDetailTechnologyEntity medicalAccountAuditorDetailTechnology) {
        this.medicalAccountAuditorDetailTechnology = medicalAccountAuditorDetailTechnology;
    }

    public MedicalAccountAuditorDetailTechnologyEntity getMedicalAccountAuditorDetailTechnology() {
        return medicalAccountAuditorDetailTechnology;
    }

    public void setMedicalAccountAuditorDetailTechnology(MedicalAccountAuditorDetailTechnologyEntity medicalAccountAuditorDetailTechnology) {
        this.medicalAccountAuditorDetailTechnology = medicalAccountAuditorDetailTechnology;
    }
}
