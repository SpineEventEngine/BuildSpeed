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

package io.spine.gradle

import java.io.File
import java.time.Instant
import java.util.function.Supplier
import org.gradle.api.DefaultTask
import org.gradle.api.provider.MapProperty
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction

/**
 * This task tracks how long does the execution of the Gradle tasks take and logs the measurement
 * into a file.
 *
 * The tasks uses `journal.log` file in the project root directory. Along with the execution time,
 * we log the info about the run, such as the versions of Spine dependencies.
 *
 * In the journal, one line corresponds to one run.
 */
abstract class UpdateJournal : DefaultTask() {

    @get:Internal
    var startTime: Supplier<Long>? = null

    @get:Internal
    abstract val versions: MapProperty<String, String>

    init {
        outputs.upToDateWhen { false }
    }

    @TaskAction
    fun updateJournal() {
        val duration = calculateDuration()

        logger.lifecycle("Task execution took $duration.")

        val userName = System.getProperty("user.name")
        val timestamp = Instant.now().toString()
        val versions = printVersions()
        val logRecord = "$duration :: $userName :: $timestamp :: $versions"

        val logFile = prepareFile()

        var lines = logFile.readLines().toMutableList()
        if (lines.size > LOG_FILE_MAX_LINES) {
            lines = lines.subList(0, LOG_FILE_MAX_LINES)
        }
        val updatedLines = lines.toMutableList()

        val headingComment = lines.takeWhile { it.startsWith("#") }
        val commentSize = headingComment.size
        updatedLines.add(commentSize, logRecord)

        val separator = System.lineSeparator()
        val text = updatedLines.joinToString(separator) +
                ((if (updatedLines.last() != separator) separator else ""))
        logFile.writeText(text)
    }

    private fun prepareFile(): File {
        val logFile = project.file("${project.projectDir}/journal.log")
        if (!logFile.exists()) {
            logFile.createNewFile()
        }
        return logFile
    }

    private fun printVersions() = versions
        .get()
        .entries
        .joinToString(";") { (k, v) -> "$k:$v" }

    private fun calculateDuration(): String {
        val endTime = System.currentTimeMillis()
        val duration = endTime - startTime!!.get()
        val totalSeconds = duration / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "$minutes:$seconds"
    }
}

/**
 * The maximum number of history lines kept in the journal.
 */
private const val LOG_FILE_MAX_LINES = 500
