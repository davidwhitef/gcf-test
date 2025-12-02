package com.example.entity;

import java.math.BigDecimal;

/**
 * Entity representing the technology details for medical account auditor detail.
 */
public class MedicalAccountAuditorDetailTechnologyEntity {

    private BigDecimal epsRaisedValue;
    private BigDecimal epsRatifiedValue;
    private String epsValidationResults;
    private String validationObservation;
    private BigDecimal acceptedValueIps;
    private BigDecimal notAcceptedValueIps;
    private BigDecimal glosaValue;

    public MedicalAccountAuditorDetailTechnologyEntity() {
    }

    public BigDecimal getEpsRaisedValue() {
        return epsRaisedValue;
    }

    public void setEpsRaisedValue(BigDecimal epsRaisedValue) {
        this.epsRaisedValue = epsRaisedValue;
    }

    public BigDecimal getEpsRatifiedValue() {
        return epsRatifiedValue;
    }

    public void setEpsRatifiedValue(BigDecimal epsRatifiedValue) {
        this.epsRatifiedValue = epsRatifiedValue;
    }

    public String getEpsValidationResults() {
        return epsValidationResults;
    }

    public void setEpsValidationResults(String epsValidationResults) {
        this.epsValidationResults = epsValidationResults;
    }

    public String getValidationObservation() {
        return validationObservation;
    }

    public void setValidationObservation(String validationObservation) {
        this.validationObservation = validationObservation;
    }

    public BigDecimal getAcceptedValueIps() {
        return acceptedValueIps;
    }

    public void setAcceptedValueIps(BigDecimal acceptedValueIps) {
        this.acceptedValueIps = acceptedValueIps;
    }

    public BigDecimal getNotAcceptedValueIps() {
        return notAcceptedValueIps;
    }

    public void setNotAcceptedValueIps(BigDecimal notAcceptedValueIps) {
        this.notAcceptedValueIps = notAcceptedValueIps;
    }

    public BigDecimal getGlosaValue() {
        return glosaValue;
    }

    public void setGlosaValue(BigDecimal glosaValue) {
        this.glosaValue = glosaValue;
    }
}
