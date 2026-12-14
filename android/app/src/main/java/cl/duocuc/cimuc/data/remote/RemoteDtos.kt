package cl.duocuc.cimuc.data.remote

import com.google.gson.annotations.SerializedName

data class RegisterRequestDto(val name: String, val email: String, val password: String)

data class UserDto(
    val id: Long,
    val name: String,
    val email: String,
    val createdAt: String? = null
)

data class UpdateProfileRequestDto(val name: String, val email: String)

data class UpdatePasswordRequestDto(val currentPassword: String, val newPassword: String)

data class PasswordRecoveryRequestDto(val email: String)

data class PasswordRecoveryConfirmDto(val email: String, val code: String, val newPassword: String)

data class PasswordRecoveryResponseDto(val message: String, val demoCode: String?)

data class ProjectDto(
    val id: Int,
    val title: String,
    val description: String,
    val year: Int,
    val status: String,
    val areaId: Int,
    val areaName: String
)

data class SaveContactRequestDto(
    val projectId: Long,
    val contactName: String,
    val contactEmail: String,
    val organization: String,
    val reason: String,
    val message: String
)

data class ContactRequestDto(
    val id: Long,
    val projectId: Long,
    val projectTitle: String,
    val contactName: String,
    val contactEmail: String,
    val organization: String?,
    val reason: String?,
    val message: String,
    val createdAt: String,
    val updatedAt: String
)

data class CrossrefEnvelope(val message: CrossrefMessage? = null)

data class CrossrefMessage(val items: List<CrossrefWork>? = null)

data class CrossrefWork(
    val title: List<String>? = null,
    @SerializedName("DOI") val doi: String? = null,
    val author: List<CrossrefAuthor>? = null,
    val published: CrossrefDate? = null,
    val issued: CrossrefDate? = null,
    @SerializedName("URL") val url: String? = null
)

data class CrossrefAuthor(val given: String? = null, val family: String? = null)

data class CrossrefDate(@SerializedName("date-parts") val dateParts: List<List<Int>>? = null)

data class ExternalPublication(
    val title: String,
    val authors: String,
    val year: Int?,
    val doi: String?,
    val url: String?
)

fun CrossrefWork.toExternalPublication(): ExternalPublication? {
    val titleText = title?.firstOrNull()?.trim()?.takeIf(String::isNotEmpty) ?: return null
    val date = published?.dateParts?.firstOrNull() ?: issued?.dateParts?.firstOrNull()
    val authorText = author.orEmpty().mapNotNull { item ->
        listOfNotNull(item.given?.takeIf(String::isNotBlank), item.family?.takeIf(String::isNotBlank))
            .joinToString(" ").takeIf(String::isNotBlank)
    }.joinToString(", ")
    return ExternalPublication(
        title = titleText,
        authors = authorText,
        year = date?.firstOrNull(),
        doi = doi,
        url = url
    )
}
