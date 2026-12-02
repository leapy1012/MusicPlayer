# DreamMusicPlayer


## Restored regression tests

Use the configured JDK, Android SDK and offline Maven repository.

```bat
gradlew.bat --offline testDebugUnitTest
gradlew.bat --offline assembleDebugAndroidTest
```

Host results are under each module's `build/test-results/testDebugUnitTest/`.
Instrumented APK assembly compiles device tests; it does not run them on a phone.
