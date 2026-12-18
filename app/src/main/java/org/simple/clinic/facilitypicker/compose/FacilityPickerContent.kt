package org.simple.clinic.facilitypicker.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.filterIsInstance
import org.simple.clinic.R
import org.simple.clinic.common.ui.theme.SimpleTheme
import org.simple.clinic.facility.Facility
import org.simple.clinic.facility.FacilityConfig
import org.simple.clinic.facility.change.FacilityListItem
import org.simple.clinic.facility.change.FacilityListItem.FacilityOption
import org.simple.clinic.facility.change.FacilityListItem.FacilityOption.Address
import org.simple.clinic.facility.change.FacilityListItem.FacilityOption.Name
import org.simple.clinic.facility.change.FacilityListItem.Header
import org.simple.clinic.patient.SyncStatus
import java.time.Instant
import java.util.UUID

const val FACILITY_PICKER_SEARCH_TEST_TAG = "FACILITY_PICKER_SEARCH"
const val FACILITY_PICKER_BACK_TEST_TAG = "FACILITY_PICKER_BACK"
const val FACILITY_PICKER_PROGRESS_TEST_TAG = "FACILITY_PICKER_PROGRESS"
const val FACILITY_PICKER_LIST_TEST_TAG = "FACILITY_PICKER_LIST"

@Composable
fun FacilityPickerContent(
    searchQuery: String,
    showProgress: Boolean,
    facilityItems: List<FacilityListItem>,
    onSearchQueryChange: (String) -> Unit,
    onFacilityClick: (Facility) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val keyboardController = LocalSoftwareKeyboardController.current

  Column(modifier = modifier.fillMaxSize()) {
    FacilityPickerAppBar(
        searchQuery = searchQuery,
        showProgress = showProgress,
        onSearchQueryChange = onSearchQueryChange,
        onBackClick = onBackClick
    )

    FacilityList(
        modifier = Modifier.weight(1f),
        facilityItems = facilityItems,
        onDragStart = { keyboardController?.hide() },
        onFacilityClick = onFacilityClick
    )
  }
}

@Composable
private fun FacilityPickerAppBar(
    searchQuery: String,
    showProgress: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onBackClick: () -> Unit,
) {
  val accentColor = colorResource(org.simple.clinic.common.R.color.simple_light_blue_500)
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current
  var hasFocus by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
    keyboardController?.hide()
  }

  Surface(
      color = SimpleTheme.colors.material.surface,
      elevation = 4.dp
  ) {
    Column(modifier = Modifier.statusBarsPadding()) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .height(56.dp),
          verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
            modifier = Modifier.width(56.dp),
            contentAlignment = Alignment.Center
        ) {
          IconButton(
              modifier = Modifier.testTag(FACILITY_PICKER_BACK_TEST_TAG),
              onClick = onBackClick
          ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_24dp),
                contentDescription = null,
                tint = SimpleTheme.colors.material.onSurface
            )
          }
        }

        BasicTextField(
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .onFocusChanged { hasFocus = it.isFocused }
                .testTag(FACILITY_PICKER_SEARCH_TEST_TAG),
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            singleLine = true,
            textStyle = SimpleTheme.typography.material.body1.copy(color = SimpleTheme.colors.material.onSurface),
            cursorBrush = SolidColor(accentColor),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
                showKeyboardOnFocus = false
            ),
            decorationBox = { innerTextField ->
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) {
                  if (searchQuery.isEmpty()) {
                    Text(
                        text = stringResource(R.string.facilitypicker_search_hint),
                        style = SimpleTheme.typography.material.body1,
                        color = SimpleTheme.colors.onSurface67,
                        maxLines = 1
                    )
                  }
                  innerTextField()
                }

                if (hasFocus && searchQuery.isNotEmpty()) {
                  IconButton(onClick = { onSearchQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = null,
                        tint = SimpleTheme.colors.onSurface67
                    )
                  }
                }
              }
            }
        )
      }

      if (showProgress) {
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(FACILITY_PICKER_PROGRESS_TEST_TAG),
            color = accentColor
        )
      }
    }
  }
}

@Composable
private fun FacilityList(
    facilityItems: List<FacilityListItem>,
    onDragStart: () -> Unit,
    onFacilityClick: (Facility) -> Unit,
    modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val itemKeys = remember(facilityItems) { itemKeys(facilityItems) }

  LaunchedEffect(listState) {
    listState.interactionSource.interactions
        .filterIsInstance<DragInteraction.Start>()
        .collect { onDragStart() }
  }

  LazyColumn(
      modifier = modifier
          .fillMaxWidth()
          .testTag(FACILITY_PICKER_LIST_TEST_TAG),
      state = listState,
      contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.spacing_8))
  ) {
    itemsIndexed(
        items = facilityItems,
        key = { index, _ -> itemKeys[index] },
        contentType = { _, item -> item::class.simpleName }
    ) { _, item ->
      when (item) {
        is Header -> FacilityListHeader(header = item)
        is FacilityOption -> FacilityOptionItem(
            option = item,
            onClick = onFacilityClick
        )
      }
    }
  }
}

private fun itemKeys(items: List<FacilityListItem>): List<Any> {
  var isInSuggestedSection = false

  return items.map { item ->
    when (item) {
      is Header.SuggestedFacilities -> {
        isInSuggestedSection = true
        "suggested_facilities_header"
      }
      is Header.AllFacilities -> {
        isInSuggestedSection = false
        "all_facilities_header"
      }
      is FacilityOption -> if (isInSuggestedSection) "suggested_${item.facility.uuid}" else item.facility.uuid
    }
  }
}

@Composable
private fun FacilityListHeader(header: Header) {
  val text = when (header) {
    is Header.SuggestedFacilities -> stringResource(R.string.facilitypicker_header_suggested_facilities)
    is Header.AllFacilities -> stringResource(R.string.facilitypicker_header_all_facilities)
  }
  val topSpacing = if (header.hasSpacingWithPreviousSection) {
    dimensionResource(R.dimen.registrationfacilities_header_top_spacing_with_previous_section)
  } else {
    0.dp
  }

  Text(
      modifier = Modifier
          .fillMaxWidth()
          .padding(top = topSpacing)
          .padding(
              start = dimensionResource(R.dimen.spacing_16),
              top = dimensionResource(R.dimen.spacing_24),
              end = dimensionResource(R.dimen.spacing_16),
              bottom = dimensionResource(R.dimen.spacing_8)
          ),
      text = text.uppercase(),
      style = SimpleTheme.typography.tag,
      color = SimpleTheme.colors.onSurface67
  )
}

@Composable
private fun FacilityOptionItem(
    option: FacilityOption,
    onClick: (Facility) -> Unit,
) {
  val highlightColor = colorResource(org.simple.clinic.common.R.color.search_query_highlight)
  val name = when (val name = option.name) {
    is Name.Highlighted -> buildAnnotatedString {
      append(name.text)
      addStyle(SpanStyle(background = highlightColor), name.highlightStart, name.highlightEnd)
    }
    is Name.Plain -> AnnotatedString(name.text)
  }
  val address = when (val address = option.address) {
    is Address.WithStreet -> stringResource(
        R.string.facilitypicker_facility_address_with_street,
        address.street,
        address.district,
        address.state
    )
    is Address.WithoutStreet -> stringResource(
        R.string.facilitypicker_facility_address_without_street,
        address.district,
        address.state
    )
  }

  Card(
      modifier = Modifier
          .fillMaxWidth()
          .padding(
              start = dimensionResource(R.dimen.spacing_8),
              top = dimensionResource(R.dimen.spacing_8),
              end = dimensionResource(R.dimen.spacing_8)
          )
  ) {
    Column(
        modifier = Modifier
            .clickable { onClick(option.facility) }
            .padding(dimensionResource(R.dimen.spacing_16))
    ) {
      Text(
          text = name,
          style = SimpleTheme.typography.material.body1,
          color = SimpleTheme.colors.material.primary
      )
      Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_4)))
      Text(
          text = address,
          style = SimpleTheme.typography.material.body2,
          color = SimpleTheme.colors.onSurface67
      )
    }
  }
}

private fun previewFacility(
    uuid: UUID,
    name: String
) = Facility(
    uuid = uuid,
    name = name,
    facilityType = null,
    streetAddress = null,
    villageOrColony = null,
    district = "Bathinda",
    state = "Punjab",
    country = "India",
    pinCode = null,
    protocolUuid = null,
    groupUuid = null,
    location = null,
    createdAt = Instant.EPOCH,
    updatedAt = Instant.EPOCH,
    syncStatus = SyncStatus.DONE,
    deletedAt = null,
    config = FacilityConfig(
        diabetesManagementEnabled = false,
        teleconsultationEnabled = false,
        monthlyScreeningReportsEnabled = false,
        monthlySuppliesReportsEnabled = false
    ),
    syncGroup = ""
)

@Preview
@Composable
private fun FacilityPickerContentPreview() {
  SimpleTheme {
    FacilityPickerContent(
        searchQuery = "PHC",
        showProgress = false,
        facilityItems = listOf(
            Header.SuggestedFacilities(hasSpacingWithPreviousSection = false),
            FacilityOption(
                facility = previewFacility(UUID.fromString("0a4fdc3c-1f25-4a57-8f8b-2b3e6e1b7a01"), "PHC Obvious"),
                name = Name.Highlighted(text = "PHC Obvious", highlightStart = 0, highlightEnd = 3),
                address = Address.WithStreet(street = "Gandhi Road", district = "Bathinda", state = "Punjab")
            ),
            Header.AllFacilities(hasSpacingWithPreviousSection = true),
            FacilityOption(
                facility = previewFacility(UUID.fromString("7c3e5b52-5a77-4a4c-9d1d-4f9b8a2e6c02"), "PHC Bagta"),
                name = Name.Highlighted(text = "PHC Bagta", highlightStart = 0, highlightEnd = 3),
                address = Address.WithoutStreet(district = "Bathinda", state = "Punjab")
            )
        ),
        onSearchQueryChange = {},
        onFacilityClick = {},
        onBackClick = {}
    )
  }
}

@Preview
@Composable
private fun FacilityPickerContentLoadingPreview() {
  SimpleTheme {
    FacilityPickerContent(
        searchQuery = "",
        showProgress = true,
        facilityItems = emptyList(),
        onSearchQueryChange = {},
        onFacilityClick = {},
        onBackClick = {}
    )
  }
}

@Preview
@Composable
private fun FacilityPickerContentLongTextPreview() {
  SimpleTheme {
    FacilityPickerContent(
        searchQuery = "",
        showProgress = false,
        facilityItems = listOf(
            Header.AllFacilities(hasSpacingWithPreviousSection = false),
            FacilityOption(
                facility = previewFacility(
                    UUID.fromString("1e9f3d47-6b2a-4c1e-8a6f-3d5c7b9e1f03"),
                    "Community Health Centre Kalyan Sukha Dhanaula Barnala District Hospital Annexe"
                ),
                name = Name.Plain("Community Health Centre Kalyan Sukha Dhanaula Barnala District Hospital Annexe"),
                address = Address.WithStreet(
                    street = "Near the old bus stand, behind the government senior secondary school",
                    district = "Sri Muktsar Sahib",
                    state = "Punjab"
                )
            )
        ),
        onSearchQueryChange = {},
        onFacilityClick = {},
        onBackClick = {}
    )
  }
}
