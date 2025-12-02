package com.example.validator;

import com.example.constants.ValidationConstants;
import com.example.entity.DebitNoteAuditorDetailEntity;
import com.example.entity.MedicalAccountAuditorDetailTechnologyEntity;
import com.example.enums.EnumPreviousSaveType;
import com.example.enums.EnumValidationResult;
import com.example.validator.DebitNoteTechnologiesPreviousValuesValidator.ValidationResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link DebitNoteTechnologiesPreviousValuesValidator}.
 */
@DisplayName("DebitNoteTechnologiesPreviousValuesValidator Tests")
class DebitNoteTechnologiesPreviousValuesValidatorTest {

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should throw UnsupportedOperationException when trying to instantiate utility class")
        void shouldThrowExceptionWhenInstantiated() throws Exception {
            var constructor = DebitNoteTechnologiesPreviousValuesValidator.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            
            assertThatThrownBy(constructor::newInstance)
                    .hasCauseInstanceOf(UnsupportedOperationException.class)
                    .hasRootCauseMessage("Utility class");
        }
    }

    @Nested
    @DisplayName("Null Parameter Validation Tests")
    class NullParameterValidationTests {

        @Test
        @DisplayName("Should throw NullPointerException when detailDebitNoteEntities is null")
        void shouldThrowNullPointerExceptionWhenListIsNull() {
            assertThatThrownBy(() -> DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("detailDebitNoteEntities must not be null");
        }

        @Test
        @DisplayName("Should throw NullPointerException when detail entity is null")
        void shouldThrowNullPointerExceptionWhenDetailIsNull() {
            List<DebitNoteAuditorDetailEntity> details = new ArrayList<>();
            details.add(null);

            assertThatThrownBy(() -> DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("detail must not be null");
        }

        @Test
        @DisplayName("Should throw NullPointerException when technology is null")
        void shouldThrowNullPointerExceptionWhenTechnologyIsNull() {
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity();
            detail.setMedicalAccountAuditorDetailTechnology(null);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            assertThatThrownBy(() -> DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("technology must not be null");
        }
    }

    @Nested
    @DisplayName("Empty List Tests")
    class EmptyListTests {

        @Test
        @DisplayName("Should return NONE type when list is empty")
        void shouldReturnNoneTypeWhenListIsEmpty() {
            List<DebitNoteAuditorDetailEntity> details = Collections.emptyList();

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.NONE);
            assertThat(result.sumAcceptedValueIps()).isEqualTo(BigDecimal.ZERO);
            assertThat(result.sumEpsRaisedValue()).isEqualTo(BigDecimal.ZERO);
            assertThat(result.sumNotAcceptedValueIps()).isEqualTo(BigDecimal.ZERO);
            assertThat(result.sumGlosaValue()).isEqualTo(BigDecimal.ZERO);
            assertThat(result.technologiesToSave()).isEmpty();
        }
    }

    @Nested
    @DisplayName("NONE Result Type Tests")
    class NoneResultTypeTests {

        @Test
        @DisplayName("Should return NONE when all fields are invalid (null or blank)")
        void shouldReturnNoneWhenAllFieldsAreInvalid() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            // All validation fields are null by default
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.NONE);
            assertThat(result.technologiesToSave()).isEmpty();
        }

        @Test
        @DisplayName("Should return NONE when all strings are blank")
        void shouldReturnNoneWhenStringsAreBlank() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsValidationResults("   ");
            tech.setValidationObservation("");
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.NONE);
        }
    }

    @Nested
    @DisplayName("COMPLETE Result Type Tests")
    class CompleteResultTypeTests {

        @Test
        @DisplayName("Should return COMPLETE when all required fields are valid")
        void shouldReturnCompleteWhenAllFieldsAreValid() {
            MedicalAccountAuditorDetailTechnologyEntity tech = createFullyPopulatedTechnology();
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.COMPLETE);
            assertThat(result.technologiesToSave()).isEmpty();
        }

        @Test
        @DisplayName("Should return COMPLETE when multiple entities have all valid fields")
        void shouldReturnCompleteWhenMultipleEntitiesAreValid() {
            List<DebitNoteAuditorDetailEntity> details = Arrays.asList(
                    new DebitNoteAuditorDetailEntity(createFullyPopulatedTechnology()),
                    new DebitNoteAuditorDetailEntity(createFullyPopulatedTechnology())
            );

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.COMPLETE);
            assertThat(result.technologiesToSave()).isEmpty();
        }
    }

    @Nested
    @DisplayName("PARTIAL Result Type Tests")
    class PartialResultTypeTests {

        @Test
        @DisplayName("Should return PARTIAL when only epsRaisedValue is valid")
        void shouldReturnPartialWhenOnlyEpsRaisedValueIsValid() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsRaisedValue(new BigDecimal("100.00"));
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.PARTIAL);
            assertThat(result.technologiesToSave()).hasSize(1);
        }

        @Test
        @DisplayName("Should return PARTIAL when only epsRatifiedValue is valid")
        void shouldReturnPartialWhenOnlyEpsRatifiedValueIsValid() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsRatifiedValue(new BigDecimal("200.00"));
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.PARTIAL);
        }

        @Test
        @DisplayName("Should return PARTIAL when only epsValidationResults is valid")
        void shouldReturnPartialWhenOnlyEpsValidationResultsIsValid() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsValidationResults("Valid Result");
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.PARTIAL);
        }

        @Test
        @DisplayName("Should return PARTIAL when only validationObservation is valid")
        void shouldReturnPartialWhenOnlyValidationObservationIsValid() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setValidationObservation("Some observation");
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.PARTIAL);
        }

        @Test
        @DisplayName("Should return PARTIAL when mixed valid and invalid entities exist")
        void shouldReturnPartialWithMixedEntities() {
            MedicalAccountAuditorDetailTechnologyEntity validTech = createFullyPopulatedTechnology();
            MedicalAccountAuditorDetailTechnologyEntity invalidTech = new MedicalAccountAuditorDetailTechnologyEntity();
            
            List<DebitNoteAuditorDetailEntity> details = Arrays.asList(
                    new DebitNoteAuditorDetailEntity(validTech),
                    new DebitNoteAuditorDetailEntity(invalidTech)
            );

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.PARTIAL);
            assertThat(result.technologiesToSave()).hasSize(2);
        }
    }

    @Nested
    @DisplayName("Fill Missing Values Tests")
    class FillMissingValuesTests {

        @Test
        @DisplayName("Should fill epsRaisedValue with ZERO when null")
        void shouldFillEpsRaisedValueWithZeroWhenNull() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsRatifiedValue(new BigDecimal("100.00")); // Make it partial, not none
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(tech.getEpsRaisedValue()).isEqualTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("Should fill epsRatifiedValue with glosaValue when null")
        void shouldFillEpsRatifiedValueWithGlosaValueWhenNull() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsRaisedValue(new BigDecimal("100.00")); // Make it partial
            tech.setGlosaValue(new BigDecimal("500.00"));
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(tech.getEpsRatifiedValue()).isEqualTo(new BigDecimal("500.00"));
        }

        @Test
        @DisplayName("Should fill epsRatifiedValue with null when glosaValue is null")
        void shouldFillEpsRatifiedValueWithNullWhenGlosaValueIsNull() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsRaisedValue(new BigDecimal("100.00")); // Make it partial
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(tech.getEpsRatifiedValue()).isNull();
        }

        @Test
        @DisplayName("Should fill epsValidationResults with NOT_CORRECTED when null")
        void shouldFillEpsValidationResultsWithNotCorrectedWhenNull() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsRaisedValue(new BigDecimal("100.00")); // Make it partial
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(tech.getEpsValidationResults()).isEqualTo(EnumValidationResult.NOT_CORRECTED.getValue());
        }

        @Test
        @DisplayName("Should fill epsValidationResults with NOT_CORRECTED when blank")
        void shouldFillEpsValidationResultsWithNotCorrectedWhenBlank() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsRaisedValue(new BigDecimal("100.00")); // Make it partial
            tech.setEpsValidationResults("   ");
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(tech.getEpsValidationResults()).isEqualTo(EnumValidationResult.NOT_CORRECTED.getValue());
        }

        @Test
        @DisplayName("Should fill validationObservation with auto message when null")
        void shouldFillValidationObservationWithAutoMessageWhenNull() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsRaisedValue(new BigDecimal("100.00")); // Make it partial
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(tech.getValidationObservation())
                    .isEqualTo(ValidationConstants.AUTO_VALIDATION_EPS_MESSAGE_OBSERVATION);
        }

        @Test
        @DisplayName("Should fill validationObservation with auto message when blank")
        void shouldFillValidationObservationWithAutoMessageWhenBlank() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsRaisedValue(new BigDecimal("100.00")); // Make it partial
            tech.setValidationObservation("");
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(tech.getValidationObservation())
                    .isEqualTo(ValidationConstants.AUTO_VALIDATION_EPS_MESSAGE_OBSERVATION);
        }

        @Test
        @DisplayName("Should not modify already valid fields")
        void shouldNotModifyAlreadyValidFields() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsRaisedValue(new BigDecimal("100.00"));
            tech.setEpsRatifiedValue(new BigDecimal("200.00"));
            tech.setEpsValidationResults("Custom Result");
            tech.setValidationObservation("Custom Observation");
            // Still partial because we need one more detail with invalid fields
            
            MedicalAccountAuditorDetailTechnologyEntity partialTech = new MedicalAccountAuditorDetailTechnologyEntity();
            partialTech.setEpsRaisedValue(new BigDecimal("50.00")); // Only one valid field
            
            List<DebitNoteAuditorDetailEntity> details = Arrays.asList(
                    new DebitNoteAuditorDetailEntity(tech),
                    new DebitNoteAuditorDetailEntity(partialTech)
            );

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            // Original values should remain unchanged
            assertThat(tech.getEpsRaisedValue()).isEqualTo(new BigDecimal("100.00"));
            assertThat(tech.getEpsRatifiedValue()).isEqualTo(new BigDecimal("200.00"));
            assertThat(tech.getEpsValidationResults()).isEqualTo("Custom Result");
            assertThat(tech.getValidationObservation()).isEqualTo("Custom Observation");
        }
    }

    @Nested
    @DisplayName("Sum Calculation Tests")
    class SumCalculationTests {

        @Test
        @DisplayName("Should correctly calculate sum of acceptedValueIps")
        void shouldCorrectlyCalculateSumOfAcceptedValueIps() {
            MedicalAccountAuditorDetailTechnologyEntity tech1 = createFullyPopulatedTechnology();
            tech1.setAcceptedValueIps(new BigDecimal("100.50"));
            
            MedicalAccountAuditorDetailTechnologyEntity tech2 = createFullyPopulatedTechnology();
            tech2.setAcceptedValueIps(new BigDecimal("200.25"));

            List<DebitNoteAuditorDetailEntity> details = Arrays.asList(
                    new DebitNoteAuditorDetailEntity(tech1),
                    new DebitNoteAuditorDetailEntity(tech2)
            );

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.sumAcceptedValueIps()).isEqualByComparingTo(new BigDecimal("300.75"));
        }

        @Test
        @DisplayName("Should correctly calculate sum of epsRaisedValue")
        void shouldCorrectlyCalculateSumOfEpsRaisedValue() {
            MedicalAccountAuditorDetailTechnologyEntity tech1 = createFullyPopulatedTechnology();
            tech1.setEpsRaisedValue(new BigDecimal("150.00"));
            
            MedicalAccountAuditorDetailTechnologyEntity tech2 = createFullyPopulatedTechnology();
            tech2.setEpsRaisedValue(new BigDecimal("250.00"));

            List<DebitNoteAuditorDetailEntity> details = Arrays.asList(
                    new DebitNoteAuditorDetailEntity(tech1),
                    new DebitNoteAuditorDetailEntity(tech2)
            );

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.sumEpsRaisedValue()).isEqualByComparingTo(new BigDecimal("400.00"));
        }

        @Test
        @DisplayName("Should correctly calculate sum of notAcceptedValueIps")
        void shouldCorrectlyCalculateSumOfNotAcceptedValueIps() {
            MedicalAccountAuditorDetailTechnologyEntity tech1 = createFullyPopulatedTechnology();
            tech1.setNotAcceptedValueIps(new BigDecimal("50.00"));
            
            MedicalAccountAuditorDetailTechnologyEntity tech2 = createFullyPopulatedTechnology();
            tech2.setNotAcceptedValueIps(new BigDecimal("75.50"));

            List<DebitNoteAuditorDetailEntity> details = Arrays.asList(
                    new DebitNoteAuditorDetailEntity(tech1),
                    new DebitNoteAuditorDetailEntity(tech2)
            );

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.sumNotAcceptedValueIps()).isEqualByComparingTo(new BigDecimal("125.50"));
        }

        @Test
        @DisplayName("Should correctly calculate sum of glosaValue")
        void shouldCorrectlyCalculateSumOfGlosaValue() {
            MedicalAccountAuditorDetailTechnologyEntity tech1 = createFullyPopulatedTechnology();
            tech1.setGlosaValue(new BigDecimal("1000.00"));
            
            MedicalAccountAuditorDetailTechnologyEntity tech2 = createFullyPopulatedTechnology();
            tech2.setGlosaValue(new BigDecimal("2500.50"));

            List<DebitNoteAuditorDetailEntity> details = Arrays.asList(
                    new DebitNoteAuditorDetailEntity(tech1),
                    new DebitNoteAuditorDetailEntity(tech2)
            );

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.sumGlosaValue()).isEqualByComparingTo(new BigDecimal("3500.50"));
        }

        @Test
        @DisplayName("Should treat null values as zero in sum calculations")
        void shouldTreatNullValuesAsZeroInSumCalculations() {
            MedicalAccountAuditorDetailTechnologyEntity tech1 = createFullyPopulatedTechnology();
            tech1.setAcceptedValueIps(new BigDecimal("100.00"));
            tech1.setNotAcceptedValueIps(null);
            
            MedicalAccountAuditorDetailTechnologyEntity tech2 = createFullyPopulatedTechnology();
            tech2.setAcceptedValueIps(null);
            tech2.setNotAcceptedValueIps(new BigDecimal("50.00"));

            List<DebitNoteAuditorDetailEntity> details = Arrays.asList(
                    new DebitNoteAuditorDetailEntity(tech1),
                    new DebitNoteAuditorDetailEntity(tech2)
            );

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.sumAcceptedValueIps()).isEqualByComparingTo(new BigDecimal("100.00"));
            assertThat(result.sumNotAcceptedValueIps()).isEqualByComparingTo(new BigDecimal("50.00"));
        }

        @Test
        @DisplayName("Should calculate all sums correctly with multiple entities")
        void shouldCalculateAllSumsCorrectlyWithMultipleEntities() {
            MedicalAccountAuditorDetailTechnologyEntity tech1 = createFullyPopulatedTechnology();
            tech1.setAcceptedValueIps(new BigDecimal("100.00"));
            tech1.setEpsRaisedValue(new BigDecimal("200.00"));
            tech1.setNotAcceptedValueIps(new BigDecimal("300.00"));
            tech1.setGlosaValue(new BigDecimal("400.00"));
            
            MedicalAccountAuditorDetailTechnologyEntity tech2 = createFullyPopulatedTechnology();
            tech2.setAcceptedValueIps(new BigDecimal("500.00"));
            tech2.setEpsRaisedValue(new BigDecimal("600.00"));
            tech2.setNotAcceptedValueIps(new BigDecimal("700.00"));
            tech2.setGlosaValue(new BigDecimal("800.00"));

            MedicalAccountAuditorDetailTechnologyEntity tech3 = createFullyPopulatedTechnology();
            tech3.setAcceptedValueIps(new BigDecimal("900.00"));
            tech3.setEpsRaisedValue(new BigDecimal("1000.00"));
            tech3.setNotAcceptedValueIps(new BigDecimal("1100.00"));
            tech3.setGlosaValue(new BigDecimal("1200.00"));

            List<DebitNoteAuditorDetailEntity> details = Arrays.asList(
                    new DebitNoteAuditorDetailEntity(tech1),
                    new DebitNoteAuditorDetailEntity(tech2),
                    new DebitNoteAuditorDetailEntity(tech3)
            );

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.sumAcceptedValueIps()).isEqualByComparingTo(new BigDecimal("1500.00"));
            assertThat(result.sumEpsRaisedValue()).isEqualByComparingTo(new BigDecimal("1800.00"));
            assertThat(result.sumNotAcceptedValueIps()).isEqualByComparingTo(new BigDecimal("2100.00"));
            assertThat(result.sumGlosaValue()).isEqualByComparingTo(new BigDecimal("2400.00"));
        }
    }

    @Nested
    @DisplayName("Technologies To Save Tests")
    class TechnologiesToSaveTests {

        @Test
        @DisplayName("Should return empty technologiesToSave for COMPLETE result")
        void shouldReturnEmptyTechnologiesToSaveForCompleteResult() {
            MedicalAccountAuditorDetailTechnologyEntity tech = createFullyPopulatedTechnology();
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.COMPLETE);
            assertThat(result.technologiesToSave()).isEmpty();
        }

        @Test
        @DisplayName("Should return empty technologiesToSave for NONE result")
        void shouldReturnEmptyTechnologiesToSaveForNoneResult() {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.NONE);
            assertThat(result.technologiesToSave()).isEmpty();
        }

        @Test
        @DisplayName("Should return all technologies for PARTIAL result")
        void shouldReturnAllTechnologiesForPartialResult() {
            MedicalAccountAuditorDetailTechnologyEntity tech1 = new MedicalAccountAuditorDetailTechnologyEntity();
            tech1.setEpsRaisedValue(new BigDecimal("100.00"));
            
            MedicalAccountAuditorDetailTechnologyEntity tech2 = new MedicalAccountAuditorDetailTechnologyEntity();
            tech2.setEpsRatifiedValue(new BigDecimal("200.00"));

            List<DebitNoteAuditorDetailEntity> details = Arrays.asList(
                    new DebitNoteAuditorDetailEntity(tech1),
                    new DebitNoteAuditorDetailEntity(tech2)
            );

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.PARTIAL);
            assertThat(result.technologiesToSave()).hasSize(2);
            assertThat(result.technologiesToSave()).containsExactly(tech1, tech2);
        }
    }

    @Nested
    @DisplayName("String Validation Tests")
    class StringValidationTests {

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "   ", "\t", "\n", "\r\n"})
        @DisplayName("Should consider null or blank strings as invalid")
        void shouldConsiderNullOrBlankStringsAsInvalid(String value) {
            MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
            tech.setEpsRaisedValue(new BigDecimal("100.00")); // Make partial
            tech.setEpsValidationResults(value);
            tech.setValidationObservation(value);
            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            // After fill, both should be filled with default values
            assertThat(tech.getEpsValidationResults()).isEqualTo(EnumValidationResult.NOT_CORRECTED.getValue());
            assertThat(tech.getValidationObservation()).isEqualTo(ValidationConstants.AUTO_VALIDATION_EPS_MESSAGE_OBSERVATION);
        }
    }

    @Nested
    @DisplayName("ValidationResult Record Tests")
    class ValidationResultRecordTests {

        @Test
        @DisplayName("ValidationResult should correctly store all values")
        void validationResultShouldCorrectlyStoreAllValues() {
            List<MedicalAccountAuditorDetailTechnologyEntity> techList = Collections.singletonList(
                    new MedicalAccountAuditorDetailTechnologyEntity());

            ValidationResult result = new ValidationResult(
                    EnumPreviousSaveType.PARTIAL,
                    new BigDecimal("100.00"),
                    new BigDecimal("200.00"),
                    new BigDecimal("300.00"),
                    new BigDecimal("400.00"),
                    techList
            );

            assertThat(result.previousSaveType()).isEqualTo(EnumPreviousSaveType.PARTIAL);
            assertThat(result.sumAcceptedValueIps()).isEqualByComparingTo(new BigDecimal("100.00"));
            assertThat(result.sumEpsRaisedValue()).isEqualByComparingTo(new BigDecimal("200.00"));
            assertThat(result.sumNotAcceptedValueIps()).isEqualByComparingTo(new BigDecimal("300.00"));
            assertThat(result.sumGlosaValue()).isEqualByComparingTo(new BigDecimal("400.00"));
            assertThat(result.technologiesToSave()).isEqualTo(techList);
        }

        @Test
        @DisplayName("ValidationResult should support equals comparison")
        void validationResultShouldSupportEqualsComparison() {
            List<MedicalAccountAuditorDetailTechnologyEntity> techList = new ArrayList<>();

            ValidationResult result1 = new ValidationResult(
                    EnumPreviousSaveType.COMPLETE,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    techList
            );

            ValidationResult result2 = new ValidationResult(
                    EnumPreviousSaveType.COMPLETE,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    techList
            );

            assertThat(result1).isEqualTo(result2);
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle BigDecimal with different scales correctly")
        void shouldHandleBigDecimalWithDifferentScalesCorrectly() {
            MedicalAccountAuditorDetailTechnologyEntity tech = createFullyPopulatedTechnology();
            tech.setAcceptedValueIps(new BigDecimal("100.000"));
            tech.setEpsRaisedValue(new BigDecimal("200.00"));
            tech.setNotAcceptedValueIps(new BigDecimal("300.0"));
            tech.setGlosaValue(new BigDecimal("400"));

            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.sumAcceptedValueIps()).isEqualByComparingTo(new BigDecimal("100"));
            assertThat(result.sumEpsRaisedValue()).isEqualByComparingTo(new BigDecimal("200"));
            assertThat(result.sumNotAcceptedValueIps()).isEqualByComparingTo(new BigDecimal("300"));
            assertThat(result.sumGlosaValue()).isEqualByComparingTo(new BigDecimal("400"));
        }

        @Test
        @DisplayName("Should handle large numbers correctly")
        void shouldHandleLargeNumbersCorrectly() {
            MedicalAccountAuditorDetailTechnologyEntity tech = createFullyPopulatedTechnology();
            tech.setAcceptedValueIps(new BigDecimal("9999999999999.99"));
            tech.setEpsRaisedValue(new BigDecimal("9999999999999.99"));

            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.sumAcceptedValueIps()).isEqualByComparingTo(new BigDecimal("9999999999999.99"));
            assertThat(result.sumEpsRaisedValue()).isEqualByComparingTo(new BigDecimal("9999999999999.99"));
        }

        @Test
        @DisplayName("Should handle negative numbers correctly")
        void shouldHandleNegativeNumbersCorrectly() {
            MedicalAccountAuditorDetailTechnologyEntity tech = createFullyPopulatedTechnology();
            tech.setAcceptedValueIps(new BigDecimal("-100.00"));
            tech.setGlosaValue(new BigDecimal("-200.00"));

            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.sumAcceptedValueIps()).isEqualByComparingTo(new BigDecimal("-100.00"));
            assertThat(result.sumGlosaValue()).isEqualByComparingTo(new BigDecimal("-200.00"));
        }

        @Test
        @DisplayName("Should handle single entity with all null aggregation values")
        void shouldHandleSingleEntityWithAllNullAggregationValues() {
            MedicalAccountAuditorDetailTechnologyEntity tech = createFullyPopulatedTechnology();
            tech.setAcceptedValueIps(null);
            tech.setNotAcceptedValueIps(null);
            tech.setGlosaValue(null);

            DebitNoteAuditorDetailEntity detail = new DebitNoteAuditorDetailEntity(tech);
            List<DebitNoteAuditorDetailEntity> details = Collections.singletonList(detail);

            ValidationResult result = DebitNoteTechnologiesPreviousValuesValidator.validateAndFill(details);

            assertThat(result.sumAcceptedValueIps()).isEqualTo(BigDecimal.ZERO);
            assertThat(result.sumNotAcceptedValueIps()).isEqualTo(BigDecimal.ZERO);
            assertThat(result.sumGlosaValue()).isEqualTo(BigDecimal.ZERO);
        }
    }

    // Helper method to create a fully populated technology entity
    private MedicalAccountAuditorDetailTechnologyEntity createFullyPopulatedTechnology() {
        MedicalAccountAuditorDetailTechnologyEntity tech = new MedicalAccountAuditorDetailTechnologyEntity();
        tech.setEpsRaisedValue(new BigDecimal("100.00"));
        tech.setEpsRatifiedValue(new BigDecimal("100.00"));
        tech.setEpsValidationResults("Valid");
        tech.setValidationObservation("Valid Observation");
        tech.setAcceptedValueIps(new BigDecimal("50.00"));
        tech.setNotAcceptedValueIps(new BigDecimal("25.00"));
        tech.setGlosaValue(new BigDecimal("75.00"));
        return tech;
    }
}
