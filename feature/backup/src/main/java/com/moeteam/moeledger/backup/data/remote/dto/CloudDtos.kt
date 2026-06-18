package com.moeteam.moeledger.backup.data.remote.dto

import kotlinx.serialization.Serializable

// ==========================================
// GitHub DTOs
// ==========================================

@Serializable
data class GitHubTokenResponse(
    val access_token: String,
    val token_type: String = "bearer",
    val scope: String = ""
)

@Serializable
data class GitHubUserResponse(
    val id: Long,
    val login: String,
    val name: String? = null,
    val avatar_url: String? = null,
    val email: String? = null,
    val bio: String? = null
)

@Serializable
data class GitHubRepoResponse(
    val id: Long,
    val name: String,
    val full_name: String,
    val description: String? = null,
    val private: Boolean = false,
    val default_branch: String = "main",
    val created_at: String,
    val updated_at: String,
    val size: Long = 0,
    val html_url: String? = null
)

@Serializable
data class GitHubFileResponse(
    val name: String,
    val path: String,
    val sha: String,
    val size: Long,
    val url: String,
    val html_url: String? = null,
    val download_url: String? = null,
    val content: String? = null,
    val encoding: String? = null
)

@Serializable
data class GitHubCommitResponse(
    val sha: String,
    val commit: GitHubCommit,
    val html_url: String? = null
)

@Serializable
data class GitHubCommit(
    val message: String,
    val author: GitHubAuthor,
    val committer: GitHubAuthor
)

@Serializable
data class GitHubAuthor(
    val name: String,
    val email: String,
    val date: String
)

@Serializable
data class GitHubBranchResponse(
    val name: String,
    val commit: GitHubBranchCommit
)

@Serializable
data class GitHubBranchCommit(
    val sha: String,
    val url: String
)

// ==========================================
// Gitee DTOs
// ==========================================

@Serializable
data class GiteeTokenResponse(
    val access_token: String,
    val token_type: String = "bearer",
    val expires_in: Long = 86400,
    val refresh_token: String? = null,
    val scope: String = ""
)

@Serializable
data class GiteeUserResponse(
    val id: Long,
    val login: String,
    val name: String? = null,
    val avatar_url: String? = null,
    val email: String? = null,
    val bio: String? = null
)

@Serializable
data class GiteeRepoResponse(
    val id: Long,
    val name: String,
    val full_name: String,
    val description: String? = null,
    val private: Boolean = false,
    val default_branch: String = "master",
    val created_at: String,
    val updated_at: String,
    val size: Long = 0,
    val html_url: String? = null
)

@Serializable
data class GiteeFileResponse(
    val name: String,
    val path: String,
    val sha: String,
    val size: Long,
    val url: String,
    val html_url: String? = null,
    val download_url: String? = null,
    val content: String? = null,
    val encoding: String? = null
)

@Serializable
data class GiteeCommitResponse(
    val sha: String,
    val commit: GiteeCommit,
    val html_url: String? = null
)

@Serializable
data class GiteeCommit(
    val message: String,
    val author: GiteeAuthor,
    val committer: GiteeAuthor
)

@Serializable
data class GiteeAuthor(
    val name: String,
    val email: String,
    val date: String
)

@Serializable
data class GiteeBranchResponse(
    val name: String,
    val commit: GiteeBranchCommit
)

@Serializable
data class GiteeBranchCommit(
    val sha: String,
    val url: String
)

// ==========================================
// 请求 DTOs
// ==========================================

@Serializable
data class CreateRepoRequest(
    val name: String,
    val description: String? = null,
    val `private`: Boolean = false,
    val auto_init: Boolean = true,
    val gitignore_template: String? = null
)

@Serializable
data class CreateFileRequest(
    val message: String,
    val content: String, // Base64 encoded
    val branch: String = "main",
    val committer: Committer? = null
)

@Serializable
data class UpdateFileRequest(
    val message: String,
    val content: String, // Base64 encoded
    val sha: String,
    val branch: String = "main",
    val committer: Committer? = null
)

@Serializable
data class DeleteFileRequest(
    val message: String,
    val sha: String,
    val branch: String = "main",
    val committer: Committer? = null
)

@Serializable
data class Committer(
    val name: String,
    val email: String
)
