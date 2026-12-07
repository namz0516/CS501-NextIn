# NextIn QR scanner demo

Use NextIn's built-in QR scanner to open the Olive & Ember join form.

## Scan the QR code

1. Run the NextIn phone app on an Android device or emulator with Google Play
   services.
2. Open [Olive-Ember-QR.png](Olive-Ember-QR.png) on another screen.
3. In NextIn, open the customer home screen and tap the QR icon labeled
   **Scan a QR code**.
4. Point the camera at the image. The **Olive & Ember** join form should open.
5. Enter a name and party size, then tap **Join queue**. Open **My Queue** to
   check the entry.

## Test the link without a camera

With the phone emulator running and NextIn installed, run:

```bash
adb shell am start -a android.intent.action.VIEW -d "nextin://join/olive-ember"
```

This opens the same join form. To demonstrate camera scanning, use the steps above.

See the [main README](README.md#demo-setup) for demo setup and
[the Orca guide](ORCA_QR_README.md) for the separate Orca deep-link test.