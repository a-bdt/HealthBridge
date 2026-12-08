plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace = "de.opennutrition.bridge"
 compileSdk = 36
 defaultConfig {
  applicationId = "de.opennutrition.bridge"
  minSdk = 28
  targetSdk = 35
  versionCode = 21
  versionName = "0.7.2"
  buildConfigField("String", "RELEASE_PHASE", "\"DEV1\"")
 }
 buildFeatures { buildConfig = true }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies {
 val cameraX = "1.6.2"
 implementation("androidx.camera:camera-core:$cameraX")
 implementation("androidx.camera:camera-camera2:$cameraX")
 implementation("androidx.camera:camera-lifecycle:$cameraX")
 implementation("androidx.camera:camera-view:$cameraX")
 implementation("com.google.zxing:core:3.5.4")
 implementation("androidx.activity:activity-ktx:1.10.1")
 implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
 implementation("androidx.health.connect:connect-client:1.1.0")
}

