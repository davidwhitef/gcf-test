package com.example.validator;

import com.example.entity.DebitNoteAuditorDetailEntity;
import com.example.entity.MedicalAccountAuditorDetailTechnologyEntity;
import com.example.enums.EnumPreviousSaveType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.example.constants.ValidationConstants.AUTO_VALIDATION_EPS_MESSAGE_OBSERVATION;
import static com.example.enums.EnumValidationResult.NOT_CORRECTED;

/**
 * Validator for debit note technologies previous values.
 * This class validates and fills missing values in debit note auditor detail entities.
 */
public final class DebitNoteTechnologiesPreviousValuesValidator {

    private DebitNoteTechnologiesPreviousValuesValidator() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Validates and fills missing values in the given list of debit note auditor detail entities.
     *
     * @param detailDebitNoteEntities the list of debit note auditor detail entities to validate
     * @return a ValidationResult containing the validation result type and aggregated sums
     * @throws NullPointerException if detailDebitNoteEntities is null, or any detail or its technology is null
     */
    public static ValidationResult validateAndFill(List<DebitNoteAuditorDetailEntity> detailDebitNoteEntities) {
        Objects.requireNonNull(detailDebitNoteEntities, "detailDebitNoteEntities must not be null");

        boolean anyValid = false;
        boolean anyInvalid = false;

        BigDecimal sumAcceptedValueIps = BigDecimal.ZERO;
        BigDecimal sumEpsRaisedValue = BigDecimal.ZERO;
        BigDecimal sumNotAcceptedValueIps = BigDecimal.ZERO;
        BigDecimal sumGlosaValue = BigDecimal.ZERO;

        // First pass: validation and aggregation (no mutation)
        for (DebitNoteAuditorDetailEntity detail : detailDebitNoteEntities) {
            Objects.requireNonNull(detail, "detail must not be null");

            MedicalAccountAuditorDetailTechnologyEntity tech = detail.getMedicalAccountAuditorDetailTechnology();
            Objects.requireNonNull(tech, "technology must not be null");

            // Validation of required fields
            anyValid |= tech.getEpsRaisedValue() != null;
            anyInvalid |= tech.getEpsRaisedValue() == null;

            anyValid |= tech.getEpsRatifiedValue() != null;
            anyInvalid |= tech.getEpsRatifiedValue() == null;

            anyValid |= isStringValid(tech.getEpsValidationResults());
            anyInvalid |= !isStringValid(tech.getEpsValidationResults());

            anyValid |= isStringValid(tech.getValidationObservation());
            anyInvalid |= !isStringValid(tech.getValidationObservation());

            sumAcceptedValueIps = sumAcceptedValueIps.add(nullSafe(tech.getAcceptedValueIps()));
            sumEpsRaisedValue = sumEpsRaisedValue.add(nullSafe(tech.getEpsRaisedValue()));
            sumNotAcceptedValueIps = sumNotAcceptedValueIps.add(nullSafe(tech.getNotAcceptedValueIps()));
            sumGlosaValue = sumGlosaValue.add(nullSafe(tech.getGlosaValue()));
        }

        // Determine result type
        EnumPreviousSaveType resultType = determineResultType(anyValid, anyInvalid);
        List<MedicalAccountAuditorDetailTechnologyEntity> technologiesToSave = new ArrayList<>();

        // Second pass: fill missing values only if PARTIAL
        if (resultType == EnumPreviousSaveType.PARTIAL) {
            technologiesToSave = fillMissingValues(detailDebitNoteEntities);
        }
        return new ValidationResult(resultType, sumAcceptedValueIps, sumEpsRaisedValue,
                                    sumNotAcceptedValueIps, sumGlosaValue, technologiesToSave);
    }

    private static EnumPreviousSaveType determineResultType(boolean anyValid, boolean anyInvalid) {
        if (!anyValid) {
            return EnumPreviousSaveType.NONE;
        }
        if (!anyInvalid) {
            return EnumPreviousSaveType.COMPLETE;
        }
        return EnumPreviousSaveType.PARTIAL;
    }

    private static List<MedicalAccountAuditorDetailTechnologyEntity> fillMissingValues(List<DebitNoteAuditorDetailEntity> detailDebitNoteEntities) {
        List<MedicalAccountAuditorDetailTechnologyEntity> technologiesToSave = new ArrayList<>();
        for (DebitNoteAuditorDetailEntity detail : detailDebitNoteEntities) {
            MedicalAccountAuditorDetailTechnologyEntity tech = detail.getMedicalAccountAuditorDetailTechnology();

            if (tech.getEpsRaisedValue() == null) {
                tech.setEpsRaisedValue(BigDecimal.ZERO);
            }

            if (tech.getEpsRatifiedValue() == null) {
                tech.setEpsRatifiedValue(tech.getGlosaValue());
            }

            if (!isStringValid(tech.getEpsValidationResults())) {
                tech.setEpsValidationResults(NOT_CORRECTED.getValue());
            }

            if (!isStringValid(tech.getValidationObservation())) {
                tech.setValidationObservation(AUTO_VALIDATION_EPS_MESSAGE_OBSERVATION);
            }
            technologiesToSave.add(tech);
        }
        return technologiesToSave;
    }

    private static boolean isStringValid(String s) {
        return s != null && !s.isBlank();
    }

    private static BigDecimal nullSafe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    /**
     * Record representing the result of the validation process.
     *
     * @param previousSaveType the type of save result (NONE, PARTIAL, or COMPLETE)
     * @param sumAcceptedValueIps the sum of accepted values for IPS
     * @param sumEpsRaisedValue the sum of EPS raised values
     * @param sumNotAcceptedValueIps the sum of not accepted values for IPS
     * @param sumGlosaValue the sum of glosa values
     * @param technologiesToSave the list of technologies that need to be saved (only populated for PARTIAL)
     */
    public record ValidationResult(EnumPreviousSaveType previousSaveType,
                                   BigDecimal sumAcceptedValueIps,
                                   BigDecimal sumEpsRaisedValue,
                                   BigDecimal sumNotAcceptedValueIps,
                                   BigDecimal sumGlosaValue,
                                   List<MedicalAccountAuditorDetailTechnologyEntity> technologiesToSave) {
    }
}
