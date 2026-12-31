plugins {
    alias(libs.plugins.android.library)
    `maven-publish`
}

val libVersion = providers
    .gradleProperty("VERSION")
    .orElse("0.0.0-SNAPSHOT")
    .get()

android {
    namespace = "pt.bolachalabs.strokeedittext"

    compileSdk {
        version = release(36)
    }

    defaultConfig {
        minSdk = 28

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

afterEvaluate {
    publishing {

        publications {
            register<MavenPublication>("release") {
                from(components["release"])

                groupId = "com.github.bolachalabs"
                artifactId = "StrokeEditText"
                version = libVersion
            }
        }
    }
}

dependencies {
    implementation(libs.appcompat)

    testImplementation(libs.junit)

    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}