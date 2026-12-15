<div align="center">

<img src=".github/readme-mark.svg" alt="FormX project mark" width="88" height="88" />

# FormX KMP

**Type-safe forms for Android, iOS, and Compose Desktop.**

<p>
  <a href="https://central.sonatype.com/artifact/io.github.ahmadrahahleh91/formx-material3/0.2.0"><img alt="Maven Central, FormX version 0.2.0" src="https://img.shields.io/badge/Maven%20Central-0.2.0-087765?style=for-the-badge&amp;labelColor=27303F&amp;logo=apachemaven&amp;logoColor=white"></a>
  <img alt="Kotlin 2.4.10" src="https://img.shields.io/badge/Kotlin-2.4.10-087765?style=for-the-badge&amp;labelColor=27303F&amp;logo=kotlin&amp;logoColor=white">
  <img alt="Compose Multiplatform 1.10.3" src="https://img.shields.io/badge/Compose-1.10.3-087765?style=for-the-badge&amp;labelColor=27303F&amp;logo=jetpackcompose&amp;logoColor=white">
  <img alt="Targets: Android, iOS, and JVM" src="https://img.shields.io/badge/Targets-Android%20%2F%20iOS%20%2F%20JVM-475569?style=for-the-badge&amp;labelColor=27303F">
</p>

<p>
  <a href="https://central.sonatype.com/artifact/io.github.ahmadrahahleh91/formx-core/0.2.0"><img alt="Headless core with typed state" src="https://img.shields.io/badge/Core-Typed%20state-475569?style=flat-square&amp;labelColor=27303F"></a>
  <a href="#recipes"><img alt="Synchronous and asynchronous validation" src="https://img.shields.io/badge/Validation-Sync%20%2B%20async-475569?style=flat-square&amp;labelColor=27303F"></a>
  <a href="#build-your-first-form"><img alt="Material 3 form controls" src="https://img.shields.io/badge/Controls-Material%203-475569?style=flat-square&amp;labelColor=27303F"></a>
  <a href="LICENSE"><img alt="Apache 2.0 license" src="https://img.shields.io/badge/License-Apache%202.0-475569?style=flat-square&amp;labelColor=27303F"></a>
</p>

[✨ Features](#features) · [📦 Install](#installation) · [🚀 First form](#build-your-first-form) · [🧱 Architecture](#architecture)

[🛠️ Recipes](#recipes) · [🧩 Modules](#choose-a-module) · [▶️ Sample app](#sample-app) · [📚 Project links](#project-links)

</div>

---

<a name="about-formx"></a>

## 📝 About FormX

Define your fields and validation rules in shared Kotlin. Use the Material 3 controls to build a form quickly, or connect the same state to your own UI.

<a name="features"></a>

## ✨ Features

| Capability | What you can build |
| --- | --- |
| 🧱 **Typed fields and groups** | Define reusable form models with field keys, nested groups and repeating values. |
| ✅ **Validation** | Combine field rules, cross-field checks and suspend validators, such as username availability. |
| 📤 **Submission** | Read typed values, protect against repeated submits, and map server errors back to fields. |
| 💾 **Drafts and edit state** | Save snapshots, restore values and track unsaved changes. |
| 🎛️ **Compose and Material 3** | Bind your own controls or use provided text, number, date, money, selection and attachment controls with localized validation messages. |
| 🧪 **Testing** | Verify state and validation in shared tests and use Android-specific Compose test helpers for rendered forms. |

<a name="installation"></a>

## 📦 Installation

Add the repositories to **`settings.gradle.kts`**. Merge this into your existing `dependencyResolutionManagement` block.

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
```

For a Compose Multiplatform app, add the dependencies to **`commonMain` in your shared module's `build.gradle.kts`**.

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.ahmadrahahleh91:formx-material3:0.2.0")
            implementation("org.jetbrains.compose.material3:material3:1.10.0-alpha05")
        }
    }
}
```

FormX Material 3 brings in the Compose bindings and core automatically. The second dependency supplies the Material 3 components imported by the examples. If your app already declares a compatible Material 3 dependency, keep using it. For an Android-only app, place your selected FormX dependency in the app module's regular `dependencies` block.

<a name="choose-a-module"></a>

### 🧩 Choose a module

If your project uses custom Compose controls or needs state without UI, replace `formx-material3` with the matching module below. Keep testing dependencies in the indicated test source set.

| Maven Central artifact | What it gives you | Where to add it |
| --- | --- | --- |
| [`formx-material3`](https://central.sonatype.com/artifact/io.github.ahmadrahahleh91/formx-material3/0.2.0) | Ready-to-use fields, pickers, and localized validation messages | `commonMain` |
| [`formx-compose`](https://central.sonatype.com/artifact/io.github.ahmadrahahleh91/formx-compose/0.2.0) | Observable state, saveable forms, and bindings for custom Compose controls | `commonMain` |
| [`formx-core`](https://central.sonatype.com/artifact/io.github.ahmadrahahleh91/formx-core/0.2.0) | Form definitions, typed state, and validators for apps and shared domain logic | `commonMain` |
| [`formx-testing`](https://central.sonatype.com/artifact/io.github.ahmadrahahleh91/formx-testing/0.2.0) | Form assertions and deterministic async validation fakes | `commonTest` |
| [`formx-compose-testing`](https://central.sonatype.com/artifact/io.github.ahmadrahahleh91/formx-compose-testing/0.2.0) | Android Compose UI test assertions for values, enabled state, and errors | Android instrumentation tests |

The shared modules publish Android API 23+, iOS device and Apple Silicon simulator variants, and JVM variants. Use the artifact names above in shared code. Gradle selects the appropriate platform variant. For a conventional Android app, add the last module with `androidTestImplementation("io.github.ahmadrahahleh91:formx-compose-testing:0.2.0")`.

<a name="build-your-first-form"></a>

## 🚀 Build your first form

Give each field a typed key, declare its rules once, and bind it to a control. This example validates the email when it loses focus and validates the entire form on submission. Call `ContactForm` inside your app's Material theme.

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberFormState
import io.github.ahmadrahahleh91.formx.email
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.required

private val nameKey = formKey<String>("name")
private val emailKey = formKey<String>("email")

private val contactDefinition = formDefinition {
    field(nameKey, initial = "") {
        validators(required())
        validateOn(ValidationTrigger.Submit)
    }
    field(emailKey, initial = "") {
        validators(required(), email())
        validateOn(ValidationTrigger.Blur, ValidationTrigger.Submit)
    }
}

@Composable
fun ContactForm(onSubmit: (name: String, email: String) -> Unit) {
    val form = rememberFormState(contactDefinition)
    val name = form.rememberFieldState(nameKey)
    val email = form.rememberFieldState(emailKey)

    Column {
        FormOutlinedTextField(field = name, label = { Text("Full name") })
        FormOutlinedTextField(field = email, label = { Text("Email address") })
        Button(onClick = {
            if (form.validateForSubmit().isValid) {
                onSubmit(name.value.trim(), email.value.trim())
            }
        }) {
            Text("Save contact")
        }
    }
}
```

FormX binds values and shows field errors after interaction or submission. Your `onSubmit` receives typed values and can save them or navigate.

<a name="recipes"></a>

## 🛠️ Recipes

| I want to… | Start here |
| --- | --- |
| Check availability against a service | [Async username validation](#check-a-username-asynchronously) |
| Send a form and display API errors | [Submission and server errors](#submit-once-and-show-server-errors) |
| Turn rules on when inputs change | [Conditional requirements](#require-fields-only-when-they-apply) |
| Add and validate repeatable rows | [Repeatable lists and headless tests](#validate-repeating-rows-and-test-without-compose) |
| Resume an in-progress edit | [Draft restoration](#restore-drafts-and-handle-edits) |

<a name="check-a-username-asynchronously"></a>

### ⏳ Check a username asynchronously

Declare an `AsyncValidator` against your service. `debounced` waits before querying while the user types, and FormX cancels validation for superseded values. Use `validateForSubmitAndAwait()` in a coroutine when submission must wait for async rules.

```kotlin
import io.github.ahmadrahahleh91.formx.AsyncValidator
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.debounced
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.minLength
import io.github.ahmadrahahleh91.formx.required

val usernameKey = formKey<String>("username")

fun registrationDefinition(isAvailable: suspend (String) -> Boolean) = formDefinition {
    field(usernameKey, initial = "") {
        validators(required(), minLength(3))
        asyncValidators(debounced(350, AsyncValidator { username ->
            if (isAvailable(username)) null else ValidationError("usernameTaken")
        }))
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}
```

See [Registration][registration] for async username checks, a password confirmation rule, and consent validation in the same form.

<a name="submit-once-and-show-server-errors"></a>

### 📤 Submit once and show server errors

`rememberFormSubmissionState` waits for validation and prevents a second request while the first is running. Give this button the `FormState` from your screen. The example's `saveEmail` returns `false` when the server reports that the address is already registered. Handle network failures in your application's request layer.

```kotlin
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import io.github.ahmadrahahleh91.formx.FormKey
import io.github.ahmadrahahleh91.formx.FormState
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.compose.rememberFormSubmissionState
import kotlinx.coroutines.launch

@Composable
fun SaveEmailButton(
    form: FormState,
    emailKey: FormKey<String>,
    saveEmail: suspend (String) -> Boolean,
) {
    val submission = rememberFormSubmissionState(form)
    val scope = rememberCoroutineScope()
    val email = form[emailKey]

    Button(
        enabled = !submission.isSubmitting,
        onClick = {
            scope.launch {
                submission.submit {
                    val submittedEmail = email.value
                    val saved = saveEmail(submittedEmail)
                    if (!saved && email.value == submittedEmail) {
                        email.setServerErrors(ValidationError("emailAlreadyRegistered"))
                    }
                }
            }
        },
    ) {
        Text(if (submission.isSubmitting) "Saving…" else "Save")
    }
}
```

The Material 3 field displays the error and clears it when the user edits the value. For a message about the entire request, call `form.setServerErrors(...)` and render it with a form error summary. See the [submission example][submission] for the loading state.

<a name="require-fields-only-when-they-apply"></a>

### 🔀 Require fields only when they apply

Use `FormConditional` for requirements such as a VAT number on a business account. It disables the hidden fields so that validation and `form.values()` omit them. If the section is shown again, its values are still available.

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import io.github.ahmadrahahleh91.formx.compose.FormConditional
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormCheckbox
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.required

private val businessKey = formKey<Boolean>("business")
private val vatKey = formKey<String>("vatNumber")

private val billingDefinition = formDefinition {
    field(businessKey, initial = false)
    field(vatKey, initial = "") { validators(required()) }
}

@Composable
fun BillingFields() {
    val form = rememberFormState(billingDefinition)
    val business = form.rememberFieldState(businessKey)
    val vat = form.rememberFieldState(vatKey)

    Column {
        FormCheckbox(field = business, label = { Text("Business account") })
        FormConditional(visible = business.value, fields = listOf(vat)) {
            FormOutlinedTextField(field = vat, label = { Text("VAT number") })
        }
    }
}
```

See [Conditional fields][conditional] for the same technique with account type selection and a submit button.

<a name="validate-repeating-rows-and-test-without-compose"></a>

### 📋 Validate repeating rows and test without Compose

Use `listKey<T>()` for repeated values such as phone numbers. Add per-item rules with `validators` and collection rules with `listValidators`. Use `groupListKey()` for rows containing multiple fields.

Add the test dependencies inside the same `kotlin.sourceSets` block in your shared module.

```kotlin
commonTest.dependencies {
    implementation(kotlin("test"))
    implementation("io.github.ahmadrahahleh91:formx-testing:0.2.0")
}
```

Put this test in `src/commonTest/kotlin`. When you own a `FormState` outside Compose, use `use` for brief operations or call `close()` when its owner is disposed.

```kotlin
import io.github.ahmadrahahleh91.formx.FormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.listKey
import io.github.ahmadrahahleh91.formx.minItems
import io.github.ahmadrahahleh91.formx.required
import io.github.ahmadrahahleh91.formx.testing.assertFormInvalid
import io.github.ahmadrahahleh91.formx.testing.assertFormValid
import io.github.ahmadrahahleh91.formx.uniqueBy
import kotlin.test.Test

class ContactListTest {
    @Test
    fun rejectsDuplicatePhoneNumbers() {
        val phones = listKey<String>("phones")
        val definition = formDefinition {
            list(phones) {
                validators(required())
                listValidators(minItems(1), uniqueBy { it.trim() })
            }
        }

        FormState(definition).use { form ->
            val phoneList = form[phones]
            phoneList.add("555-0100")
            val duplicate = phoneList.add("555-0100")

            form.validateForSubmit()
            form.assertFormInvalid()

            phoneList.remove(duplicate.id)
            form.validateForSubmit()
            form.assertFormValid()
        }
    }
}
```

In Compose, bind a scalar list with `rememberListState` and `FormList`. See [repeatable phone fields][contacts] and [repeating address groups][address-book].

<a name="restore-drafts-and-handle-edits"></a>

### 💾 Restore drafts and handle edits

Use `rememberSaveableFormState(definition)` for saveable field values across supported recreation. For custom types, register a `FormValueSaver`. For a draft you need to store yourself, persist the data you want from `form.snapshot()` and restore it with `form.restore(snapshot)`. Use `form.isDirty` to decide when to prompt before leaving. See [edit a saved request][edit-request] and [unsaved changes][unsaved].

<a name="architecture"></a>

## 🧱 Architecture

Keep form definitions, state and validation in the core. Choose the Compose bindings for your own UI or use Material 3 controls.

```mermaid
flowchart TD
    m3["formx-material3<br/>Ready-made controls"] --> compose["formx-compose<br/>State bindings"]
    compose --> core["formx-core<br/>Typed state and validation"]
    testing["formx-testing<br/>State and validation helpers"] --> core
    composeTest["formx-compose-testing<br/>Android UI helpers"] --> compose
    classDef focal fill:#087765,color:#FFFFFF,stroke:#087765
    class core focal
```

<details>
<summary>🧭 Which artifact do I need for a custom UI?</summary>

Start with `formx-core` for typed state without UI. For a custom Compose screen, use `formx-compose` and see the [fully custom form][custom]. Use `formx-material3` when you want the provided controls.

</details>

**Explore further**

[Custom form][custom] · [Adaptive controls][adaptive] · [Catalog examples](#sample-app)

<a name="sample-app"></a>

## ▶️ Sample app

Open a matching example in the catalog when you want a complete screen with UI and validation.

| Your use case | Example |
| --- | --- |
| Account registration with async and cross-field rules | [Registration][registration] |
| Checkout, customer details, and shipping choices | [Checkout][checkout] |
| Reimbursement with money, attachments, and signature | [Expense claim][expense] |
| Scroll and focus on the first invalid field | [Error navigation][error-navigation] |
| Native iOS controls and shared Material 3 fallbacks | [Adaptive controls][adaptive] |
| Your own Compose UI bound to FormX state | [Fully custom form][custom] |
| Numeric entry, currency and formatting | [Numeric input][numeric] · [Money input][money] |
| Input masks and selection controls | [Input masks][masks] · [Selects][selects] |
| Accessible form interactions and a custom theme | [Accessibility][accessibility] · [Custom theme][theme] |

Use JDK 21 and Android SDK 37 to build the catalog. Run the Android app from Android Studio or build it with the wrapper.

```bash
./gradlew :samples:catalog:assembleDebug
```

For iOS, open [FormXCatalog.xcodeproj](samples/catalog/iosApp/FormXCatalog.xcodeproj) in Xcode and run the `FormXCatalog` scheme on an Apple Silicon simulator.

<a name="project-links"></a>

## 📚 Project links

[Apache-2.0 license](LICENSE) · [Changelog](CHANGELOG.md) · [KMP migration guide](KMP_MIGRATION.md) · [Localization](LOCALIZATION.md) · [Platform controls](PLATFORM_CONTROLS.md) · [Publishing guide](PUBLISHING.md)

[registration]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/RegistrationExample.kt
[submission]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/SubmissionExample.kt
[conditional]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/ConditionalFieldsExample.kt
[contacts]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/ContactsExample.kt
[address-book]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/AddressBookExample.kt
[edit-request]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/EditServiceRequestExample.kt
[unsaved]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/UnsavedChangesExample.kt
[checkout]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/CheckoutExample.kt
[expense]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/ExpenseClaimExample.kt
[error-navigation]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/ErrorNavigationExample.kt
[adaptive]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/AdaptiveControlsExample.kt
[custom]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/custom/FullyCustomFormExample.kt
[numeric]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/NumericInputExample.kt
[money]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/advanced/MoneyInputExample.kt
[masks]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/InputMaskExample.kt
[selects]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/advanced/SelectsExample.kt
[accessibility]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/AccessibilityExample.kt
[theme]: samples/catalog/shared/src/commonMain/kotlin/io/github/ahmadrahahleh91/formx/catalog/pages/CustomThemeExample.kt
