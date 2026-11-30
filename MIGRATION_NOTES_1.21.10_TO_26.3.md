# Fabric migration notes: 1.21.10 to 26.3

These are reusable build-environment notes for migrating another Fabric mod from
Minecraft 1.21.10 to 26.3. They intentionally exclude changes specific to this
mod's features and source code.

## Required toolchain

- Install and use a full **JDK 25**. Minecraft 26.3 targets Java 25; a JRE is
  not sufficient for compilation.
- Use Gradle **9.8.0 or newer** with current Loom 1.19 builds.
- In VS Code, configure both the Java language server and Gradle import to use
  the JDK 25 installation. For example:

  ```json
  "java.jdt.ls.java.home": "C:\\Program Files\\Java\\jdk-25.0.5.1",
  "java.import.gradle.java.home": "C:\\Program Files\\Java\\jdk-25.0.5.1",
  "java.configuration.runtimes": [
    {
      "name": "JavaSE-25",
      "path": "C:\\Program Files\\Java\\jdk-25.0.5.1",
      "default": true
    }
  ]
  ```

  Adjust the path to match the installed JDK version.

## Gradle wrapper

In `gradle/wrapper/gradle-wrapper.properties`:

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-9.8.0-bin.zip
```

## Gradle properties

Use current 26.3-compatible versions. The following set was verified during
this migration:

```properties
minecraft_version=26.3
loader_version=0.20.1
loom_version=1.19-SNAPSHOT
fabric_version=0.166.2+26.3
```

## Non-remapping Loom is required

Minecraft 26.1 and later are unobfuscated. Use the non-remapping Loom plugin:

```groovy
plugins {
    id 'net.fabricmc.fabric-loom' version "${loom_version}"
}
```

Do **not** use `net.fabricmc.fabric-loom-remap`; that plugin is for Minecraft
1.21.11 and older.

## Remove mappings

Minecraft 26.3 has no Yarn mapping artifact and does not need a mappings
dependency. Remove both of these old declarations:

```properties
yarn_mappings=1.21.10+build.3
```

```groovy
mappings "net.fabricmc:yarn:${project.yarn_mappings}:v2"
```

If Gradle reports `Configuration 'mappings' has no dependencies`, the old
remapping Loom plugin is still being applied. Change the plugin ID rather than
adding a mappings dependency.

## Dependencies

With non-remapping Loom, replace Loom's remapping dependency configurations:

```groovy
modImplementation "group:artifact:version"
modApi "group:artifact:version"
modCompileOnly "group:artifact:version"
```

with standard Gradle configurations:

```groovy
implementation "group:artifact:version"
api "group:artifact:version"
compileOnly "group:artifact:version"
```

At a minimum, a basic Fabric 26.3 dependency block is:

```groovy
dependencies {
    minecraft "com.mojang:minecraft:${project.minecraft_version}"
    implementation "net.fabricmc:fabric-loader:${project.loader_version}"
    implementation "net.fabricmc.fabric-api:fabric-api:${project.fabric_version}"
}
```

## Java target

Set the compiler release and project compatibility to Java 25:

```groovy
tasks.withType(JavaCompile).configureEach {
    it.options.release = 25
}

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}
```

Update the mod metadata as well:

```json
"minecraft": "~26.3",
"java": ">=25"
```

## Common VS Code and Gradle recovery steps

- Open the project folder, not individual files.
- Run **Developer: Reload Window** after changing the configured JDK.
- Run **Gradle: Refresh Gradle Project** after build-script changes.
- If a Loom cache lock persists after a cancelled import, stop Gradle with
  `./gradlew --stop`, then refresh once. Do not run multiple refreshes at the
  same time.
- A message about a previous process disowning a Loom cache lock is expected
  after an interrupted build. Loom will rebuild that cache automatically.

## Build verification

From a terminal using JDK 25:

```powershell
./gradlew.bat build
```

Once the build configuration succeeds, remaining compiler errors are source
migration work caused by the 26.x API and naming changes.

## References

- [Fabric Loom documentation](https://docs.fabricmc.net/develop/loom/)
- [Fabric's 26.3 porting guide](https://docs.fabricmc.net/develop/porting/)
- [Fabric Develop version selector](https://fabricmc.net/develop/)
