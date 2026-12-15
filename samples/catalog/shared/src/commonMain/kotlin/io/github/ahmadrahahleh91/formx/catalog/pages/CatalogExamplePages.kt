package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.runtime.Composable
import io.github.ahmadrahahleh91.formx.catalog.pages.advanced.ColorPickerExample
import io.github.ahmadrahahleh91.formx.catalog.pages.advanced.DateRangePickerExample
import io.github.ahmadrahahleh91.formx.catalog.pages.advanced.LocationPickerExample
import io.github.ahmadrahahleh91.formx.catalog.pages.advanced.MoneyInputExample
import io.github.ahmadrahahleh91.formx.catalog.pages.advanced.OtpInputExample
import io.github.ahmadrahahleh91.formx.catalog.pages.advanced.PhoneInputExample
import io.github.ahmadrahahleh91.formx.catalog.pages.advanced.RatingInputExample
import io.github.ahmadrahahleh91.formx.catalog.pages.advanced.SelectsExample
import io.github.ahmadrahahleh91.formx.catalog.pages.advanced.SignatureInputExample
import io.github.ahmadrahahleh91.formx.catalog.pages.advanced.SliderInputExample
import io.github.ahmadrahahleh91.formx.catalog.pages.custom.FullyCustomFormExample

/** One independently addressable, full-screen catalog example. */
internal interface CatalogExamplePage {
    val destination: CatalogDestination

    @Composable fun Content()
}

internal data object SignInPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.SIGN_IN

    @Composable override fun Content() = SignInExample()
}

internal data object RegistrationPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.REGISTRATION

    @Composable override fun Content() = RegistrationExample()
}

internal data object CheckoutPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.CHECKOUT

    @Composable override fun Content() = CheckoutExample()
}

internal data object AddressBookPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.ADDRESSES

    @Composable override fun Content() = AddressBookExample()
}

internal data object EmergencyContactsPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.CONTACTS

    @Composable override fun Content() = ContactsExample()
}

internal data object CustomerProfilePage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.CUSTOMER_PROFILE

    @Composable override fun Content() = CustomerProfileExample()
}

internal data object ServiceRequestPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.SERVICE_REQUEST

    @Composable override fun Content() = ServiceRequestExample()
}

internal data object EditServiceRequestPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.EDIT_SERVICE_REQUEST

    @Composable override fun Content() = EditServiceRequestExample()
}

internal data object TableReservationPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.TABLE_RESERVATION

    @Composable override fun Content() = TableReservationExample()
}

internal data object DateRangePage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.DATE_RANGE

    @Composable override fun Content() = DateRangeExample()
}

internal data object ConditionalFieldsPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.CONDITIONAL_FIELDS

    @Composable override fun Content() = ConditionalFieldsExample()
}

internal data object CustomerLookupPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.CUSTOMER_LOOKUP

    @Composable override fun Content() = CustomerLookupExample()
}

internal data object ListValidationPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.LIST_VALIDATION

    @Composable override fun Content() = ListValidationExample()
}

internal data object CustomerSearchPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.CUSTOMER_SEARCH

    @Composable override fun Content() = CustomerSearchExample()
}

internal data object NumericInputPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.NUMERIC_INPUT

    @Composable override fun Content() = NumericInputExample()
}

internal data object InputMaskPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.INPUT_MASK

    @Composable override fun Content() = InputMaskExample()
}

internal data object SubmissionPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.SUBMISSION

    @Composable override fun Content() = SubmissionExample()
}

internal data object UnsavedChangesPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.UNSAVED_CHANGES

    @Composable override fun Content() = UnsavedChangesExample()
}

internal data object AnalyticsPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.ANALYTICS

    @Composable override fun Content() = AnalyticsExample()
}

internal data object AccessibilityPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.ACCESSIBILITY

    @Composable override fun Content() = AccessibilityExample()
}

internal data object CustomThemePage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.CUSTOM_THEME

    @Composable override fun Content() = CustomThemeExample()
}

internal data object FullyCustomFormPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.FULLY_CUSTOM_FORM

    @Composable override fun Content() = FullyCustomFormExample()
}

internal data object SelectsPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.SELECTS

    @Composable override fun Content() = SelectsExample()
}

internal data object DateRangePickerPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.DATE_RANGE_PICKER

    @Composable override fun Content() = DateRangePickerExample()
}

internal data object MoneyInputPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.MONEY_INPUT

    @Composable override fun Content() = MoneyInputExample()
}

internal data object PhoneInputPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.PHONE_INPUT

    @Composable override fun Content() = PhoneInputExample()
}

internal data object OtpInputPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.OTP_INPUT

    @Composable override fun Content() = OtpInputExample()
}

internal data object RatingInputPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.RATING_INPUT

    @Composable override fun Content() = RatingInputExample()
}

internal data object SliderInputPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.SLIDER_INPUT

    @Composable override fun Content() = SliderInputExample()
}

internal data object ColorPickerPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.COLOR_PICKER

    @Composable override fun Content() = ColorPickerExample()
}

internal data object SignatureInputPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.SIGNATURE_INPUT

    @Composable override fun Content() = SignatureInputExample()
}

internal data object LocationPickerPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.LOCATION_PICKER

    @Composable override fun Content() = LocationPickerExample()
}

internal data object ErrorNavigationPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.ERROR_NAVIGATION

    @Composable override fun Content() = ErrorNavigationExample()
}

internal data object PreferencesPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.PREFERENCES

    @Composable override fun Content() = PreferencesExample()
}

internal data object AdaptiveControlsPage : CatalogExamplePage {
    override val destination: CatalogDestination = CatalogDestination.ADAPTIVE_CONTROLS

    @Composable override fun Content() = AdaptiveControlsExample()
}

private data class ComponentLabPage(override val destination: CatalogDestination) : CatalogExamplePage {
    @Composable override fun Content() = ComponentLab(destination)
}

internal data object ExpenseClaimPage : CatalogExamplePage {
    override val destination = CatalogDestination.EXPENSE_CLAIM
    @Composable override fun Content() = ExpenseClaimExample()
}

internal data object VisitBookingPage : CatalogExamplePage {
    override val destination = CatalogDestination.VISIT_BOOKING
    @Composable override fun Content() = VisitBookingExample()
}

internal val catalogExamplePages: List<CatalogExamplePage> =
    CatalogDestination.entries.filter { it.name.startsWith("LAB_") }.map(::ComponentLabPage) + listOf(
        VisitBookingPage,
        ExpenseClaimPage,
        AdaptiveControlsPage,
        SignInPage,
        FullyCustomFormPage,
        SelectsPage,
        DateRangePickerPage,
        MoneyInputPage,
        PhoneInputPage,
        OtpInputPage,
        RatingInputPage,
        SliderInputPage,
        ColorPickerPage,
        SignatureInputPage,
        LocationPickerPage,
        RegistrationPage,
        CheckoutPage,
        AddressBookPage,
        EmergencyContactsPage,
        CustomerProfilePage,
        ServiceRequestPage,
        EditServiceRequestPage,
        TableReservationPage,
        DateRangePage,
        ConditionalFieldsPage,
        CustomerLookupPage,
        ListValidationPage,
        CustomerSearchPage,
        NumericInputPage,
        InputMaskPage,
        SubmissionPage,
        UnsavedChangesPage,
        AnalyticsPage,
        AccessibilityPage,
        CustomThemePage,
        ErrorNavigationPage,
        PreferencesPage,
    )

internal fun CatalogDestination.page(): CatalogExamplePage = catalogExamplePages.first {
    it.destination == this
}
