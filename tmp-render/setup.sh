set -e
cd "$(dirname "$0")/../android"
for m in app wear; do
  pkg=$([ $m = app ] && echo dev/nanodash/logger/ui || echo dev/nanodash/wear)
  mkdir -p $m/src/test/kotlin/$pkg; cp ../tmp-render/$m/RenderTest.kt $m/src/test/kotlin/$pkg/
  cat >> $m/build.gradle.kts <<'G'
android { testOptions { unitTests { isIncludeAndroidResources = true; all { it.maxHeapSize = "3g"; it.testLogging { exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL; events("passed", "failed") } } } } }
dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.19")
    testImplementation(platform(libs.compose.bom))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
G
done
