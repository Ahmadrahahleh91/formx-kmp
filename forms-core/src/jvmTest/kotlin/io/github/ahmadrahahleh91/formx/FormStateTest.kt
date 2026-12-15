package io.github.ahmadrahahleh91.formx

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class FormStateTest {
    private val email = formKey<String>("email")
    private val address = groupKey("address")
    private val city = formKey<String>("city")
    private val street = formKey<String>("street")
    private val phones = listKey<String>("phones")
    private val addresses = groupListKey("addresses")

    @Test
    fun `field updates mark it dirty and run change validation`() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") { validators(required(), email()) }
                }
            )

        form[email].update("not-an-email")

        assertEquals("not-an-email", form[email].value)
        assertTrue(form[email].isDirty)
        assertEquals("email", form[email].validation.errors.values.single().code)
    }

    @Test
    fun `initial synchronous validation participates in aggregate validity without marking touched`() {
        val form =
            FormState(formDefinition { field(email, initial = "") { validators(required()) } })

        assertFalse(form.isValid)
        assertEquals("required", form[email].validation.errors.values.single().code)
        assertFalse(form[email].isTouched)
    }

    @Test
    fun `nullable fields preserve null values and validate without sentinel values`() {
        val middleName = formKey<String?>("middleName")
        val form =
            FormState(
                formDefinition {
                    field(middleName, initial = null) { validators(required()) }
                }
            )

        form[middleName].update(null)

        assertEquals(null, form[middleName].value)
        assertEquals("required", form[middleName].validation.errors.values.single().code)
        assertEquals(null, form.values()[middleName.id])
    }

    @Test
    fun `built in length comparable and pattern validators expose structured arguments`() {
        val age = formKey<Int>("age")
        val code = formKey<String>("code")
        val form =
            FormState(
                formDefinition {
                    field(age, initial = 18) { validators(min(21), max(65)) }
                    field(code, initial = "") {
                        validators(minLength(2), maxLength(4), pattern(Regex("[A-Z]+")))
                    }
                }
            )

        form[age].update(70)
        form[code].update("a")

        assertEquals("max", form[age].validation.errors.values.single().code)
        assertEquals(
            setOf("minLength", "pattern"),
            form[code].validation.errors.values.map { it.code }.toSet(),
        )
    }

    @Test
    fun `blur validation marks a field touched`() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") {
                        validators(required())
                        validateOn(ValidationTrigger.Blur)
                    }
                }
            )

        form[email].setFocused(true)
        form[email].setFocused(false)

        assertTrue(form[email].isTouched)
        assertEquals("required", form[email].validation.errors.values.single().code)
    }

    @Test
    fun `reset restores initial value and interaction state`() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "initial@example.com") { validators(email()) }
                }
            )
        form[email].update("invalid")
        form[email].setFocused(false)
        form[email].setEnabled(false)

        form.reset()

        assertEquals("initial@example.com", form[email].value)
        assertFalse(form[email].isDirty)
        assertFalse(form[email].isTouched)
        assertTrue(form[email].isEnabled)
        assertTrue(form[email].validation.isValid)
    }

    @Test
    fun `disabled invalid fields do not make the form invalid and remain in raw values`() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") { validators(required()) }
                }
            )

        form[email].update("")
        assertFalse(form.isValid)
        form[email].setEnabled(false)

        assertTrue(form.isValid)
        assertFalse(email.id in form.values())
        assertEquals("", form.rawValues().getValue(email.id))
    }

    @Test
    fun `reenabling a field reruns its change validation`() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") { validators(required()) }
                }
            )

        form[email].setEnabled(false)
        assertTrue(form.isValid)
        form[email].setEnabled(true)

        assertFalse(form.isValid)
        assertEquals("required", form[email].validation.errors.values.single().code)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `disabling a pending field cancels its validation and clears aggregate pending`() =
        runTest {
            val form =
                FormState(
                    formDefinition {
                        field(email, initial = "") {
                            asyncValidators(
                                AsyncValidator {
                                    delay(10_000)
                                    ValidationError("unavailable")
                                }
                            )
                        }
                    },
                    scope = this,
                )

            form[email].update("person@example.com")
            assertTrue(form.isPending)
            form[email].setEnabled(false)

            assertFalse(form.isPending)
            assertTrue(form.awaitValidation().isValid)
            form.close()
        }

    @Test
    fun `mark dirty persists after returning to the initial value until reset`() {
        val form = FormState(formDefinition { field(email, initial = "initial@example.com") })

        form[email].markDirty()
        form[email].update("initial@example.com")

        assertTrue(form[email].isDirty)
        form.reset()
        assertFalse(form[email].isDirty)
    }

    @Test
    fun `definition rejects duplicate ids even when key instances differ`() {
        assertThrows<IllegalStateException> {
            formDefinition {
                field(formKey<String>("email"), initial = "")
                field(formKey<Int>("email"), initial = 0)
            }
        }
    }

    @Test
    fun `definition rejects an item key that collides with another form node`() {
        assertThrows<IllegalStateException> {
            formDefinition {
                field(email, initial = "")
                groupList(addresses) { field(email, initial = "") }
            }
        }
    }

    @Test
    fun `submit validation marks fields touched and evaluates submit rules`() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") {
                        validators(required())
                        validateOn(ValidationTrigger.Submit)
                    }
                }
            )

        val result = form.validateForSubmit()

        assertFalse(result.isValid)
        assertTrue(form[email].isTouched)
        assertEquals("required", form[email].validation.errors.values.single().code)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `submit and await returns the settled async validation result`() = runTest {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "person@example.com") {
                        asyncValidators(
                            AsyncValidator {
                                delay(100)
                                ValidationError("alreadyRegistered")
                            }
                        )
                        validateOn(ValidationTrigger.Submit)
                    }
                },
                scope = this,
            )

        val result = form.validateForSubmitAndAwait()

        assertFalse(result.isValid)
        assertTrue(form[email].isTouched)
        assertEquals("alreadyRegistered", form[email].validation.errors.values.single().code)
        form.close()
    }

    @Test
    fun `manual validation runs only when explicitly requested without touching the field`() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") {
                        validators(required())
                        validateOn(ValidationTrigger.Manual)
                    }
                }
            )

        form[email].update("")
        assertTrue(form[email].validation.isValid)
        assertFalse(form[email].isTouched)

        assertFalse(form.validate().isValid)
        assertEquals("required", form[email].validation.errors.values.single().code)
        assertFalse(form[email].isTouched)
    }

    @Test
    fun `field observer receives one callback for a value update and can be removed`() {
        val form = FormState(formDefinition { field(email, initial = "") })
        var changeCount = 0
        val subscription = form[email].observe { changeCount++ }

        form[email].update("first")
        subscription.close()
        form[email].update("second")

        assertEquals(1, changeCount)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `flow adapters emit current state and later field changes`() = runTest {
        val form = FormState(formDefinition { field(email, initial = "") }, scope = this)
        assertEquals("", form[email].valueFlow().first())
        val observed = mutableListOf<String>()
        val job = launch { form[email].valueFlow().collect { observed += it } }
        advanceUntilIdle()

        form[email].update("person@example.com")
        advanceUntilIdle()

        assertEquals(listOf("", "person@example.com"), observed)
        job.cancel()
        form.close()
    }

    @Test
    fun `group provides typed access to nested fields and derives aggregate state`() {
        val form =
            FormState(
                formDefinition {
                    group(address) {
                        field(city, initial = "") { validators(required()) }
                        field(street, initial = "")
                    }
                }
            )

        form[city].update("Amman")

        assertEquals("Amman", form[address][city].value)
        assertTrue(form[address].isDirty)
        assertTrue(form[address].isValid)
    }

    @Test
    fun `group observer is notified once for one direct field change`() {
        val form =
            FormState(
                formDefinition {
                    group(address) { field(city, initial = "") }
                }
            )
        var observations = 0
        val subscription = form[address].observe { observations++ }

        form[city].update("Amman")

        assertEquals(1, observations)
        subscription.close()
    }

    @Test
    fun `form observer is notified once for a field inside a root group`() {
        val form =
            FormState(
                formDefinition {
                    group(address) { field(city, initial = "") }
                }
            )
        var observations = 0
        val subscription = form.observe { observations++ }

        form[city].update("Amman")

        assertEquals(1, observations)
        subscription.close()
    }

    @Test
    fun `group rejects a field outside its subtree`() {
        val outside = formKey<String>("outside")
        val form =
            FormState(
                formDefinition {
                    field(outside, initial = "")
                    group(address) { field(city, initial = "") }
                }
            )

        assertThrows<IllegalArgumentException> { form[address][outside] }
    }

    @Test
    fun `group validator reacts to changes in any descendant field`() {
        val password = formKey<String>("password")
        val confirmation = formKey<String>("confirmation")
        val credentials = groupKey("credentials")
        val form =
            FormState(
                formDefinition {
                    group(credentials) {
                        field(password, initial = "")
                        field(confirmation, initial = "")
                        validators(
                            GroupValidator { values ->
                                if (values[password].value != values[confirmation].value) {
                                    ValidationError("passwordMismatch")
                                } else {
                                    null
                                }
                            }
                        )
                    }
                }
            )

        form[password].update("secret")

        assertFalse(form[credentials].isValid)
        assertEquals("passwordMismatch", form[credentials].validation.errors.values.single().code)
        form[confirmation].update("secret")
        assertTrue(form[credentials].isValid)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `async group validation is pending cancellable and latest value wins`() = runTest {
        val coupon = formKey<String>("coupon")
        val checkout = groupKey("checkout")
        val form =
            FormState(
                formDefinition {
                    group(checkout) {
                        field(coupon, initial = "")
                        asyncValidators(
                            AsyncGroupValidator { values ->
                                delay(100)
                                if (values[coupon].value == "expired")
                                    ValidationError("couponExpired")
                                else null
                            }
                        )
                    }
                },
                scope = this,
            )

        form[coupon].update("expired")
        assertTrue(form[checkout].validation.isPending)
        form[coupon].update("active")
        advanceUntilIdle()

        assertTrue(form.awaitValidation().isValid)
        assertFalse(form[checkout].validation.isPending)
        assertTrue(form[checkout].validation.errors.isEmpty())
        form.close()
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `async group validators observe the captured generation values`() = runTest {
        val coupon = formKey<String>("capturedCoupon")
        val checkout = groupKey("capturedCheckout")
        val observed = mutableListOf<Pair<String, String>>()
        val form =
            FormState(
                formDefinition {
                    group(checkout) {
                        field(coupon, initial = "")
                        asyncValidators(
                            AsyncGroupValidator { values ->
                                val firstRead = values[coupon].value
                                withContext(NonCancellable) { delay(100) }
                                observed += firstRead to values[coupon].value
                                null
                            }
                        )
                    }
                },
                scope = this,
            )

        form[coupon].update("first")
        runCurrent()
        form[coupon].update("second")
        advanceUntilIdle()

        assertEquals(setOf("first" to "first", "second" to "second"), observed.toSet())
        form.close()
    }

    @Test
    fun `server errors are kept with local errors and clear on next edit`() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") { validators(required()) }
                }
            )

        form[email].setServerErrors(ValidationError("alreadyRegistered"))
        form[email].update("")

        assertEquals(
            setOf("required"),
            form[email].validation.errors.values.map(ValidationError::code).toSet(),
        )
        form[email].setServerErrors(ValidationError("alreadyRegistered"))
        form[email].clearServerErrors()
        assertTrue(form[email].validation.errors.values.none { it.code == "alreadyRegistered" })
    }

    @Test
    fun `group and form server errors participate in aggregate validity and can be cleared`() {
        val form =
            FormState(
                formDefinition {
                    group(address) { field(city, initial = "") }
                }
            )

        form[address].setServerErrors(ValidationError("serviceUnavailable"))
        form.setServerErrors(ValidationError("submissionRejected"))

        assertFalse(form[address].isValid)
        assertEquals("serviceUnavailable", form[address].validation.errors.values.single().code)
        assertFalse(form.isValid)
        assertEquals("submissionRejected", form.validation.errors.values.single().code)

        form[address].clearServerErrors()
        form.clearServerErrors()

        assertTrue(form[address].isValid)
        assertTrue(form.isValid)
    }

    @Test
    fun `form server error changes notify aggregate observers`() {
        val form = FormState(formDefinition { field(email, initial = "") })
        var observations = 0
        val subscription = form.observe { observations++ }

        form.setServerErrors(ValidationError("submissionRejected"))
        form.clearServerErrors()

        assertEquals(2, observations)
        subscription.close()
    }

    @Test
    fun `list items keep stable ids while moving and validate on submit`() {
        val form =
            FormState(
                formDefinition {
                    list(phones, initial = listOf("111", "222")) {
                        validators(minLength(3))
                        validateOn(ValidationTrigger.Submit)
                    }
                }
            )
        val firstId = form[phones].items.first().id

        form[phones].move(fromIndex = 0, toIndex = 1)
        val added = form[phones].add("x")
        val result = form.validateForSubmit()

        assertEquals(firstId, form[phones].items[1].id)
        assertFalse(result.isValid)
        assertEquals("minLength", added.validation.errors.values.single().code)
    }

    @Test
    fun `concurrent dynamic list additions are serialized by the form store`() = runTest {
        val form = FormState(formDefinition { list(phones) })

        List(100) { index ->
                launch(Dispatchers.Default) { form[phones].add(index.toString()) }
            }
            .joinAll()

        assertEquals(100, form[phones].items.size)
        assertEquals(100, form[phones].items.map { it.id }.toSet().size)
        form.close()
    }

    @Test
    fun `list definitions expose presentation neutral metadata through runtime state`() {
        val form =
            FormState(
                formDefinition {
                    list(phones) {
                        metadata(ListMetadata(label = "Phones", description = "Contact numbers"))
                    }
                    groupList(addresses) {
                        metadata(ListMetadata(label = "Addresses"))
                        field(city, initial = "")
                    }
                }
            )

        assertEquals("Phones", form[phones].metadata.label)
        assertEquals("Contact numbers", form[phones].metadata.description)
        assertEquals("Addresses", form[addresses].metadata.label)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `list items support async validation and await form settlement`() = runTest {
        val form =
            FormState(
                formDefinition {
                    list(phones, initial = listOf("")) {
                        asyncValidators(
                            AsyncValidator { value ->
                                delay(100)
                                if (value == "taken") ValidationError("unavailable") else null
                            }
                        )
                    }
                },
                scope = this,
            )

        form[phones].items.single().update("taken")
        assertTrue(form[phones].items.single().validation.isPending)
        advanceUntilIdle()

        assertFalse(form.awaitValidation().isValid)
        assertEquals(
            "unavailable",
            form[phones].items.single().validation.errors.values.single().code,
        )
        form.close()
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `group pending state includes asynchronous scalar-list validation`() = runTest {
        val contact = groupKey("contact")
        val form =
            FormState(
                formDefinition {
                    group(contact) {
                        list(phones, initial = listOf("")) {
                            asyncValidators(
                                AsyncValidator {
                                    delay(100)
                                    null
                                }
                            )
                        }
                    }
                },
                scope = this,
            )

        form[phones].items.single().update("0790000000")

        assertTrue(form[contact].isPending)
        advanceUntilIdle()
        assertFalse(form[contact].isPending)
        form.close()
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `removing a dynamic list item cancels its pending validation`() = runTest {
        val form =
            FormState(
                formDefinition {
                    list(phones, initial = listOf("")) {
                        asyncValidators(
                            AsyncValidator {
                                delay(10_000)
                                ValidationError("unavailable")
                            }
                        )
                    }
                },
                scope = this,
            )
        val item = form[phones].items.single()

        item.update("pending")
        assertTrue(item.validation.isPending)
        form[phones].remove(item.id)

        assertTrue(form.awaitValidation().isValid)
        form.close()
    }

    @Test
    fun `list removal and reset restore the original items and order`() {
        val form = FormState(formDefinition { list(phones, initial = listOf("111", "222")) })
        val first = form[phones].items.first().id

        assertTrue(form[phones].remove(first))
        form[phones].add("333")
        assertTrue(form[phones].isDirty)

        form.reset()

        assertEquals(listOf("111", "222"), form[phones].items.map { it.value })
        assertEquals(first, form[phones].items.first().id)
        assertFalse(form[phones].isDirty)
    }

    @Test
    fun `list aggregate dirty state reflects an item marked dirty and stable-id reordering`() {
        val form = FormState(formDefinition { list(phones, initial = listOf("same", "same")) })

        form[phones].items.first().markDirty()
        assertTrue(form[phones].isDirty)
        form.reset()
        form[phones].move(0, 1)

        assertTrue(form[phones].isDirty)
    }

    @Test
    fun `group derives state from a nested dynamic list`() {
        val form =
            FormState(
                formDefinition {
                    group(address) {
                        list(phones, initial = listOf("111")) {
                            validators(minLength(3))
                            validateOn(ValidationTrigger.Submit)
                        }
                    }
                }
            )

        form[address][phones].add("x")
        val result = form.validateForSubmit()

        assertTrue(form[address].isDirty)
        assertFalse(form[address].isValid)
        assertFalse(result.isValid)
    }

    @Test
    fun `group list items retain typed fields and independent validation state`() {
        val form =
            FormState(
                formDefinition {
                    groupList(addresses, initialSize = 1) {
                        field(city, initial = "") {
                            validators(required())
                            validateOn(ValidationTrigger.Submit)
                        }
                        field(street, initial = "")
                    }
                }
            )
        val first = form[addresses].items.single()
        val added = form[addresses].add()

        first[city].update("Amman")
        val result = form.validateForSubmit()

        assertEquals("Amman", form[addresses].items.first()[city].value)
        assertTrue(form[addresses].isDirty)
        assertFalse(added.isValid)
        assertFalse(result.isValid)
    }

    @Test
    fun `a group can contain a nested dynamic group list`() {
        val form =
            FormState(
                formDefinition {
                    group(address) {
                        groupList(addresses, initialSize = 1) {
                            field(city, initial = "") { validators(required()) }
                            field(street, initial = "")
                        }
                    }
                }
            )

        val item = form[address][addresses].items.single()
        item[city].update("Amman")
        form[address][addresses].add()

        assertTrue(form[address].isDirty)
        assertEquals("Amman", form[address][addresses].items.first()[city].value)
        assertEquals(2, form[addresses].items.size)
    }

    @Test
    fun `group-list items support nested groups scalar lists and group lists`() {
        val itemDetails = groupKey("itemDetails")
        val labels = listKey<String>("labels")
        val contacts = groupListKey("contacts")
        val contactName = formKey<String>("contactName")
        val form =
            FormState(
                formDefinition {
                    groupList(addresses, initialSize = 1) {
                        group(itemDetails) {
                            field(city, initial = "") { validators(required()) }
                        }
                        list(labels, initial = listOf("home")) { validators(required()) }
                        groupList(contacts, initialSize = 1) {
                            field(contactName, initial = "") { validators(required()) }
                        }
                    }
                }
            )
        val item = form[addresses].items.single()

        item[itemDetails][city].update("Amman")
        item[labels].add("primary")
        item[contacts].items.single()[contactName].update("Sam")

        assertEquals("Amman", item[itemDetails][city].value)
        assertEquals(listOf("home", "primary"), item[labels].items.map { it.value })
        assertEquals("Sam", item[contacts].items.single()[contactName].value)
        assertTrue(item.isDirty)
        assertTrue(item.isValid)
        @Suppress("UNCHECKED_CAST")
        val submitted = (form.values().getValue(addresses.id) as List<Map<String, Any?>>).single()
        assertEquals("Amman", submitted[city.id])
        assertEquals(listOf("home", "primary"), submitted[labels.id])
        assertEquals(
            listOf(mapOf(contactName.id to "Sam")),
            submitted[contacts.id],
        )
    }

    @Test
    fun `group-list observer is notified once for a nested group field change`() {
        val details = groupKey("observedDetails")
        val form =
            FormState(
                formDefinition {
                    groupList(addresses, initialSize = 1) {
                        group(details) { field(city, initial = "") }
                    }
                }
            )
        var observations = 0
        val subscription = form[addresses].observe { observations++ }

        form[addresses].items.single()[details][city].update("Amman")

        assertEquals(1, observations)
        subscription.close()
    }

    @Test
    fun `nested group-list item descendants survive snapshot restore`() {
        val itemDetails = groupKey("itemDetails")
        val labels = listKey<String>("labels")
        val form =
            FormState(
                formDefinition {
                    groupList(addresses, initialSize = 1) {
                        group(itemDetails) { field(city, initial = "") }
                        list(labels, initial = listOf("home"))
                    }
                }
            )
        val item = form[addresses].items.single()
        item[itemDetails][city].update("Amman")
        item[labels].add("primary")
        val snapshot = form.snapshot()
        assertEquals(
            "Amman",
            snapshot.groupLists.getValue(addresses.id).items.single().fields[city.id]?.value,
        )

        val restored = FormState(form.definition)
        restored.restore(snapshot)
        val restoredItem = restored[addresses].items.single()

        assertEquals("Amman", restoredItem[itemDetails][city].value)
        assertEquals(listOf("home", "primary"), restoredItem[labels].items.map { it.value })
        assertTrue(restoredItem.isDirty)
    }

    @Test
    fun `nested group-list item groups run cross-field validators`() {
        val credentials = groupKey("itemCredentials")
        val itemPassword = formKey<String>("itemPassword")
        val itemConfirmation = formKey<String>("itemConfirmation")
        val form =
            FormState(
                formDefinition {
                    groupList(addresses, initialSize = 1) {
                        group(credentials) {
                            field(itemPassword, initial = "")
                            field(itemConfirmation, initial = "")
                            validateOn(ValidationTrigger.Manual)
                            validators(
                                GroupValidator { values ->
                                    if (
                                        values[itemPassword].value != values[itemConfirmation].value
                                    ) {
                                        ValidationError("passwordMismatch")
                                    } else {
                                        null
                                    }
                                }
                            )
                        }
                    }
                }
            )
        val credentialsState = form[addresses].items.single()[credentials]
        form[addresses].items.single()[credentials][itemPassword].update("secret")

        credentialsState.validate()

        assertFalse(credentialsState.isValid)
        assertEquals("passwordMismatch", credentialsState.validation.errors.values.single().code)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `removing a group-list item cancels nested list validation`() = runTest {
        val aliases = listKey<String>("removableAliases")
        val form =
            FormState(
                formDefinition {
                    groupList(addresses, initialSize = 1) {
                        list(aliases, initial = listOf("")) {
                            asyncValidators(
                                AsyncValidator {
                                    delay(10_000)
                                    ValidationError("unavailable")
                                }
                            )
                        }
                    }
                },
                scope = this,
            )
        val item = form[addresses].items.single()
        item[aliases].items.single().update("pending")

        assertTrue(form.isPending)
        form[addresses].remove(item.id)

        assertTrue(form.awaitValidation().isValid)
        form.close()
    }

    @Test
    fun `group validators can read a nested group list`() {
        val form =
            FormState(
                formDefinition {
                    group(address) {
                        groupList(addresses, initialSize = 0) {
                            field(city, initial = "")
                        }
                        validateOn(ValidationTrigger.Manual, ValidationTrigger.Change)
                        validators(
                            GroupValidator { values ->
                                if (values[addresses].isEmpty) ValidationError("addressRequired")
                                else null
                            }
                        )
                    }
                }
            )

        form[address].validate()
        assertEquals("addressRequired", form[address].validation.errors.values.single().code)
        form[address][addresses].add()

        assertTrue(form[address].validation.isValid)
    }

    @Test
    fun `parent group validity includes nested group validator failures`() {
        val nested = groupKey("nested")
        val form =
            FormState(
                formDefinition {
                    group(address) {
                        group(nested) {
                            validateOn(ValidationTrigger.Manual)
                            validators(GroupValidator { ValidationError("nestedInvalid") })
                        }
                    }
                }
            )

        form[nested].validate()

        assertFalse(form[address].isValid)
        assertFalse(form.isValid)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `async validation cancels obsolete work and keeps the latest value`() = runTest {
        val username = formKey<String>("username")
        val form =
            FormState(
                formDefinition {
                    field(username, initial = "") {
                        asyncValidators(
                            AsyncValidator { value ->
                                delay(100)
                                if (value == "taken") ValidationError("unavailable") else null
                            }
                        )
                    }
                },
                scope = this,
            )

        form[username].update("taken")
        assertTrue(form[username].validation.isPending)
        form[username].update("available")
        advanceUntilIdle()
        val result = form.awaitValidation()

        assertTrue(result.isValid)
        assertTrue(form[username].validation.errors.isEmpty())
        assertFalse(form[username].validation.isPending)
        form.close()
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `debounced validator delays the delegated validation`() = runTest {
        val username = formKey<String>("username")
        val form =
            FormState(
                formDefinition {
                    field(username, initial = "") {
                        asyncValidators(
                            debounced(
                                100,
                                AsyncValidator { value ->
                                    if (value == "taken") ValidationError("unavailable") else null
                                },
                            )
                        )
                    }
                },
                scope = this,
            )

        form[username].update("taken")
        assertTrue(form[username].validation.isPending)
        advanceUntilIdle()

        assertEquals("unavailable", form[username].validation.errors.values.single().code)
        form.close()
    }

    @Test
    fun `snapshot restores scalar values and interaction state but not derived errors`() {
        val original =
            FormState(
                formDefinition {
                    field(email, initial = "") { validators(email()) }
                }
            )
        original[email].update("person@example.com")
        original[email].setFocused(true)
        original[email].setFocused(false)
        original[email].setEnabled(false)
        val snapshot = original.snapshot()
        val restored = FormState(original.definition)

        restored.restore(snapshot)

        assertEquals("person@example.com", restored[email].value)
        assertTrue(restored[email].isDirty)
        assertTrue(restored[email].isTouched)
        assertFalse(restored[email].isEnabled)
        assertTrue(restored[email].validation.errors.isEmpty())
    }

    @Test
    fun `submission values omit disabled state while raw values retain it`() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "person@example.com")
                    list(phones, initial = listOf("111", "222"))
                    groupList(addresses, initialSize = 1) {
                        field(city, initial = "Amman")
                        field(street, initial = "Main")
                    }
                }
            )
        form[email].setEnabled(false)
        form[phones].items.last().setEnabled(false)
        form[addresses].items.single()[street].setEnabled(false)

        assertFalse(email.id in form.values())
        assertEquals(listOf("111"), form.values().getValue(phones.id))
        assertEquals(
            mapOf(city.id to "Amman"),
            (form.values().getValue(addresses.id) as List<*>).single(),
        )
        assertEquals("person@example.com", form.rawValues().getValue(email.id))
    }

    @Test
    fun `snapshot restores dynamic list structure ids values and interaction state`() {
        val original = FormState(formDefinition { list(phones, initial = listOf("111")) })
        val added = original[phones].add("222")
        added.setFocused(true)
        added.setFocused(false)
        added.setEnabled(false)
        original[phones].move(1, 0)
        val snapshot = original.snapshot()
        val restored = FormState(original.definition)

        restored.restore(snapshot)

        assertEquals(listOf("222", "111"), restored[phones].items.map { it.value })
        assertEquals(added.id, restored[phones].items.first().id)
        assertTrue(restored[phones].items.first().isTouched)
        assertFalse(restored[phones].items.first().isEnabled)
    }

    @Test
    fun `snapshot restores every field in dynamic group-list items`() {
        val original =
            FormState(
                formDefinition {
                    groupList(addresses, initialSize = 1) {
                        field(city, initial = "")
                        field(street, initial = "")
                    }
                }
            )
        val added = original[addresses].add()
        added[city].update("Irbid")
        added[street].setFocused(true)
        added[street].setFocused(false)
        val snapshot = original.snapshot()
        val restored = FormState(original.definition)

        restored.restore(snapshot)

        assertEquals(2, restored[addresses].items.size)
        assertEquals(added.id, restored[addresses].items.last().id)
        assertEquals("Irbid", restored[addresses].items.last()[city].value)
        assertTrue(restored[addresses].items.last()[street].isTouched)
    }

    @Test
    fun `submit validates declared rules even when their interactive trigger is change`() {
        val form =
            FormState(formDefinition { field(email, initial = "") { validators(required()) } })

        val result = form.validateForSubmit()

        assertFalse(result.isValid)
        assertTrue(form[email].isTouched)
        assertEquals("required", form[email].validation.errors.values.single().code)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `editing a blur-only field invalidates its obsolete async result`() = runTest {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "old") {
                        validateOn(ValidationTrigger.Blur)
                        asyncValidators(
                            AsyncValidator { value ->
                                delay(100)
                                ValidationError(value)
                            }
                        )
                    }
                },
                scope = this,
            )

        form[email].setFocused(true)
        form[email].setFocused(false)
        form[email].update("new")
        advanceUntilIdle()

        assertTrue(form[email].validation.errors.isEmpty())
        assertFalse(form[email].validation.isPending)
        form.close()
    }

    @Test
    fun `restoring a shorter scalar list preserves reset behavior`() {
        val definition = formDefinition { list(phones, initial = listOf("111", "222")) }
        val original = FormState(definition)
        original[phones].remove(original[phones].items.last().id)
        val restored = FormState(definition)

        restored.restore(original.snapshot())
        restored.reset()

        assertEquals(listOf("111", "222"), restored[phones].items.map { it.value })
    }

    @Test
    fun `restoring a structurally dirty scalar list remains dirty`() {
        val definition = formDefinition { list(phones, initial = listOf("111")) }
        val original = FormState(definition)
        original[phones].add("222")
        val restored = FormState(definition)

        restored.restore(original.snapshot())

        assertTrue(restored[phones].isDirty)
        assertTrue(restored.isDirty)
    }

    @Test
    fun `group-list items support recursively nested groups`() {
        val outer = groupKey("outer")
        val inner = groupKey("inner")
        val form =
            FormState(
                formDefinition {
                    groupList(addresses, initialSize = 1) {
                        group(outer) { group(inner) { field(city, initial = "") } }
                    }
                }
            )

        form[addresses].items.single()[outer][inner][city].update("Amman")

        assertEquals("Amman", form[addresses].items.single()[outer][inner][city].value)
    }

    @Test
    fun `a key from another definition cannot access a matching id`() {
        val anotherEmail = formKey<Int>(email.id)
        val form = FormState(formDefinition { field(email, initial = "") })

        assertThrows<IllegalArgumentException> { form[anotherEmail] }
    }

    @Test
    fun `a blur-triggered group validator runs after a descendant loses focus`() {
        val credentials = groupKey("blurCredentials")
        val password = formKey<String>("blurPassword")
        val form =
            FormState(
                formDefinition {
                    group(credentials) {
                        field(password, initial = "")
                        validators(GroupValidator { ValidationError("invalidCredentials") })
                        validateOn(ValidationTrigger.Blur)
                    }
                }
            )

        form[password].setFocused(true)
        form[password].setFocused(false)

        assertFalse(form[credentials].isValid)
        assertEquals("invalidCredentials", form[credentials].validation.errors.values.single().code)
    }

    @Test
    fun `a throwing synchronous validator is represented as a validation failure`() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") {
                        validators(Validator { error("application validator failed") })
                    }
                }
            )

        form[email].update("person@example.com")

        assertEquals("person@example.com", form[email].value)
        assertEquals("validationFailed", form[email].validation.errors.values.single().code)
    }

    @Test
    fun `a throwing observer does not prevent later observers from receiving an update`() {
        val form = FormState(formDefinition { field(email, initial = "") })
        var delivered = false
        form[email].observe { error("observer failed") }
        form[email].observe { delivered = true }

        form[email].update("person@example.com")

        assertTrue(delivered)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `closing a form cancels pending validation and clears pending state`() = runTest {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") {
                        asyncValidators(
                            AsyncValidator {
                                delay(10_000)
                                null
                            }
                        )
                    }
                },
                scope = this,
            )

        form[email].update("person@example.com")
        assertTrue(form.isPending)
        form.close()

        assertFalse(form.isPending)
    }
}
