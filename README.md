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

In Android Studio, open **Device Manager** and start an emulator. Drag `app-debug.apk` onto the emulator window, or run:

```bash
adb install -r app-debug.apk
```

### 4. Log in

Open **VulnPay** on the emulator and use a test account:

| Username | Password | UPI ID |
|---|---|---|
| `alice` | `ADD_PASSWORD` | `alice@vulnpay` |
| `bob` | `ADD_PASSWORD` | `bob@vulnpay` |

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
