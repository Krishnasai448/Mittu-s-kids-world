# Parent Guide & Child-Safe Mode — Mittu Kids World

## Important Android Security Disclosure
A standard Android application **cannot silently block or lock out YouTube or other apps** installed on a phone. Mittu Kids World never attempts to bypass Android security permissions or accessibility controls.

## Option 1: Personal Phone (Everyday Supervised Use)
1. **Android App Pinning (Screen Pinning)**
   - Go to **Settings → Security & privacy → More security → App pinning** and turn it ON.
   - Turn on **Ask for PIN before unpinning**.
   - Open Mittu Kids World, toggle **Immersive Child Mode** in Parent Dashboard, or open Recents and tap **Pin**.
2. **Manage YouTube Separately**
   - Install **Google Family Link** on your parent phone and child's device to set daily app limits or block YouTube completely.
   - Alternatively, use Android **Digital Wellbeing → App timers** to set YouTube to 0 minutes during study hours.

## Option 2: Dedicated Child Tablet (Kiosk / Lock Task Mode)
For a dedicated learning tablet managed by a parent using Android Device Owner provisioning:
1. Factory reset the tablet before adding personal Google accounts.
2. Enable USB Debugging temporarily on a computer with `adb` installed.
3. Install Mittu Kids World and grant Device Owner status using your Device Policy Controller (DPC) setup or enterprise provisioning tool.
4. Once provisioned, `startLockTask()` keeps the device strictly inside Mittu Kids World until a parent enters the PIN and exits Child Mode.

## Healthy Screen Habits Built Into the App
- Short, bounded songs (never endless autoplay loops)
- Natural stopping points after Daily Missions
- Optional daily screen-time limit with a gentle break screen
- Optional bedtime moon rest screen (9 PM – 6 AM)
- Independent audio volume sliders plus a **Parent Max Volume Cap**
- No loot boxes, no countdown pressure, no ads, and no punitive streaks

## Privacy Summary
- All progress, stars, garden flowers, badges, and drawings remain **locally on your device**.
- No account creation, no cloud sync, no ads, no analytics.
- Drawings are stored privately inside the app's sandboxed storage folder.
- You can erase all local child data anytime via **Parent Dashboard → Reset All Child Progress**.
