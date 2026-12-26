# VulnPay-Vulnerable

**VulnPay-Vulnerable** is an intentionally vulnerable payment application (Spring Boot API + Android client) built for practicing web/API security testing, Android mobile pentesting, source code review, and exploit chaining in a controlled local lab.

> **Disclaimer:** This repository contains intentional security vulnerabilities for educational and authorized testing purposes only. Do not deploy it to a public network or production environment.

## Architecture

- **Backend:** Java / Spring Boot (`com.vulnpay.api`) with an in-memory H2 database (`jdbc:h2:mem:vulndb`), running on `http://0.0.0.0:8888`.
- **Android Client:** Java (`com.vulnpay.app`) using Retrofit + OkHttp (`ApiClient`), connecting to `http://10.0.2.2:8888/` on the Android emulator.
- **Repository:** `https://github.com/snehil00121/VulnPay-Vulnerable`

## Setup & Running Locally

### Prerequisites
- **Java JDK 17+** (or the version configured in `backend/pom.xml`)
- **Maven** (or use the included `./mvnw` wrapper)
- **Android Studio** with an Android Emulator (API 24+ recommended)

### 1. Clone the Repository
```bash
git clone [https://github.com/snehil00121/VulnPay-Vulnerable.git](https://github.com/snehil00121/VulnPay-Vulnerable.git)
cd VulnPay-Vulnerable
```

### 2. Start the Backend API
```bash
cd backend
./mvnw spring-boot:run
```
- API base URL: `http://0.0.0.0:8888`
- H2 Web Console: `http://localhost:8888/h2-console`
  - JDBC URL: `jdbc:h2:mem:vulndb`
  - Username: `sa`
  - Password: `sa`

## Building the APK & Using It in Android Studio

### Option A: Build the APK from Android Studio UI
1. Open the `android/` folder in **Android Studio** and wait for Gradle sync to finish.
2. Check your build variant in the **Build Variants** tool window (typically `debug` for local lab testing).
3. Select **Build > Generate Bundle(s) / APK(s) > Generate APK(s)** (or **Build > Generate Signed Bundle / APK** for a keystore-signed APK).
4. Locate the output under:
   - Debug APK: `android/app/build/outputs/apk/debug/app-debug.apk`
   - Release APK: `android/app/build/outputs/apk/release/`

### Option B: Build the APK via Gradle
```bash
cd android
./gradlew :app:assembleDebug
```
Output path: `app/build/outputs/apk/debug/app-debug.apk`.

### Installing & Running on the Android Studio Emulator
1. Open **Device Manager** in Android Studio and start an emulator.
2. Install the APK:
   - **Drag & drop:** Drag `app-debug.apk` onto the running emulator window.
   - **ADB:**
     ```bash
     adb install -r android/app/build/outputs/apk/debug/app-debug.apk
     ```
3. Launch **VulnPay** from the app drawer (`LoginActivity`). It targets `http://10.0.2.2:8888/`, which maps to `localhost:8888` on your host machine.

### Inspecting / Re-Importing an Existing APK in Android Studio
- Go to **File > Profile or Debug APK** (or **Profile or debug APK** from the welcome screen) and select the `.apk` file.

> **Using a physical device instead of an emulator?** Update the base URL in `android/app/src/main/java/com/vulnpay/app/network/ApiClient.java` from `http://10.0.2.2:8888/` to your host machine's LAN IP (for example, `http://<your-ip>:8888/`), and ensure your device can reach port `8888`.

## Verification Commands
- Check backend reachability:
  ```bash
  curl -i http://localhost:8888/api/accounts
  ```
- Watch Android Logcat tags:
  ```bash
  adb logcat -s VulnPaySession VulnPayHTTP VulnPayTransfer
  ```
