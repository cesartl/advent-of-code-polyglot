package com.ctl.aoc.kotlin.utils

import java.io.InputStream
import java.io.Reader
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.*

object InputUtils {

    private val inputPath: Path by lazy {
        val root = Paths.get("").toAbsolutePath().toString()
        Paths.get(root, "src/main/resources")
    }

    private val secrets: Map<String, String> by lazy {
        this.javaClass.classLoader.getResourceAsStream("secret.properties").use { secrets ->
            val properties = Properties()
            properties.load(secrets)
            properties.toMap()
        } as Map<String, String>
    }

    private fun resourcePath(year: Int, day: Int): Path {
        return Paths.get(inputPath.toAbsolutePath().toString(), "y$year", "day$day.txt")
    }

    private fun getStream(year: Int, day: Int): InputStream {
        return Files.newInputStream(resourcePath(year, day))
    }

    fun getStream(fileName: String): InputStream = this.javaClass.classLoader.getResourceAsStream(fileName)

    fun getString(fileName: String): String = getStream(fileName).bufferedReader().use { it.readText() }

    private fun getSequence(year: Int, day: Int): Sequence<Char> {
        return getStream(year, day).bufferedReader().asCharSequence()
    }

    private fun getStream(year: String, name: String): InputStream =
        this.javaClass.classLoader.getResourceAsStream("y$year/$name")

    fun getString(year: String, name: String): String = getStream(year, name).bufferedReader().use { it.readText() }

    fun getString(year: Int, day: Int): String = getStream(year, day).bufferedReader().use {
        it.readText()
    }

    fun getLines(year: String, name: String): Sequence<String> =
        getStream(year, name).bufferedReader().use { it.readLines().asSequence() }

    fun getLines(year: Int, day: Int): Sequence<String> =
       getAllLines(year, day).filter { it.isNotBlank() }

    private fun getAllLines(year: Int, day: Int): Sequence<String> =
        getStream(year, day).bufferedReader().use { it.readLines().asSequence() }

    fun downloadAndGetLines(year: Int, day: Int): Sequence<String> {
        downloadInputIfNeeded(year, day)
        return getLines(year, day)
    }

    fun downloadAndGetAllLines(year: Int, day: Int): Sequence<String> {
        downloadInputIfNeeded(year, day)
        return getAllLines(year, day)
    }


    fun downloadAndGetString(year: Int, day: Int): String {
        downloadInputIfNeeded(year, day)
        return getString(year, day)
    }

    fun downloadAndGetSequence(year: Int, day: Int): Sequence<Char> {
        downloadInputIfNeeded(year, day)
        return getSequence(year, day)
    }

    private fun downloadInputIfNeeded(year: Int, day: Int) {
        val resourcePath = resourcePath(year, day)
        if (!Files.exists(resourcePath)) {
            println("Input for y$year d$day doesn't exist. Downloading from adventofcode.com")
            val url = "https://adventofcode.com/$year/day/$day/input"
            val cookies = secrets.filterKeys { it == "session" }
            Files.createDirectories(resourcePath.parent)
            DownloadUtils.downloadFile(url, cookies).use { input ->
                val temporaryFile = Files.createTempFile(resourcePath.parent, "day$day-", ".tmp")
                try {
                    val bytes = Files.copy(input, temporaryFile, StandardCopyOption.REPLACE_EXISTING)
                    Files.move(temporaryFile, resourcePath, StandardCopyOption.ATOMIC_MOVE)
                    println("Downloaded $bytes bytes to ${resourcePath.toAbsolutePath()}")
                } finally {
                    Files.deleteIfExists(temporaryFile)
                }
            }
        }
    }

}

fun Reader.asCharSequence(bufferSize: Int = 1024): Sequence<Char> = sequence {
    val buffer = CharArray(bufferSize)
    var charsRead = read(buffer)
    while (charsRead != -1) {
        for (i in 0 until charsRead) {
            yield(buffer[i])
        }
        charsRead = read(buffer)
    }
}
