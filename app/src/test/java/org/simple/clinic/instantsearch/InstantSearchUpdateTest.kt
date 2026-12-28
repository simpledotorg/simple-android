package org.simple.clinic.instantsearch

import androidx.paging.PagingData
import com.spotify.mobius.test.NextMatchers.hasEffects
import com.spotify.mobius.test.NextMatchers.hasModel
import com.spotify.mobius.test.NextMatchers.hasNoEffects
import com.spotify.mobius.test.NextMatchers.hasNoModel
import com.spotify.mobius.test.NextMatchers.hasNothing
import com.spotify.mobius.test.UpdateSpec
import com.spotify.mobius.test.UpdateSpec.assertThatNext
import org.junit.Test
import org.simple.clinic.TestData
import org.simple.clinic.instantsearch.InstantSearchProgressState.IN_PROGRESS
import org.simple.clinic.patient.OngoingNewPatientEntry
import org.simple.clinic.patient.PatientSearchCriteria
import org.simple.clinic.patient.businessid.Identifier
import org.simple.clinic.patient.businessid.Identifier.IdentifierType.BangladeshSharedHealthRecordId
import org.simple.clinic.patient.businessid.Identifier.IdentifierType.BpPassport
import org.simple.clinic.scanid.scannedqrcode.AddToExistingPatient
import org.simple.clinic.scanid.scannedqrcode.RegisterNewPatient
import java.util.UUID

class InstantSearchUpdateTest {

  private val updateSpec = UpdateSpec(InstantSearchUpdate(isSharedHealthRecordEnabled = false))
  private val identifier = TestData.identifier(
      value = "3e5500fe-e10e-4009-a0bb-3db9009fdef6",
      type = BpPassport
  )
  private val defaultModel = InstantSearchModel.create(identifier, null)

  @Test
  fun `when current facility is loaded and search query is not present, then update the model and load all patients`() {
    val facility = TestData.facility(
        uuid = UUID.fromString("a613b2fc-c91c-40a3-9e8b-6da7010ce51b"),
        name = "PHC Obvious"
    )

    updateSpec
        .given(defaultModel)
        .whenEvent(CurrentFacilityLoaded(facility))
        .then(assertThatNext(
            hasModel(defaultModel.facilityLoaded(facility)),
            hasEffects(LoadAllPatients(facility))
        ))
  }

  @Test
  fun `when current facility is loaded and search query is present, then update the model, prefill and validate the search query`() {
    val model = InstantSearchModel.create(
        additionalIdentifier = identifier,
        searchQuery = "Pat"
    )
    val facility = TestData.facility(
        uuid = UUID.fromString("a613b2fc-c91c-40a3-9e8b-6da7010ce51b"),
        name = "PHC Obvious"
    )

    updateSpec
        .given(model)
        .whenEvent(CurrentFacilityLoaded(facility))
        .then(assertThatNext(
            hasModel(model.facilityLoaded(facility)),
            hasEffects(PrefillSearchQuery("Pat"), ValidateSearchQuery("Pat"))
        ))
  }

  @Test
  fun `when search query is validated before the current facility is loaded, then do nothing`() {
    val model = InstantSearchModel.create(
        additionalIdentifier = null,
        searchQuery = "98146050888"
    )

    updateSpec
        .given(model)
        .whenEvent(SearchQueryValidated(InstantSearchValidator.Result.Valid("98146050888")))
        .then(assertThatNext(hasNothing()))
  }

  @Test
  fun `when all patients are loaded, then show patient search results if the search query is empty`() {
    val patients = PagingData.from(listOf(
        TestData.patientSearchResult(
            uuid = UUID.fromString("4b991b4d-6c19-4ec5-9524-7d478754775e")
        )
    ))
    val facility = TestData.facility(
        uuid = UUID.fromString("69d8f870-2499-47e3-8775-e39cf7cdab52"),
        name = "PHC Obvious"
    )
    val facilityLoadedModel = defaultModel
        .facilityLoaded(facility)

    updateSpec
        .given(facilityLoadedModel)
        .whenEvent(AllPatientsInFacilityLoaded(patients))
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(ShowAllPatients(patients, facility))
        ))
  }

  @Test
  fun `when search results are loaded, then show the patient search results if the query is not empty`() {
    val patients = PagingData.from(listOf(
        TestData.patientSearchResult(
            uuid = UUID.fromString("0f27dabe-5a9e-41ce-bf3c-e0c6fd6a4a6a")
        )
    ))
    val facility = TestData.facility(
        uuid = UUID.fromString("34eb57a9-d80a-4f43-9f89-1e2dade3de3f"),
        name = "PHC Obvious"
    )
    val searchQuery = "Pat"
    val searchQueryModel = defaultModel
        .facilityLoaded(facility)
        .searchQueryChanged("Pat")

    updateSpec
        .given(searchQueryModel)
        .whenEvent(SearchResultsLoaded(patients))
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(ShowPatientSearchResults(patients, facility, searchQuery))
        ))
  }

  @Test
  fun `when search query is valid, then load search results`() {
    val facility = TestData.facility(
        uuid = UUID.fromString("f7951ae6-e6c0-4b79-bf3e-2ddd637fa7b4"),
        name = "PHC Obvious"
    )
    val searchQueryModel = defaultModel
        .facilityLoaded(facility)
        .searchQueryChanged("Pat")

    updateSpec
        .given(searchQueryModel)
        .whenEvent(SearchQueryValidated(InstantSearchValidator.Result.Valid("Pat")))
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(
                SearchWithCriteria(PatientSearchCriteria.Name("Pat", identifier), facility)
            )
        ))
  }

  @Test
  fun `when search query is empty, then load all patients`() {
    val facility = TestData.facility(
        uuid = UUID.fromString("b3c2ebfb-dfe9-4d8d-8a04-cb29c8f1b9e6"),
        name = "PHC Obvious"
    )
    val facilityLoadedModel = defaultModel
        .facilityLoaded(facility)

    updateSpec
        .given(facilityLoadedModel)
        .whenEvent(SearchQueryValidated(InstantSearchValidator.Result.Empty))
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(
                LoadAllPatients(facility)
            )
        ))
  }

  @Test
  fun `when search result is clicked and has no additional identifier, then open patient summary`() {
    val patientUuid = UUID.fromString("f607be71-630d-4adb-8d3a-76fdf347fe8a")
    val facility = TestData.facility(
        uuid = UUID.fromString("885c6339-9a96-4c8d-bfea-7eea74de6862"),
        name = "PHC Obvious"
    )
    val model = InstantSearchModel
        .create(additionalIdentifier = null, searchQuery = null)
        .facilityLoaded(facility)
        .searchQueryChanged("Pat")

    updateSpec
        .given(model)
        .whenEvent(SearchResultClicked(patientUuid))
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(OpenPatientSummary(patientUuid))
        ))
  }

  @Test
  fun `when the search result is clicked from the scanning qr code flow, open the link id with patient screen`() {
    val patientUuid = UUID.fromString("f607be71-630d-4adb-8d3a-76fdf347fe8a")
    val identifier = TestData.identifier("123456", BpPassport)
    val facility = TestData.facility(
        uuid = UUID.fromString("658d2987-411e-47a4-97c6-84f8b0f072c0"),
        name = "PHC Obvious"
    )
    val model = InstantSearchModel
        .create(additionalIdentifier = identifier, searchQuery = null)
        .facilityLoaded(facility)
        .searchQueryChanged("Pat")

    updateSpec
        .given(model)
        .whenEvent(SearchResultClicked(patientUuid))
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(OpenLinkIdWithPatientScreen(patientUuid, identifier))
        ))
  }

  @Test
  fun `when search query is changed, then search for patients`() {
    val facility = TestData.facility(
        uuid = UUID.fromString("76b89c39-1bc4-4560-9a44-0381c59b58d0"),
        name = "PHC Obvious"
    )
    val facilityLoadedModel = defaultModel
        .facilityLoaded(facility)

    updateSpec
        .given(facilityLoadedModel)
        .whenEvent(SearchQueryChanged("Pat"))
        .then(assertThatNext(
            hasModel(facilityLoadedModel.searchQueryChanged("Pat")),
            hasEffects(ValidateSearchQuery("Pat"))
        ))
  }

  @Test
  fun `when search query is changed and is same as search query in model, then do nothing`() {
    val facility = TestData.facility(
        uuid = UUID.fromString("76b89c39-1bc4-4560-9a44-0381c59b58d0"),
        name = "PHC Obvious"
    )
    val facilityLoadedModel = defaultModel
        .facilityLoaded(facility)
        .searchQueryChanged("Pat")

    updateSpec
        .given(facilityLoadedModel)
        .whenEvent(SearchQueryChanged("Pat"))
        .then(assertThatNext(
            hasNothing()
        ))
  }

  @Test
  fun `when ongoing patient entry is saved, then open patient entry screen`() {
    val facility = TestData.facility()
    val searchQueryModel = defaultModel
        .facilityLoaded(facility)
        .searchQueryChanged("Pat")

    updateSpec
        .given(searchQueryModel)
        .whenEvent(SavedNewOngoingPatientEntry)
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(OpenPatientEntryScreen(facility))
        ))
  }

  @Test
  fun `when register new patient is clicked with bp passport, then save ongoing patient entry with identifier and without alternateId id`() {
    val facility = TestData.facility()
    val searchQueryModel = defaultModel
        .facilityLoaded(facility)
        .searchQueryChanged("Pat")

    val ongoingPatientEntry = OngoingNewPatientEntry.fromFullName("Pat")
        .withIdentifier(identifier)
        .copy(alternateId = null)

    updateSpec
        .given(searchQueryModel)
        .whenEvent(RegisterNewPatientClicked)
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(SaveNewOngoingPatientEntry(ongoingPatientEntry))
        ))
  }

  @Test
  fun `when register new patient is clicked with an SHR ID, then save ongoing patient entry with the SHR ID and without a bp passport`() {
    val shrId = Identifier("91234567890", BangladeshSharedHealthRecordId)
    val model = InstantSearchModel
        .create(additionalIdentifier = shrId, searchQuery = null)
        .facilityLoaded(TestData.facility(uuid = UUID.fromString("2bd05cc3-5c16-464d-87e1-25b6b1a8a99a")))

    updateSpec
        .given(model)
        .whenEvent(RegisterNewPatientClicked)
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(SaveNewOngoingPatientEntry(OngoingNewPatientEntry.fromFullName("").withShrId(shrId)))
        ))
  }

  @Test
  fun `when register new patient is selected in blank scanned qr code sheet, then register new patient`() {
    val ongoingPatientEntry = OngoingNewPatientEntry.fromFullName("")
        .withIdentifier(identifier)

    val facility = TestData.facility(
        uuid = UUID.fromString("2bd05cc3-5c16-464d-87e1-25b6b1a8a99a")
    )
    val facilityLoadedModel = defaultModel
        .facilityLoaded(facility)

    updateSpec
        .given(facilityLoadedModel)
        .whenEvent(BlankScannedQrCodeResultReceived(RegisterNewPatient))
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(SaveNewOngoingPatientEntry(ongoingPatientEntry))
        ))
  }

  @Test
  fun `when add to existing patient is selected in blank scanned qr code sheet, then show keyboard`() {
    val facility = TestData.facility(
        uuid = UUID.fromString("2bd05cc3-5c16-464d-87e1-25b6b1a8a99a")
    )
    val facilityLoadedModel = defaultModel
        .facilityLoaded(facility)

    updateSpec
        .given(facilityLoadedModel)
        .whenEvent(BlankScannedQrCodeResultReceived(AddToExistingPatient))
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(ShowKeyboard)
        ))
  }

  @Test
  fun `when open qr code scanner is clicked, then open qr code scanner`() {
    updateSpec
        .given(defaultModel)
        .whenEvent(OpenQrCodeScannerClicked())
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(OpenQrCodeScanner)
        ))
  }

  @Test
  fun `when search results are being loaded, then update the ui to show progress`() {
    updateSpec
        .given(defaultModel)
        .whenEvent(SearchResultsLoadStateChanged(IN_PROGRESS))
        .then(assertThatNext(
            hasModel(defaultModel.loadStateChanged(IN_PROGRESS)),
            hasNoEffects()
        ))
  }

  @Test
  fun `when instant search screen is shown, then prefill and validate search query if facility is loaded and has search query and show keyboard if there is no additional identifier`() {
    val facility = TestData.facility(
        uuid = UUID.fromString("1c3c133a-47f4-4616-9cc9-5c00b0115bd1"),
        name = "PHC Obvious"
    )
    val modelWithoutIdentifier = InstantSearchModel.create(
        additionalIdentifier = null,
        searchQuery = "Ram"
    ).facilityLoaded(facility)

    updateSpec
        .given(modelWithoutIdentifier)
        .whenEvent(InstantSearchScreenShown)
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(ShowKeyboard, PrefillSearchQuery("Ram"), ValidateSearchQuery("Ram"))
        ))
  }

  @Test
  fun `when instant search screen is shown with an additional identifier, then do not show keyboard`() {
    updateSpec
        .given(defaultModel)
        .whenEvent(InstantSearchScreenShown)
        .then(assertThatNext(
            hasNoModel(),
            hasNoEffects()
        ))
  }

  @Test
  fun `when instant search screen is shown with an additional identifier in an shr facility, then show keyboard to add to existing patient`() {
    val shrUpdateSpec = UpdateSpec(InstantSearchUpdate(isSharedHealthRecordEnabled = true))

    shrUpdateSpec
        .given(defaultModel)
        .whenEvent(InstantSearchScreenShown)
        .then(assertThatNext(
            hasNoModel(),
            hasEffects(ShowKeyboard)
        ))
  }
}
