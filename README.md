# VulnPay

VulnPay is an intentionally vulnerable payment app for practicing Android, API and source code security testing. It has a Spring Boot backend and an Android client.

> **Warning:** For local, authorized testing only. Do not deploy it on a public network or use real data.

<img width="2000" height="1238" alt="Architecture" src="https://github.com/user-attachments/assets/09f4845d-c55f-4b91-b060-b54a7f87f3de" />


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

## Setup and Run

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

## Architecture

```mermaid
flowchart LR
    A["Android app<br/>Java, Retrofit"] -->|"HTTP + token"| B["Burp Suite<br/>optional, port 8080"]
    B --> C["Spring Boot API<br/>port 8888"]
    A -->|"HTTP + token"| C
    C --> D[("H2 database<br/>in memory")]
```

## Screenshots

| Login | Dashboard | Transfer |
|---|---|---|
| <img src="docs/images/login.png" width="220" alt="Login screen"> | <img src="docs/images/dashboard.png" width="220" alt="Dashboard screen"> | <img src="docs/images/transfer.png" width="220" alt="Transfer screen"> |

## Source Code

| Folder | Contents |
|---|---|
| `backend/` | Java, Spring Boot, H2 in-memory database |
| `android/` | Java, Retrofit, OkHttp |

## License

See [LICENSE](LICENSE).

## Vulnerabilities

The lab has 19 documented vulnerabilities across access control, payments and UPI, server configuration, and the Android app. Try to find them yourself first.

<details>
<summary><b>Show the full list with test steps and fixes (spoilers)</b></summary>

API paths are relative to `http://localhost:8888`. Unless a step says otherwise, log in as `alice` and send her token as `Authorization: Bearer <token>`.

### Access Control and Sessions

| # | Vulnerability | CWE | How to test | Fix |
|---|---|---|---|---|
| 1 | IDOR on accounts | CWE-639 | `GET /api/accounts/3` returns Bob's account | Look up the account by ID and owner, and return 404 if it is not theirs |
| 2 | IDOR on transactions | CWE-639 | `GET /api/transactions/3` returns a payment between Kevin and Snehil | Allow only the sender or receiver to read it |
| 3 | Username enumeration | CWE-204 | Login returns `User not found` or `Invalid password` | Return one generic message for both |
| 4 | No login rate limit | CWE-307 | Send many wrong passwords; there is no lockout or delay | Limit attempts per account and per IP |
| 5 | Tokens never expire | CWE-613 | An old token works until the backend restarts | Set an expiry time and check it on each request |
| 6 | Logout does not revoke the token | CWE-613 | Log out in the app, then reuse the token in Burp Repeater | Add a logout API that deletes the token on the server |

### Payments and UPI

| # | Vulnerability | CWE | How to test | Fix |
|---|---|---|---|---|
| 7 | Race condition on transfer | CWE-367 | Send two transfers to **different** recipients in parallel. Both are paid, but the sender is debited once | Lock the account rows before checking the balance |
| 8 | Rounding creates money | CWE-682 | Transfer `0.005`. The receiver gains 0.01 and the sender loses nothing | Reject amounts with more than 2 decimal places |
| 9 | Zero-value transfer | CWE-20 | Transfer `0.0000001`. It is accepted as `0.000000` | Validate the amount after setting the scale, with a minimum of 0.01 |
| 10 | No replay protection | CWE-837 | Send the same transfer request twice. It is paid twice | Require a unique idempotency key for each payment |
| 11 | No UPI PIN on payments | CWE-306 | A session token alone can transfer the full balance | Require a UPI PIN, checked on the server, for each payment |
| 12 | UPI ID enumeration | CWE-204 | Transfer a very large amount. A real UPI ID returns `Insufficient balance`, a fake one returns `Recipient account not found`, and no money moves | Rate limit lookups and check the balance before the recipient |

### Server Configuration

| # | Vulnerability | CWE | How to test | Fix |
|---|---|---|---|---|
| 13 | Stack traces in errors | CWE-209 | `GET /api/accounts/abc` | Return a generic error and log the details on the server |
| 14 | Exposed H2 console | CWE-489 | Open `/h2-console` and log in with `sa` / `sa` to `jdbc:h2:mem:vulndb` | Disable the console and use a strong database password |

### Android App

| # | Vulnerability | CWE | How to test | Fix |
|---|---|---|---|---|
| 15 | Token stored in plaintext | CWE-312 | `adb shell run-as com.vulnpay.app cat shared_prefs/vulnpay_prefs.xml` | Encrypt it with a key from Android Keystore |
| 16 | Token and passwords in logs | CWE-532 | `adb logcat -s VulnPaySession VulnPayHTTP VulnPayTransfer`, then log in | Remove sensitive logging from the app |
| 17 | App data backup allowed | CWE-530 | Check `android:allowBackup="true"` in the manifest | Set it to `false` or exclude the token file |
| 18 | Cleartext traffic | CWE-319 | Read the login request in Burp without installing a certificate | Use HTTPS and set `usesCleartextTraffic="false"` |
| 19 | Exported transfer screen | CWE-926 | `adb shell am start -n com.vulnpay.app/.TransferActivity` opens it without the login screen | Set `android:exported="false"` |

### Planned

- UPI PIN that is checked only in the app
- `upi://pay` deep link that lets another app change the payee or amount
- Fake UPI collect requests

</details>
