package io.github.vinaygaykar.mp1.data.network

import io.github.vinaygaykar.mp1.data.network.models.GitHubRelease
import retrofit2.http.GET
import retrofit2.http.Path

interface GitHubReleaseService {

    @GET("repos/{owner}/{repo}/releases/latest")
    suspend fun getLatestRelease(
        @Path("owner") owner: String = "vinaygaykar",
        @Path("repo") repo: String = "mp1"
    ): GitHubRelease
}
