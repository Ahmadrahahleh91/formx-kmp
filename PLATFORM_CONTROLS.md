# Platform controls

## API and behavior

All existing `FormCheckbox`, `FormSwitch`, `FormDatePickerField`, `FormTimePickerField`, `FormSliderField`, and `FormNumberCounter` calls retain the **Material** renderer by default. Opt into platform controls **per call** with `style = FormControlStyle.Platform`.

```kotlin
FormSwitch(notifications, style = FormControlStyle.Platform)
FormCheckbox(termsAccepted, style = FormControlStyle.Platform)
FormSliderField(volume, style = FormControlStyle.Platform)
FormNumberCounter(guests, style = FormControlStyle.Platform, minimum = 0, maximum = 10)
FormSegmentedField(
    field = shippingMethod,
    options = listOf(FormSelectOption("standard", "Standard"), FormSelectOption("express", "Express")),
    style = FormControlStyle.Platform,
)
FormDatePickerField(
    field = visitDate,
    style = FormControlStyle.Platform,
    appleStyle = FormAppleDatePickerStyle.Inline,
)
FormTimePickerField(
    field = visitTime,
    style = FormControlStyle.Platform,
    appleStyle = FormAppleDatePickerStyle.Wheels,
)
```

`FormSegmentedField` is a FormX adapter with typed `FormSelectOption<T>` values, `ComposeFieldState<T>`, disabled options and touched state.

| Component | Android / JVM | iOS `Platform` renderer |
| --- | --- | --- |
| Switch | Compose Material 3 | Apple `UISwitch` |
| Checkbox | Compose Material 3 | Native `UIButton` with SF Symbol checkbox **(iOS has no built-in standard checkbox)** |
| Date | Existing Material 3 dialog | Apple `UIDatePicker`, date mode |
| Time | Existing Material 3 dialog | Apple `UIDatePicker`, time mode |
| Slider | Compose Material 3 | Apple `UISlider`, including steps |
| Segmented | Compose Material 3 | Apple `UISegmentedControl` |
| Number counter | Existing Material counter | Apple `UIStepper` |

The picker styles `Automatic`, `Compact`, `Inline`, and `Wheels` can be chosen independently for date and time. The native switch uses its UIKit intrinsic dimensions inside a padded host to provide room for the full native switch.

- `Compact`: the actual UIDatePicker is embedded in the field; tap its native date/time pill to open the Apple picker directly. Value changes commit immediately. There is no intermediate FormX dialog or synthetic native click.
- `Automatic`: UIKit chooses the effective style and the field adjusts its height. A compact result behaves like Compact; an expanded result is interactive in place.
- `Inline` and `Wheels`: one tap on the outlined field opens the expanded native control directly, with Apply and Cancel. Cancel discards the draft. Time-only Inline falls back to Wheels in the library because UIKit does not support an inline calendar for time alone.
- A null Compact/Automatic field displays a proposed date/time but remains null until a native value change or explicit Apply of the displayed default. Disabled fields disable native editing and Apply. Native compact presentation uses Apple's formatting rather than custom Kotlin formatter callbacks.

Date values remain UTC midnight epoch milliseconds; time values are minutes since midnight. Android and JVM use the Material controls.

### iOS integration

The iOS controls use UIKit through Kotlin/Native and `UIKitView`. Apps consuming FormX from Maven do not need a separate Swift package or bridge.

## Test it in the sample

1. Open `samples/catalog/iosApp/FormXCatalog.xcodeproj` in Xcode.
2. Run the catalog in Xcode, then open **Platform controls** (top example).
3. Switch `Material` / `Platform` and test every component.
4. Choose all four date styles; tap the Compact/Automatic native control directly, check default Apply and disabled/null states, then check Inline/Wheels Apply and Cancel. Repeat for time. Inspect the full switch outline in checked, unchecked and disabled states in both themes.
5. Validate that changing any control updates its live form value and survives navigation/recreation according to the existing FormX state rules.
6. Test on Android from the existing catalog app too, to verify unchanged Material behavior.
