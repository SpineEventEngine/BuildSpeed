/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

import io.spine.gradle.UpdateJournal
import io.spine.gradle.repo.standardToSpineSdk
import io.spine.tools.gradle.lib.spineExtension
import io.spine.tools.validation.gradle.ValidationExtension
import java.util.function.Supplier
import org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17

buildscript {
    standardSpineSdkRepositories()
    dependencies {
        classpath(libs.spineCompiler)
        classpath(libs.coreJvmCompiler)
    }
}

group = "io.spine.tools.tests"
version = "2.0.0-SNAPSHOT"

plugins {
    java
    kotlin("jvm") version "2.3.21"
    id("com.google.protobuf") version "0.10.0"
    id("com.osacky.doctor") version "0.12.0"
}

val targetJvmVersion = JVM_17

kotlin {
    explicitApi()
    compilerOptions {
        jvmTarget.set(targetJvmVersion)
    }
}

tasks.withType<JavaCompile>().configureEach {
    val javaVer = targetJvmVersion.target
    sourceCompatibility = javaVer
    targetCompatibility = javaVer
}

apply(plugin = "io.spine.core-jvm")

repositories.standardToSpineSdk()

dependencies {
    implementation(libs.coreJvmServer)
}

val customConfigFile = "../build-speed.gradle.kts"

if (file(customConfigFile).exists()) {
    apply(from = customConfigFile)
}

afterEvaluate {
    val validationExtension = spineExtension<ValidationExtension>()
    validationExtension.java.suppressWarnings.unsignedFields.set(true)
}

/**
 * Set up the `recordExecTime` task that logs the execution time of the build.
 *
 * In order to record the true time of Gradle's task execution phase, we obtain the current time
 * in the `afterEvaluate` block in this script. This start time is passed to the task.
 * The task calculates the execution time and stores this info in a journal file.
 *
 * `recordExecTime` runs each time `build` is called.
 */

var startTimeMillis: Long? = null

afterEvaluate {
    startTimeMillis = System.currentTimeMillis()
}

val recordExecTime = tasks.register<UpdateJournal>("recordExecTime") {
    description = "Records the execution time of the build in a journal file."
    startTime = Supplier { startTimeMillis!! }
    versions.set(
        mapOf(
            "Compiler" to libs.versions.spineCompiler.get(),
            "CoreJvmCompiler" to libs.versions.coreJvmCompiler.get(),
            "CoreJvm" to libs.versions.coreJvm.get(),
            "Validation" to libs.versions.validation.get(),
        )
    )
}
tasks.build {
    finalizedBy(recordExecTime)
}
