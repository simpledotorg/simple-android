package org.simple.clinic.monthlyreports.list

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.simple.clinic.TestData
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

class MonthlyReportItemTest {

  private val dateTimeFormatter = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH)

  @Test
  fun `reports must be sorted with the newest month first`() {
    // given
    val augustReport = TestData.questionnaireResponse(
        uuid = UUID.fromString("9b0c5f6e-1a2b-4c3d-8e4f-5a6b7c8d9e01"),
        content = mapOf("month_date" to "2022-08-01", "submitted" to true)
    )
    val octoberReport = TestData.questionnaireResponse(
        uuid = UUID.fromString("6c7e2b3f-4d5a-4e8b-9f0c-1a2b3c4d5e66"),
        content = mapOf("month_date" to "2022-10-01", "submitted" to false)
    )
    val septemberReport = TestData.questionnaireResponse(
        uuid = UUID.fromString("2f4b7a1e-2c1f-4a59-8a9e-5a0a6d0c1b11"),
        content = mapOf("month_date" to "2022-09-01", "submitted" to true)
    )

    // when
    val items = MonthlyReportItem.from(listOf(augustReport, octoberReport, septemberReport), dateTimeFormatter)

    // then
    assertThat(items.map { it.questionnaireResponse })
        .containsExactly(octoberReport, septemberReport, augustReport)
        .inOrder()
    assertThat(items.map { it.month })
        .containsExactly("Oct 2022", "Sep 2022", "Aug 2022")
        .inOrder()
    assertThat(items.map { it.isSubmitted })
        .containsExactly(false, true, true)
        .inOrder()
  }
}
