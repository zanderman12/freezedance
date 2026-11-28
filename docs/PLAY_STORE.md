# Publishing to Google Play

1. **Pick the final application ID** in `app/build.gradle.kts` (currently `com.freezedance.app`).
   It can never change after the first upload.
2. **Create a signing key** and an upload build: Android Studio → Build → Generate Signed App Bundle.
   Keep the key safe and out of git (`*.jks` is already ignored).
3. **Play Console → create the app**, then fill in:
   - *Target audience and content*: include the kids' age groups. This enrolls the app in the
     **Families policy** (stricter review). The app is built for it: no ads, no analytics,
     no data collection, and purchases sit behind an adult check.
   - *Data safety*: "No data collected or shared."
   - *Privacy policy URL*: host `PRIVACY.md` somewhere public (for example GitHub Pages) and link it.
4. **Tips** (optional): set up a payments profile (merchant account), then under
   *Monetize → Products → In-app products* create three **consumable** products with IDs
   `tip_small`, `tip_medium`, `tip_large` (for example "Small coffee" $1.99, "Big coffee" $4.99,
   "Coffee and cake" $9.99). Tips only show up in copies installed from Play, including the
   internal testing track. Debug APKs show "Tips aren't available".
5. Upload to **Internal testing** first, try it on a real phone with Spotify, then promote it.

