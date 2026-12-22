import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

plugins {
	alias(libs.plugins.kotlinMultiplatform)
	alias(libs.plugins.androidMultiplatformLibrary)
	alias(libs.plugins.kotlinSerialization)
	alias(libs.plugins.ksp)
}

kotlin {
	iosArm64()
	iosSimulatorArm64()
	jvm()
	wasmJs {
		browser()
	}
	android {
		namespace = "be.compuwave.toudin.core"
		compileSdk {
			version = release(libs.versions.android.compileSdk.get().toInt()) {
				minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
			}
		}
		minSdk = libs.versions.android.minSdk.get().toInt()
		compilerOptions {
			jvmTarget = JvmTarget.JVM_11
		}
		androidResources {
			enable = true
		}
		withHostTest {
			isIncludeAndroidResources = true
		}
	}
	sourceSets {
		named("commonMain") {
			kotlin.srcDir("build/generated/ksp/metadata/commonMain/kotlin")
		}
		commonMain.dependencies {
			api(libs.kotlinx.datetime)
			api(libs.kotlinx.serialization.json)
			api(libs.kmapper.annotations)
			api(libs.kmapper.converters)
		}
		commonTest.dependencies {
			implementation(libs.kotlin.test)
		}
	}
}

dependencies {
	add("kspCommonMainMetadata", libs.kmapper.processor)
}

tasks.matching { it.name.startsWith("ksp") && it.name != "kspCommonMainKotlinMetadata" }.configureEach {
	dependsOn("kspCommonMainKotlinMetadata")
}

tasks.withType<KotlinCompilationTask<*>>().configureEach {
	if (name != "kspCommonMainKotlinMetadata") {
		dependsOn("kspCommonMainKotlinMetadata")
	}
}
