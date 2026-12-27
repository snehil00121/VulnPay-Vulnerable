# VulnPay

VulnPay is an intentionally vulnerable payment app for practicing Android, API and source code security testing. It has a Spring Boot backend and an Android client.

> **Warning:** For local, authorized testing only. Do not deploy it on a public network or use real data.

## Features

- Login
- Account balance
- Money transfer by UPI ID or account number
- Transaction history

## Requirements

- Java 17 or later
- Android Studio with an emulator running Android 8.0 (API 26) or later
- Burp Suite Community or Professional (optional, to intercept traffic)

You do not need to compile anything.

## Quick Start

### 1. Download both files

- [vulnpay-backend.jar](https://github.com/snehil00121/VulnPay-Vulnerable/releases/download/v0.1.0-lab/vulnpay-backend.jar)
- [app-debug.apk](https://github.com/snehil00121/VulnPay-Vulnerable/releases/download/v0.1.0-lab/app-debug.apk)

### 2. Start the backend

```bash
java -jar vulnpay-backend.jar
```

Wait for `Started VulnpayApiApplication` and keep the terminal open. The API runs on `http://localhost:8888`.

### 3. Install the app

In Android Studio, open **Device Manager** (on the welcome screen: **More Actions > Virtual Device Manager**) and start an emulator. Drag `app-debug.apk` onto the emulator window, or run:

```bash
adb install -r app-debug.apk
```

### 4. Log in

Open **VulnPay** on the emulator and use a test account:

| Username | Password | UPI ID |
|---|---|---|
| `snehil` | `snehilsecure_pass001` | `snehil@vulnpay` |
| `alice` | `alicesecure_pass002` | `alice@vulnpay` |
| `bob` | `bobsecure_pass003` | `bob@vulnpay` |
| `kevin` | `kevinsecure_pass004` | `kevin@vulnpay` |

## Intercept Traffic with Burp Suite

The app uses plain HTTP, so you do not need to install a Burp certificate.

1. In Burp, go to **Proxy > Proxy settings** and edit the `127.0.0.1:8080` listener.
2. Open the **Request handling** tab and set:
   - **Redirect to host:** `127.0.0.1`
   - **Redirect to port:** `8888`
3. Point the emulator at Burp:

```bash
adb shell settings put global http_proxy 10.0.2.2:8080
```

4. Close and reopen VulnPay, then log in. The requests appear in **Proxy > HTTP history**.

The redirect is needed because `10.0.2.2` only exists inside the emulator, so Burp cannot reach it directly.

When you finish, turn the proxy off and clear the redirect in Burp:

```bash
adb shell settings put global http_proxy :0
```

## Troubleshooting

| Problem | Fix |
|---|---|
| Network error in the app | Check that the backend is running. If you used Burp, check that it is open or turn the proxy off. |
| `Port 8888 was already in use` | Stop the other program using port 8888, then start the backend again. |
| `UnsupportedClassVersionError` | Install Java 17 or later and check it with `java -version`. |
| `adb` not found | Use the one in `platform-tools` inside your Android SDK folder. |
| Backend runs in WSL and the app cannot connect | Run the JAR from Windows PowerShell instead. |

## Notes

- The app reaches the backend at `http://10.0.2.2:8888`, the emulator's address for your computer.
- Data resets each time the backend restarts.
- Press `Ctrl+C` in the terminal to stop the backend.

## Source Code

| Folder | Contents |
|---|---|
| `backend/` | Java, Spring Boot, H2 in-memory database |
| `android/` | Java, Retrofit, OkHttp |

## License

See [LICENSE](LICENSE).
