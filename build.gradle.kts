import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.5.0"
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    // linear algebra (SVD) for Day07 part 2
    implementation("org.apache.commons:commons-math3:3.6.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.8.0")
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks {
    register<JavaExec>("run") {
        group = "application"
        description = "Runs a day with -PmainClass=Day06Kt (or another day's class)."
        classpath = sourceSets.main.get().runtimeClasspath
        mainClass.set(providers.gradleProperty("mainClass"))
        workingDir = rootDir
    }

    wrapper {
        gradleVersion = "9.9.3"
    }
}

dependencies {
    implementation("com.michael-bull.kotlin-itertools:kotlin-itertools-jvm:1.1.0")
}
