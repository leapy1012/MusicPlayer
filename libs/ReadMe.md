# DreamMusicPlayer libraries

Paths below are relative to the project root. The AOSP header JARs are Soong
`classes-header.jar` snapshots renamed when copied into `libs/`.

## AOSP output paths

- `libs/framework.jar` (base framework APIs, excluding APEX modules):

  ```text
  A:\AP_V1_Work\mtk_u0.mp1.rc_hxy_ph\alps\u0_sys\out_sys\target\common\obj\JAVA_LIBRARIES\framework-minus-apex_intermediates\classes-header.jar
  ```

- `libs/dream-framework.jar` (DreamOS framework extensions):

  ```text
  A:\AP_V1_Work\mtk_u0.mp1.rc_hxy_ph\alps\u0_sys\out_sys\target\common\obj\JAVA_LIBRARIES\dream-framework_intermediates\classes-header.jar
  ```

Both are `compileOnly` dependencies. `gradle/dream-framework-apis.gradle` puts
the platform headers before SDK stubs during compilation. The device provides
the runtime implementations; the header JARs are not packaged into the APK.
Keep compatible firmware headers together. Gradle uses the bundled copies and
does not need access to the AOSP checkout to read these declarations.

## Bundled header SHA-256 checksums

Later AOSP builds can replace files at the source paths above. These checksums
identify the snapshots bundled with this project:

- `framework.jar`: `b6bc56c2abac76619898659327ac9bc2bcc7ba209bad1eec15f972aa3bdecbfe`
- `dream-framework.jar`: `1fe1262afed2af8048a37b7b43aa4fa147ebfaf133ede665e11500ffb1b15319`

## Shared COUI release AARs

- `libs/dream-coui-2.1.0.aar` comes from
  `D:\Work\AOSP\D960\DreamCOUI\dist\apps\dream-coui-2.1.0.aar`.
- `libs/dream-physicsengine-2.1.0.aar` comes from
  `D:\Work\AOSP\D960\DreamCOUI\dist\apps\dream-physicsengine-2.1.0.aar`.

These are the R8 release AARs and remain `implementation` dependencies even though
the app's own release build is plain. Their code/resources are packaged as needed.
Refresh them from matching DreamCOUI exports; do not substitute generated API stubs.

`gradle/wrapper/gradle-wrapper.jar` is Gradle bootstrap code, not an AOSP header.
