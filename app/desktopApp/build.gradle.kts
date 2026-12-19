import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
	alias(libs.plugins.kotlinJvm)
	alias(libs.plugins.composeMultiplatform)
	alias(libs.plugins.composeCompiler)
}

dependencies {
	implementation(project(":app:shared"))
	implementation(libs.kotlinx.serialization.json)
	
	implementation(libs.compose.ui)
	implementation(libs.kotlinx.coroutinesSwing)
	
	implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
	application {
		mainClass = "be.compuwave.toudin.MainKt"
		
		nativeDistributions {
			targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
			packageName = "be.compuwave.toudin"
			packageVersion = "1.0.0"
		}
	}
}
