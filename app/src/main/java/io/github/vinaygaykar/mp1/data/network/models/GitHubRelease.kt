package io.github.vinaygaykar.mp1.data.network.models

import com.google.gson.annotations.SerializedName

data class GitHubRelease(
    @SerializedName("tag_name")
    val tagName: String,
    @SerializedName("html_url")
    val htmlUrl: String,
    @SerializedName("body")
    val body: String? = null
)
