package org.simple.clinic.monthlyreports.list

import org.simple.clinic.monthlyreports.util.getMonthlyReportFormattedMonthString
import org.simple.clinic.monthlyreports.util.getMonthlyReportSubmitStatus
import org.simple.clinic.monthlyreports.util.parseMonthlyReportMonthStringToLocalDate
import org.simple.clinic.questionnaireresponse.QuestionnaireResponse
import java.time.format.DateTimeFormatter

data class MonthlyReportItem(
    val questionnaireResponse: QuestionnaireResponse,
    val dateTimeFormatter: DateTimeFormatter
) {

  companion object {
    fun from(
        questionnaireResponses: List<QuestionnaireResponse>,
        dateTimeFormatter: DateTimeFormatter
    ): List<MonthlyReportItem> {
      return questionnaireResponses
          .sortedByDescending { parseMonthlyReportMonthStringToLocalDate(it.content) }
          .map {
            MonthlyReportItem(
                questionnaireResponse = it,
                dateTimeFormatter = dateTimeFormatter
            )
          }
    }
  }

  val isSubmitted: Boolean
    get() = getMonthlyReportSubmitStatus(questionnaireResponse.content)

  val month: String
    get() = getMonthlyReportFormattedMonthString(questionnaireResponse.content, dateTimeFormatter)
}
