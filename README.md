# Super Mario Coin Rush
A portrait Android arcade game. Touch the left or right half of the playfield to move Mario in that direction and collect falling coins.
- Each coin is worth 1 point.
- Every 10 coins advances a level and increases coin fall speed.
- The score and level are shown at the top; EXIT closes the app.
## Build
Requires JDK 17 and Android SDK. Run `gradle assembleDebug`. APK: `app/build/outputs/apk/debug/app-debug.apk`.
GitHub Actions retains the downloadable build artifact for 7 days. Push a tag such as `v1.0.0` to publish a GitHub Release.
