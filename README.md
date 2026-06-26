# Sun Batteries - Solar & Power Solutions

An Android-based e-commerce store and administrator portal for managing solar and power solution products (Tubular batteries, Sine Wave inverters, Lithium-ion energy walls, RO water filters, solar panels, and solar accessories).

---

## 📁 Repository Exclusions (`.gitignore`)

To ensure that your Firebase server-side structure, database credentials, and security keys remain hidden and are never pushed to public repositories, the following files are excluded in the [root .gitignore](file:///c:/Users/AdmiN/AndroidStudioProjects/Sunbatteries/.gitignore):

* **`app/google-services.json`**: Contains your Firebase Android Project API keys, Project ID, Database URLs, and Client IDs. **Never share or push this file.**
* **`admin-web/.env` files**: Stores backend credentials for the Vite-based Web Administration panel.
* **`local.properties`**: Contains paths to the local Android SDK.
* **`*.jks` & `*.keystore`**: Production release certificates used to sign the APK.
* **`build/` & `node_modules/`**: Local cache, build assets, and package folders.

---

## ⚡ UPI Payment Limits & Intents (Important Notice)

During checkout, when you launch the UPI transaction, you may encounter a message reading **`"Your daily limit exceeded"`** or **`"Transaction limit exceeded"`** in GPay, PhonePe, or Paytm, even though direct peer-to-peer transfers are completing successfully on the same day.

### Cause of the Issue
This is **not a code bug** but is an **NPCI and banking network security regulation**:
1. **Personal UPI ID Restrictions**: The app currently uses a personal UPI address (`anasss1107@okaxis`). 
2. **Deep-Link Limits**: When you manually scan a QR code or type a personal UPI ID, banks treat it as a direct Peer-to-Peer (P2P) transaction, allowing limits up to ₹1,00,000. However, when you launch a UPI transaction from within an app via a deep-link intent (`upi://pay`), banks flag it as an automated/app-initiated transfer.
3. **Throttled Limits**: To prevent fraud, NPCI caps unverified app-initiated personal transfers at **₹2,000** (and sometimes ₹0). Since batteries and inverters cost more (e.g., ₹8,299 or ₹15,499), GPay and PhonePe will block the intent and display the limit error.

### Solution for Production
To accept payments for high-value items, you must upgrade to a **verified Merchant/Business UPI ID**:
1. Register for a merchant business account (via GPay Business, PhonePe Business, Paytm Business, or your bank).
2. Retrieve your **Merchant Category Code (MCC)** (a 4-digit code, e.g., `5732` for electronics).
3. Update [UpiPaymentScreen.kt](file:///c:/Users/AdmiN/AndroidStudioProjects/Sunbatteries/app/src/main/java/com/anas/sunbatteries/ui/home/UpiPaymentScreen.kt) to pass the merchant category code (`mc`) parameter inside the UPI URI:
   ```kotlin
   val upiUri = Uri.Builder()
       .scheme("upi")
       .authority("pay")
       .appendQueryParameter("pa", MERCHANT_UPI_ID) // E.g., yourname@merchant
       .appendQueryParameter("pn", MERCHANT_NAME)
       .appendQueryParameter("mc", MERCHANT_CODE)   // E.g., "5732" (verified merchant category code)
       .appendQueryParameter("am", String.format(Locale.US, "%.2f", totalAmount))
       .appendQueryParameter("cu", "INR")
       .appendQueryParameter("tn", "Order $newOrderId - Sun Batteries")
       .appendQueryParameter("tr", newOrderId)
       .build()
   ```

---

## 📦 How to Deploy & Install the APK Manually

The debug build finishes compilation and generates a packaged APK inside the `app/build/outputs/apk/` directory.

### Step-by-Step Installation
1. Enable **Developer Options** and **USB Debugging** on your Android phone.
2. Connect your phone to your computer via USB.
3. Open a terminal in the project root folder.
4. Run the Gradle wrapper task to compile the project:
   ```bash
   ./gradlew assembleDebug
   ```
5. Install the resulting debug APK to your connected phone using ADB:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

---

## 🛠️ Application Components

* **Mobile App (Android)**: Built with Jetpack Compose, Material Design 3, Kotlin, and integrates with Firebase Firestore (Database) and Firebase Authentication.
* **Admin Web Portal**: Built with React (Vite) and TailwindCSS, hosted on Firebase hosting to upload new products, update catalog availability, and manage inquiries/voice note tickets.
