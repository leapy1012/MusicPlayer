# DreamMusicPlayer


## Regression tests

Use the configured JDK, Android SDK and offline Maven repository.

```bat
gradlew.bat --offline testDebugUnitTest
gradlew.bat --offline assembleDebugAndroidTest
```

Host results are under each module's `build/test-results/testDebugUnitTest/`.
Instrumented APK assembly compiles device tests; it does not run them on a phone.

Robolectric/UI host tests and generated Dream framework test fixtures have been removed. Independent JVM logic tests remain. Device instrumentation tests remain.
