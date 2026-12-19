plugins {
	alias(libs.plugins.kotlinMultiplatform)
	alias(libs.plugins.composeMultiplatform)
	alias(libs.plugins.composeCompiler)
}

kotlin {
	wasmJs {
		browser()
		binaries.executable()
	}
	
	sourceSets {
		commonMain.dependencies {
			implementation(project(":app:shared"))
			implementation(libs.kotlinx.serialization.json)
			
			implementation(libs.compose.ui)
		}
	}
}
