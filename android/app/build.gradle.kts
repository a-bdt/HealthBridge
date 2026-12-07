plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace = "de.opennutrition.bridge"
 compileSdk = 36
 defaultConfig {
  applicationId = "de.opennutrition.bridge"
  minSdk = 28
  targetSdk = 35
  versionCode = 19
  versionName = "0.7.1"
  buildConfigField("String", "RELEASE_PHASE", "\"DEV1\"")
 }
 buildFeatures { buildConfig = true }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies {
 implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
 implementation("androidx.activity:activity-ktx:1.10.1")
 implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
 implementation("androidx.health.connect:connect-client:1.1.0")
}

