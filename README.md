# PocketFlow: A Journey to Financial Clarity 💸✨

Welcome to **PocketFlow**, where tracking your expenses isn't a chore—it's a seamless, almost invisible part of your day. Built with a relentless focus on reducing friction, PocketFlow was born from a simple realization: if it takes more than 3 seconds to log an expense, you won't do it.

This is the Android adaptation, meticulously crafted for the Samsung Galaxy S23, bringing the premium, "lowered" aesthetic of iOS to the Android ecosystem without compromising on native performance or hardware integrations.

---

## The Story Behind PocketFlow 📖

Imagine you're walking out of a coffee shop. You just spent ₹350 on an iced latte. Usually, the thought process goes: *Unlock phone -> Find the budget app -> Wait for it to load -> Hit the '+' button -> Type the amount -> Select 'Food' -> Hit save.*

That's too many steps. PocketFlow changes the narrative.

### Chapter 1: The Frictionless Log (Hardware Integration)
Instead of launching an app, you simply double-tap the back of your Galaxy S23. 
*Boom.*
A sleek, transparent overlay gracefully drops down from the camera notch. It's not a full app interrupting your flow; it's just two fields: Amount and Reason. You type "350", "Coffee", hit Log, and the overlay vanishes into the notch. You haven't even broken your stride.

### Chapter 2: The Truth in Numbers (The Math Engine)
Behind the scenes, we don't mess around with floating-point errors. If you split a ₹100 bill with three friends, you shouldn't see `33.333333` and a missing penny. 
PocketFlow employs a strict `BigDecimal` math engine utilizing Banker's Rounding (`HALF_EVEN`). Every transaction is precise, every split balances perfectly. It's financial data integrity that corporate banks use, right in your pocket.

### Chapter 3: The Unforgiving Ledger (Data Integrity)
A true financial log shouldn't be easy to cheat. In PocketFlow, once a transaction ages past 7 days, it turns red. It becomes **Read-Only**. 
This 7-day edit window enforces discipline. You can't go back and tweak last month's numbers to make yourself feel better about your spending. The history is accurate, immutable, and brutally honest.

### Chapter 4: The 1:1 iOS Aesthetic (The Vibe)
Android apps often feel utilitarian. PocketFlow was designed differently. We brought over the premium, crisp, and vibrant iOS design language. From the "Spring" bouncy animations when you expand a card, to the custom-drawn Donut Chart with physical deadzones, the app feels alive, responsive, and a joy to look at.

---

## 🛠 Features at a Glance

*   **Notch Dropdown Logging:** A `SYSTEM_ALERT_WINDOW` overlay that pulls down from the top edge. Trigger it via Android Quick Settings or Samsung RegiStar Back-Tap.
*   **Glance Balance Widget:** An ultra-minimalist, pill-shaped home screen widget. It observes the Room database via Kotlin Flows, giving you your real-time balance without ever opening the app.
*   **The "Contri" Protocol:** Advanced split-calc logic. Lock specific amounts for specific friends, and let the engine distribute the remainder mathematically flawlessly.
*   **Zero-Creep Privacy:** No Internet permission. No Location permission. No Media Storage requests. Your financial data lives entirely on-device in a Room SQLite database. 
*   **Immersive Charting:** A custom Canvas-based interactive donut chart. Slices physically pop out on tap, with an intentional center deadzone to prevent accidental touches.

---

## 🚀 How to Run It

This project is built using standard Gradle. It's optimized for immediate deployment via ADB.

1.  **Clone the Repo:**
    ```bash
    git clone https://github.com/pr1t4m-d3y/Android-PocketFlow.git
    cd Android-PocketFlow
    ```

2.  **Build It:**
    ```bash
    # On Windows:
    gradlew.bat assembleDebug
    
    # On macOS/Linux:
    ./gradlew assembleDebug
    ```

3.  **Install via ADB (Make sure your S23 is connected):**
    ```bash
    adb install app/build/outputs/apk/debug/app-debug.apk
    ```

> [!IMPORTANT]
> **To use the Notch Overlay:** You must manually grant the "Display over other apps" permission in Android Settings -> Apps -> PocketFlow -> Appear on top.

---
*Built with ❤️ utilizing Jetpack Compose, Room, and raw BigDecimal power.*
