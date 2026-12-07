# NextIn QR and deep-link demos

A NextIn queue link opens the join form for a specific business. The customer
enters a name and party size, then taps **Join queue** to submit the request.

## Test the Orca Sightseeing link without a camera

Install and run the NextIn phone app. In the Android Studio terminal, list your
connected devices:

```bash
~/Library/Android/sdk/platform-tools/adb devices
```

Run the command below. Replace `emulator-5554` with your phone emulator's serial
if it differs.

```bash
~/Library/Android/sdk/platform-tools/adb -s emulator-5554 shell am start \
  -a android.intent.action.VIEW \
  -d 'nextin://join/orca-sightseeing' \
  com.example.nextin
```

The Orca Sightseeing join form should open. Opening the form is the expected
result for this deep-link test.

## Scan the Olive & Ember QR code

1. Display [Olive-Ember-QR.png](Olive-Ember-QR.png) on another screen.
2. In NextIn, open the customer home screen and tap **Scan a QR code**.
3. Scan the image and verify that the Olive & Ember join form opens.
4. To demonstrate joining, enter a name and party size, then tap **Join queue**.

For build and setup instructions, see the [main README](README.md).