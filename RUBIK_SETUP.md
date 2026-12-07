# Rubik typography and elevated business cards

The phone and watch use Rubik for their shared typography. The first build downloads the official variable font from Google Fonts into each module's generated resources. Internet access to raw.githubusercontent.com is required on that first build. For offline builds, download the variable Rubik font from https://fonts.google.com/specimen/Rubik and place it at `fonts/Rubik.ttf` in the project root (not a static weight). Rubik is distributed under the SIL Open Font License: https://github.com/google/fonts/blob/main/ofl/rubik/OFL.txt.

The original background assets and queue logic are unchanged. Business cards use nearly opaque tinted gradients, gradient borders and elevation. Build and emulator testing are still required.
