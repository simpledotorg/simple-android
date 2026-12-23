package org.simple.clinic.cvdrisk

import org.junit.Assert.assertEquals
import org.junit.Test
import org.simple.clinic.TestData
import org.simple.clinic.cvdrisk.calculator.NonLabBasedCVDRiskCalculator
import org.simple.clinic.medicalhistory.Answer
import org.simple.clinic.patient.Gender

class NonLabBasedCVDRiskCalculatorTest {

  private val nonLabBasedCVDRiskCalculationSheet = TestData.nonLabBasedCVDRiskCalculationSheet()
  private val cvdRiskCalculator = NonLabBasedCVDRiskCalculator(
      nonLabBasedCVDRiskCalculationSheet = { nonLabBasedCVDRiskCalculationSheet }
  )

  @Test
  fun `should return exact risk for matching data`() {
    val cvdRiskInput = NonLabBasedCVDRiskInput(
        gender = Gender.Female,
        age = 40,
        systolic = 130,
        isSmoker = Answer.Yes,
        bmi = 27f
    )

    val risk = cvdRiskCalculator.calculateCvdRisk(cvdRiskInput)
    assertEquals(CVDRiskRange(5, 5), risk)
  }

  @Test
  fun `should return risk range when bmi is not specified`() {
    val cvdRiskInput = NonLabBasedCVDRiskInput(
        gender = Gender.Female,
        age = 40,
        systolic = 130,
        isSmoker = Answer.Yes,
        bmi = null
    )
    val risk = cvdRiskCalculator.calculateCvdRisk(cvdRiskInput)
    assertEquals(CVDRiskRange(5, 5), risk)
  }

  @Test
  fun `should return null when no matching data`() {
    val cvdRiskInput = NonLabBasedCVDRiskInput(
        gender = Gender.Male,
        age = 80,
        systolic = 200,
        isSmoker = Answer.Yes,
        bmi = 40f
    )
    val risk = cvdRiskCalculator.calculateCvdRisk(cvdRiskInput)
    assertEquals(null, risk)
  }

  @Test
  fun `should handle nonsmoking data correctly`() {
    val cvdRiskInput = NonLabBasedCVDRiskInput(
        gender = Gender.Male,
        age = 40,
        systolic = 125,
        isSmoker = Answer.No,
        bmi = 27f
    )
    val risk = cvdRiskCalculator.calculateCvdRisk(cvdRiskInput)
    assertEquals(CVDRiskRange(3, 3), risk)
  }

  @Test
  fun `should return risk range when smoking is unanswered`() {
    val cvdRiskInput = NonLabBasedCVDRiskInput(
        gender = Gender.Male,
        age = 40,
        systolic = 125,
        isSmoker = Answer.Unanswered,
        bmi = 27f
    )
    val risk = cvdRiskCalculator.calculateCvdRisk(cvdRiskInput)
    assertEquals(CVDRiskRange(3, 6), risk)
  }

  @Test
  fun `should return risk range when bmi and smoking is not specified`() {
    val cvdRiskInput = NonLabBasedCVDRiskInput(
        gender = Gender.Male,
        age = 40,
        systolic = 125,
    )
    val risk = cvdRiskCalculator.calculateCvdRisk(cvdRiskInput)
    assertEquals(CVDRiskRange(3, 6), risk)
  }

  @Test
  fun `should use the bmi range that contains the bmi, also just below the next range`() {
    val expectedRiskForBmi = mapOf(
        19.9f to 1,
        19.95f to 1,
        19.99f to 1,
        20f to 2,
        24.9f to 2,
        24.98f to 2,
        25f to 3,
        29.9f to 3,
        29.95f to 3,
        30f to 4,
        34.9f to 4,
        34.99f to 4,
        35f to 5,
        35.01f to 5,
    )
    val calculator = NonLabBasedCVDRiskCalculator(
        nonLabBasedCVDRiskCalculationSheet = { sheetWithOneRiskPerBmiRange() }
    )

    val riskForBmi = expectedRiskForBmi.mapValues { (bmi, _) ->
      calculator.calculateCvdRisk(NonLabBasedCVDRiskInput(
          gender = Gender.Male,
          age = 55,
          systolic = 150,
          isSmoker = Answer.No,
          bmi = bmi
      ))
    }

    assertEquals(expectedRiskForBmi.mapValues { (_, risk) -> CVDRiskRange(risk, risk) }, riskForBmi)
  }

  private fun sheetWithOneRiskPerBmiRange(): NonLabBasedCVDRiskCalculationSheet {
    val entries = listOf("< 20", "20 - 24", "25 - 29", "30 - 35", "> 35").mapIndexed { index, bmiRange ->
      NonLabBasedRiskEntry(systolic = "140 - 159", bmi = bmiRange, risk = index + 1)
    }
    val ageData = AgeData(
        age40to44 = entries,
        age45to49 = entries,
        age50to54 = entries,
        age55to59 = entries,
        age60to64 = entries,
        age65to69 = entries,
        age70to74 = entries
    )

    return NonLabBasedCVDRiskCalculationSheet(
        women = Women(smoking = ageData, nonSmoking = ageData),
        men = Men(smoking = ageData, nonSmoking = ageData)
    )
  }
}
