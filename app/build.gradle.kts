plugins {
	alias(libs.plugins.android.application)
	alias(libs.plugins.kotlin.ksp)
	alias(libs.plugins.kotlin.compose)
	alias(libs.plugins.serialization)
	alias(libs.plugins.koin.compiler) // https://insert-koin.io/
}

android {
	namespace = "com.calimuun.starsk"
	compileSdk {
		version = release(37) {
			minorApiLevel = 2
		}
	}

	defaultConfig {
		applicationId = "com.calimuun.starsk"
		minSdk = 26
		targetSdk = 37
		versionCode = 2
		versionName = "2.0.0"
	}

	buildTypes {
		release {
			isMinifyEnabled = false
			proguardFiles(
				getDefaultProguardFile("proguard-android-optimize.txt"),
				"proguard-rules.pro"
			)
		}
	}

	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_11
		targetCompatibility = JavaVersion.VERSION_11
	}

	buildFeatures {
		compose = true
		buildConfig = true
	}
}

dependencies {
	implementation(libs.core.ktx)
	implementation(libs.lifecycle.viewmodel.ktx)
	implementation(libs.splashscreen)
	implementation(libs.datastore)
	implementation(libs.activity.compose)

	implementation(libs.room)
	implementation(libs.room.ktx)
	ksp(libs.room.compiler)

	implementation(platform(libs.compose.bom))
	implementation(libs.compose.ui)
	implementation(libs.compose.ui.graphics)
	implementation(libs.compose.ui.tooling.preview)
	implementation(libs.compose.material3)
	implementation(libs.viewmodel.compose)
	implementation(libs.navigation3.runtime)
	implementation(libs.navigation3.ui)
	debugImplementation(libs.compose.ui.tooling)

	implementation(libs.konfetti.compose) // https://github.com/DanielMartinus/Konfetti

	implementation(libs.koin) // https://insert-koin.io/
	implementation(libs.koin.compose) // https://insert-koin.io/
}