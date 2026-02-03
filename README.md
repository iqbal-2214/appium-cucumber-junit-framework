# Appium Cucumber JUnit 5 Framework

A professional, industry-standard mobile automation framework using **Appium**, **Cucumber**, and **JUnit 5**. This framework supports **true parallel execution** across Android and iOS devices using simultaneous JVM forks.

## 🚀 Features

- **Cross-Platform Support**: Run tests on Android and iOS.
- **True Parallel Execution**: Uses Maven Surefire's `forkCount` to run Android and iOS tests efficiently in separate processes at the same time.
- **Thread-Safe State**: Uses `InheritableThreadLocal` in `ConfigLoader` and `DriverFactory` to manage platform state and drivers in parallel threads.
- **BDD Approach**: Uses Cucumber (Gherkin) for readable test scenarios.
- **System Property Overrides**: All `config.properties` values can be overridden via command-line arguments (e.g., `-Dplatform.name=ios`).
- **Clean Structure**: Separation of concerns with Framework Code in `src/main/java` and Test Code in `src/test/java`.
- **Page Object Model**: Maintainable page classes for UI interactions.
- **Context Hooks**: Platform-specific hooks to automatically set up the correct environment before testing.

## 📂 Folder Structure

The project follows a standard Maven directory layout:

```text
src/
├── main/
│   ├── java/
│   │   ├── utils/          # Core utilities (DriverFactory, ConfigLoader)
│   │   └── context/        # Platform context hooks (AndroidContextHook, IOSContextHook)
│   └── resources/
│       └── config.properties # Global configuration (Capabilities, URLs)
├── test/
│   ├── java/
│   │   ├── hooks/          # Global Cucumber hooks (Driver setup/teardown, Screenshots)
│   │   ├── pages/          # Page Object Classes
│   │   ├── runners/        # JUnit 5 Test Runners (AndroidRunner, IOSRunner)
│   │   └── stepdefs/       # Cucumber Step Definitions
│   └── resources/
│       └── features/       # Gherkin .feature files
```

## 🛠️ Setup

1.  **Prerequisites**:
    *   Java JDK 17+
    *   Maven 3.8+
    *   Appium Server 2.0+ (`npm install -g appium`)
    *   Android Studio / SDK (for Android tests)
    *   Xcode (for iOS tests, macOS only)

2.  **Configuration**:
    *   Open `src/main/resources/config.properties`.
    *   Update `appium.server.url` if different from default.
    *   Update `android.appPackage` / `android.appActivity`.
    *   Update `ios.bundleId`.
    *   **Crucial**: Update `ios.udid` with your connected real device UDID or Simulator UUID.

## 🏃 Run Commands

### Run Everything (Parallel Android + iOS)
The default `test` phase is configured to run both `AndroidRunner` and `IOSRunner` in parallel forks.

```bash
mvn clean test
```

### Run Specific Platform
To run only one platform, use `-Dtest`:

**Android Only:**
```bash
mvn clean test -Dtest=AndroidRunner
```

**iOS Only:**
```bash
mvn clean test -Dtest=IOSRunner
```

### Override Configuration at Runtime
You can override any property from `config.properties` using system properties:

```bash
mvn clean test -Dtest=AndroidRunner -Dandroid.deviceName="Pixel_7_API_33"
```

## 🐞 Debugging & Troubleshooting

**1. "Unknown device or simulator UDID"**
*   **Cause**: The iOS device with the specific UDID in `config.properties` is not connected or trusted.
*   **Fix**: Run `xcrun XCTrace list devices` in terminal to find valid UDIDs. Update `ios.udid` in `config.properties`.

**2. "SessionNotCreatedException"**
*   **Cause**: Appium server is not running or wrong path to app/bundleId.
*   **Fix**: Ensure `appium` is running in a separate terminal window. Check `bundleId` is correct for the installed app.

**3. "Driver is null"**
*   **Cause**: The `@Before` hook failed to initialize the driver, usually due to a capabilities error.
*   **Fix**: Check the console logs *above* the NullPointerException for the root cause (usually an Appium error response).

**4. Lint / Compilation Warnings**
*   The project uses `<release>17</release>` to ensure compatibility. Ensure your JAVA_HOME points to JDK 17 or higher.

## ⚙️ How Parallel Execution Works

1.  `pom.xml` configures `maven-surefire-plugin` with `<forkCount>2</forkCount>`.
2.  Maven spawns two separate JVM processes.
3.  **Process A** picks up `AndroidRunner`.
    *   `AndroidContextHook` runs first, setting `ConfigLoader`'s thread-local platform to `android`.
    *   `DriverFactory` reads this thread-local value and starts an Android Driver.
4.  **Process B** picks up `IOSRunner`.
    *   `IOSContextHook` runs first, setting `ConfigLoader`'s thread-local platform to `ios`.
    *   `DriverFactory` reads this thread-local value and starts an iOS Driver.
5.  Both run simultaneously without stepping on each other's configuration.
