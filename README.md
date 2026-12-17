# Mail Alarm (Android)

Rings a loud, looping alarm when an email from a chosen sender, or one containing chosen keywords, arrives.
It works with Gmail, Outlook, Yahoo, Samsung Email and Proton Mail, and you can add any other mail app.

## How it works
The app doesn't log in to your email. Android lets an app with **Notification access** read the notifications on your phone.
When your mail app shows a new-mail notification, Mail Alarm checks the sender and the subject/preview against your rules.
If they match, it:
- plays your phone's alarm sound on the **alarm channel**, so it rings even in Silent/Vibrate, at full alarm volume (your volume is put back afterwards)
- vibrates
- shows a full-screen red **STOP ALARM** screen, or a notification with a STOP button
- stops by itself after N minutes (2 by default)

Rules: you need at least one sender **or** one keyword. Every filter you fill in has to match.
- Senders only: any mail from those senders rings.
- Keywords only: any mail containing one of those words rings.
- Both: a mail rings only if it comes from one of those senders **and** contains one of those words.

> Gmail notifications show the sender's **display name** (e.g. "HDFC Bank"), not always their email address. Add the name too.

## Get the APK, option A: GitHub, no PC software needed
1. Create a new repository on github.com and upload every file in this folder, including `.github/workflows/build.yml`.
2. Open the **Actions** tab. The "Build APK" job starts on its own and takes about 3–5 minutes.
3. Open the finished run and download **MailAlarm-apk**. Unzip it to get `app-debug.apk`.
4. Copy the APK to your phone and open it. Allow "Install unknown apps" for your browser or file manager when Android asks.

## Get the APK, option B: Android Studio
Open this folder in Android Studio, let it sync, then choose **Run ▶** with your phone plugged in (USB debugging on),
or use **Build → Build APK(s)**.

## Setup on the phone
1. Open **Mail Alarm**, type your senders and/or keywords, and tap **SAVE**.
2. Tap **1. Allow notification access** and turn on Mail Alarm.
3. Tap **2. Allow full-screen alarm** (Android 14+).
4. Tap **3. Stop battery saver...**, find Mail Alarm, and choose **Don't optimize / Unrestricted**.
   On Xiaomi, Oppo, Vivo, Realme, OnePlus or Samsung, also turn on **Autostart** and set Battery to **No restrictions** for the app. If you skip this, these phones may kill it.
5. Tap **TEST ALARM** to check the sound. Then send yourself a matching email.
6. In your mail app (e.g. Gmail → Settings → your account), make sure notifications are **on** for that inbox or label. If the mail app shows no notification, the alarm can't fire.

## Files
- `MailListenerService.kt` reads mail notifications and applies the rules
- `AlarmPlayer.kt` handles the alarm sound, vibration, volume, the notification with the STOP button and the auto-stop
- `AlarmActivity.kt` is the full-screen STOP screen
- `MainActivity.kt` is the settings screen
- `Prefs.kt` holds the saved settings and the matching rules
