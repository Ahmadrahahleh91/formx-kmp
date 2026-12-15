package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

internal enum class CatalogDestination(
    val title: String,
    val description: String,
    val capability: String,
) {
    HOME("FormX Compose", "", ""),
    LAB_TEXT("Text field", "Label, placeholder, supporting text and icons.", "FormOutlinedTextField"),
    LAB_TEXTAREA("Text area", "Multiline input and line limits.", "FormTextArea"),
    LAB_PASSWORD("Password", "Secure entry and visibility.", "FormPasswordField"),
    LAB_MASK("Masked input", "Formatted display and clean digits.", "FormMaskedTextField"),
    LAB_NUMBER("Number field", "Typed integers and bounds.", "FormNumberTextField"),
    LAB_PHONE("Phone field", "Country selection and international number.", "FormPhoneField"),
    LAB_MONEY("Money field", "Currency and exact minor units.", "FormMoneyField"),
    LAB_OTP("OTP field", "4, 6 or 8 digit verification.", "FormOtpField"),
    LAB_CHECKBOX("Checkbox", "Checked, unchecked and disabled.", "FormCheckbox"),
    LAB_SWITCH("Switch", "Material or platform renderer.", "FormSwitch"),
    LAB_RADIO("Radio group", "Single typed choice.", "FormRadioGroup"),
    LAB_SEGMENT("Segmented control", "Material or platform, unavailable option.", "FormSegmentedField"),
    LAB_SELECT("Single select", "Typed selection, empty options.", "FormSelectField"),
    LAB_MULTI("Multi-select", "Selection limits and collection validation.", "FormMultiSelectField"),
    LAB_LOOKUP("Lookup field", "Typed IDs and empty results.", "FormLookupField"),
    LAB_AUTO("Autocomplete", "Search, loading and empty results.", "FormAutocompleteField"),
    LAB_DATE("Date picker", "Material and all four Apple styles.", "FormDatePickerField"),
    LAB_TIME("Time picker", "12/24-hour display and Apple styles.", "FormTimePickerField"),
    LAB_RANGE("Date range picker", "Typed start and end dates.", "FormDateRangePickerField"),
    LAB_SLIDER("Slider", "Continuous or stepped, platform style.", "FormSliderField"),
    LAB_STEPPER("Number counter", "Bounds and step size.", "FormNumberCounter"),
    LAB_RATING("Rating", "Selectable star count.", "FormRatingField"),
    LAB_COLOR("Color picker", "Typed ARGB swatches.", "FormColorPickerField"),
    LAB_SIGNATURE("Signature pad", "Normalized strokes and clear.", "FormSignatureField"),
    LAB_LOCATION("Location picker", "App-provided locations, empty list.", "FormLocationPickerField"),
    LAB_ATTACHMENT("Attachments", "Native files, limits and MIME filters.", "FormAttachmentPicker"),
    EXPENSE_CLAIM("Expense reimbursement", "Create a reimbursement with a typed amount, category, receipt and approval signature.", "Money · attachments · signature · validation"),
    VISIT_BOOKING("Book a consultation", "A complete appointment request with contact details, scheduling, preferences and review.", "Typed values · grouped sections · validation · review"),
    ADAPTIVE_CONTROLS(
        "Platform controls",
        "Compare native iOS and Material controls with the same shared FormX state.",
        "Switch · checkbox · segmented · slider · date/time · four Apple styles",
    ),
    SIGN_IN(
        "Sign in",
        "A compact account form with submit-time validation.",
        "Required fields · email · metadata",
    ),
    REGISTRATION(
        "Create account",
        "Async username checks and a password confirmation rule.",
        "Async · cross-field validation · group errors",
    ),
    CHECKOUT(
        "Checkout",
        "Delivery choices and boolean controls in a purchase flow.",
        "Radio group · switch · checkbox",
    ),
    ADDRESSES(
        "Address book",
        "Repeatable address groups with nested delivery notes.",
        "Group list · nested scalar list",
    ),
    CONTACTS(
        "Emergency contacts",
        "Add and validate as many phone numbers as the person needs.",
        "Repeatable scalar list · item validation",
    ),
    CUSTOMER_PROFILE(
        "Customer profile",
        "One form state presented through several independent group cards.",
        "Multi-group form · single submit · validate all",
    ),
    SERVICE_REQUEST(
        "Service request",
        "Pick a date and time, then attach evidence with native file selection on Android and iOS.",
        "Date · time · attachments · five-file limit",
    ),
    EDIT_SERVICE_REQUEST(
        "Edit service request",
        "Hydrate an existing server request into a pristine form state, then change only what is needed.",
        "Edit mode · FormSnapshot · prefilled attachments",
    ),
    TABLE_RESERVATION(
        "Table reservation",
        "Increment and decrement guests with an animated number counter.",
        "Number counter · bounds · animated value",
    ),
    DATE_RANGE(
        "Date range",
        "A check-out date is validated against the selected check-in date.",
        "Cross-field validation · date picker · group error",
    ),
    CONDITIONAL_FIELDS(
        "Conditional fields",
        "VAT details are validated and submitted only for a company account.",
        "Conditional UI · disabled payload · validation",
    ),
    CUSTOMER_LOOKUP(
        "Customer lookup",
        "Select a typed customer value from a bottom sheet.",
        "Bottom sheet · typed ID + label · lookup",
    ),
    LIST_VALIDATION(
        "List validation",
        "Validate list size and duplicate values at collection level.",
        "min/max items · uniqueness",
    ),
    CUSTOMER_SEARCH(
        "Customer search",
        "Type a query and choose a remote-style result.",
        "Autocomplete · loading state",
    ),
    NUMERIC_INPUT(
        "Numeric input",
        "Typed numeric values with parsing and bounds.",
        "Int? · min/max · parsing",
    ),
    INPUT_MASK(
        "Input mask",
        "Formats a mobile number while storing clean digits.",
        "Phone mask · clean value",
    ),
    SUBMISSION(
        "Submission state",
        "Prevents duplicate requests and exposes a saving state.",
        "Submit lifecycle · no double tap",
    ),
    UNSAVED_CHANGES(
        "Unsaved changes",
        "Warn before discarding edits on a dirty form.",
        "Dirty guard · dialog",
    ),
    ANALYTICS(
        "Form analytics",
        "Observe aggregate form state without choosing an SDK.",
        "SDK-neutral events",
    ),
    ACCESSIBILITY(
        "Accessible errors",
        "Announce errors with a live-region summary.",
        "TalkBack · live region",
    ),
    CUSTOM_THEME(
        "Custom Material theme",
        "Use the library controls inside an application's own Material color and typography system.",
        "MaterialTheme · colors · typography",
    ),
    FULLY_CUSTOM_FORM(
        "Fully custom form",
        "Bind a complete custom UI directly to FormX Compose without using any ready-made form adapter.",
        "Headless bindings · custom UI · all control types",
    ),
    SELECTS(
        "Select and multi-select",
        "Choose one department or several project tags from typed bottom-sheet options.",
        "Single select · multi-select · list validation",
    ),
    DATE_RANGE_PICKER(
        "Date range picker",
        "Pick a typed start/end date range in one Material control.",
        "DateRangePicker · typed range · saveable",
    ),
    MONEY_INPUT(
        "Money input",
        "Enter an exact currency amount stored in minor units rather than a floating number.",
        "Money · minor units · bounds",
    ),
    PHONE_INPUT(
        "Phone number",
        "Select a country code and enter a typed, API-ready telephone number.",
        "Country code · digits · typed phone",
    ),
    OTP_INPUT(
        "One-time password",
        "Enter a six-digit verification code with paste-friendly segmented slots.",
        "OTP · digits · state-based input",
    ),
    RATING_INPUT(
        "Rating input",
        "Choose a typed score with an accessible Material star rating control.",
        "Rating · integer value · validation",
    ),
    SLIDER_INPUT(
        "Slider input",
        "Adjust a bounded typed value with a native Material slider.",
        "Slider · Float value · bounds",
    ),
    COLOR_PICKER(
        "Color picker",
        "Choose a portable ARGB color value from a branded palette.",
        "Color swatches · ARGB · saveable",
    ),
    SIGNATURE_INPUT(
        "Signature pad",
        "Capture a portable, normalized vector signature directly in the form.",
        "Touch input · vector strokes · saveable",
    ),
    LOCATION_PICKER(
        "Location picker",
        "Select an app-provided typed location without coupling the library to a map provider.",
        "Typed location · bottom sheet · saveable",
    ),
    ERROR_NAVIGATION(
        "Error navigation",
        "Scroll to the first invalid field, a server-mapped field error, or the form-wide error summary.",
        "Scroll to error · server mapping · form summary",
    ),
    PREFERENCES(
        "Profile preferences",
        "Runtime form elements, simulated server errors, and saved drafts.",
        "DynamicForm · custom UI · server errors · Saver",
    ),
}
