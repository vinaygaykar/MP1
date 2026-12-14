package io.github.vinaygaykar.mp1.utils

object VersionUtils {

    /**
     * Compares installed [currentVersion] (e.g. "1.0.0") with GitHub's [latestTag] (e.g. "v1.1.0").
     * Returns true ONLY if [latestTag] is higher/newer than [currentVersion].
     */
    fun isUpdateAvailable(currentVersion: String, latestTag: String): Boolean {
        val cleanCurrent = currentVersion.trimStart('v', 'V').split("-").firstOrNull()?.trim() ?: ""
        val cleanLatest = latestTag.trimStart('v', 'V').split("-").firstOrNull()?.trim() ?: ""

        val currentParts = cleanCurrent.split(".").mapNotNull { it.toIntOrNull() }
        val latestParts = cleanLatest.split(".").mapNotNull { it.toIntOrNull() }

        if (currentParts.isEmpty() || latestParts.isEmpty()) return false

        val maxLength = maxOf(currentParts.size, latestParts.size)

        for (i in 0 until maxLength) {
            val currentPart = currentParts.getOrElse(i) { 0 }
            val latestPart = latestParts.getOrElse(i) { 0 }

            if (latestPart > currentPart) return true
            if (latestPart < currentPart) return false
        }

        return false
    }
}
