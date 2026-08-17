# Kotlin Flow Lab — Netflix vs Theatre

A real-time Android application demonstrating the difference between **Cold Flow** and **Hot Flow** using **Kotlin Flow**, **StateFlow**, **Coroutines**, and **Jetpack Compose**.

## Demo Preview

|                Initial Screen               |                    Theatre — Cold Flow                   |                   Netflix — Hot Flow                   |
| :-----------------------------------------: | :------------------------------------------------------: | :----------------------------------------------------: |
| ![Initial screen](screenshots/01-start.svg) | ![Cold Flow demonstration](screenshots/02-cold-flow.svg) | ![Hot Flow demonstration](screenshots/03-hot-flow.svg) |

## Concepts Demonstrated

### Theatre — Cold Flow

Think of a cold Flow like a theatre show created separately for every customer.

When a viewer buys a ticket:

* A new show starts for that viewer.
* The show always begins from Scene 1.
* Every viewer receives an independent sequence.
* The Flow producer executes separately for every collector.

```kotlin
private fun theatreShow() = flow {
    for (scene in 1..10) {
        emit(scene)
        delay(1_000)
    }
}
```

For example:

```text
Viewer A joins → Scene 1, Scene 2, Scene 3, Scene 4

Viewer B joins later → Scene 1, Scene 2, Scene 3
```

Even if Viewer A is watching Scene 4, Viewer B starts from Scene 1 because a new cold Flow is created for Viewer B.

## Netflix Live — Hot StateFlow

Think of a hot Flow like a Netflix live broadcast.

There is only one broadcast, and every viewer watches the same current position.

When a new viewer joins:

* A new broadcast is not created.
* The viewer receives the current value immediately.
* All viewers share the same producer.
* Stopping one collector does not stop the other collectors.

```kotlin
private val netflixSource = flow {
    var position = 1

    while (true) {
        emit(position)
        delay(1_000)

        position = if (position == 10) {
            1
        } else {
            position + 1
        }
    }
}
```

The original Flow is converted into a hot `StateFlow`:

```kotlin
val netflixBroadcast: StateFlow<Int> = netflixSource.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = 1
)
```

For example:

```text
Live broadcast is currently at Position 5

Viewer A joins → Position 5

Viewer B joins → Position 5
```

Both viewers receive the same value because they are collecting from one shared `StateFlow`.

## Cold Flow vs Hot Flow

| Cold Flow                                         | Hot Flow / StateFlow                                    |
| ------------------------------------------------- | ------------------------------------------------------- |
| Starts when collection begins                     | Can remain active without a collector                   |
| Producer runs separately for every collector      | One producer is shared between collectors               |
| Every collector receives its own sequence         | Collectors receive the shared current value             |
| A new collector usually starts from the beginning | A new collector joins the ongoing stream                |
| Example: separate theatre show                    | Example: Netflix live broadcast                         |
| Created using `flow { }`                          | Created using `StateFlow`, `SharedFlow`, or `stateIn()` |

## Application Features

* Interactive Jetpack Compose interface
* Two Theatre collectors
* Two Netflix collectors
* Join and leave controls
* Live scene and position counters
* Collector event logs
* Cold Flow demonstration
* Hot StateFlow demonstration
* Lifecycle-aware state collection
* ViewModel-based Flow management
* Reset functionality

## Technologies Used

* Kotlin
* Kotlin Coroutines
* Kotlin Flow
* StateFlow
* Jetpack Compose
* Material 3
* Android ViewModel
* Lifecycle Runtime Compose
* MVVM architecture

## Project Structure

```text
app/src/main/java/com/example/flowdemo/
├── MainActivity.kt
├── FlowDemoUiState.kt
├── FlowDemoViewModel.kt
└── FlowDemoScreen.kt

screenshots/
├── 01-start.svg
├── 02-cold-flow.svg
└── 03-hot-flow.svg
```

## Required Dependencies

Add the following dependencies to `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    implementation(
        "androidx.compose.material:material-icons-extended"
    )
}
```

If your project uses the Compose BOM:

```kotlin
dependencies {
    val composeBom = platform(
        "androidx.compose:compose-bom:2026.08.00"
    )

    implementation(composeBom)

    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
}
```

## How to Run

1. Clone or download the project.
2. Open the project in Android Studio.
3. Select JDK 17.
4. Install Android SDK 36 if Android Studio requests it.
5. Sync the Gradle files.
6. Select an emulator or physical Android device.
7. Run the `app` configuration.

## How to Perform the Demonstration

### Test the Cold Flow

1. Find the **Theatre — Cold Flow** section.
2. Press `JOIN` for Viewer A.
3. Wait until Viewer A reaches Scene 3 or Scene 4.
4. Press `JOIN` for Viewer B.
5. Observe that Viewer B begins from Scene 1.
6. Notice that both viewers receive different scene numbers.

This happens because the body of `flow { }` runs independently for every collector.

### Test the Hot StateFlow

1. Find the **Netflix Live — Hot StateFlow** section.
2. Press `JOIN` for Viewer A.
3. Wait until the live position reaches 3 or 4.
4. Press `JOIN` for Viewer B.
5. Observe that Viewer B immediately receives the same position as Viewer A.
6. Press `LEAVE` for one viewer.
7. Notice that the other viewer continues receiving values.

This happens because both viewers collect the same shared `StateFlow`.

## Lifecycle-Aware Collection

The Compose screen collects the UI state using:

```kotlin
val uiState by viewModel.uiState.collectAsStateWithLifecycle()
```

This is preferred over directly calling `collectAsState()` because collection automatically follows the Android lifecycle.

When the screen is not in an active lifecycle state, collection is suspended.

## SharingStarted.Eagerly

The Netflix broadcast uses:

```kotlin
SharingStarted.Eagerly
```

This means the producer starts as soon as the ViewModel is created and continues running even when no viewers are collecting it.

Therefore, when a viewer leaves and joins again later, the viewer receives the current broadcast position instead of restarting from Position 1.

## Important Learning

```text
Cold Flow:
One collector = one new producer execution

Hot StateFlow:
Multiple collectors = one shared producer
```

The Theatre example demonstrates independent collection, while the Netflix example demonstrates shared real-time state.
