package cl.duocuc.cimuc.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CimApi {
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): UserDto

    @POST("api/auth/recovery/request")
    suspend fun requestPasswordRecovery(@Body request: PasswordRecoveryRequestDto): PasswordRecoveryResponseDto

    @POST("api/auth/recovery/confirm")
    suspend fun confirmPasswordRecovery(@Body request: PasswordRecoveryConfirmDto)

    @GET("api/auth/me")
    suspend fun getProfile(@Header("Authorization") authorization: String): UserDto

    @PATCH("api/auth/me")
    suspend fun updateProfile(
        @Header("Authorization") authorization: String,
        @Body request: UpdateProfileRequestDto
    ): UserDto

    @PATCH("api/auth/me/password")
    suspend fun updatePassword(
        @Header("Authorization") authorization: String,
        @Body request: UpdatePasswordRequestDto
    )

    @GET("api/projects")
    suspend fun getProjects(
        @Query("query") query: String? = null,
        @Query("areaId") areaId: Int? = null,
        @Query("year") year: Int? = null
    ): List<ProjectDto>

    @GET("api/projects/{id}")
    suspend fun getProject(@Path("id") id: Int): ProjectDto

    @POST("api/contact-requests")
    suspend fun createContactRequest(
        @Header("Authorization") authorization: String,
        @Body request: SaveContactRequestDto
    ): ContactRequestDto

    @GET("api/contact-requests")
    suspend fun getContactRequests(
        @Header("Authorization") authorization: String
    ): List<ContactRequestDto>

    @GET("api/contact-requests/{id}")
    suspend fun getContactRequest(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): ContactRequestDto

    @PUT("api/contact-requests/{id}")
    suspend fun updateContactRequest(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long,
        @Body request: SaveContactRequestDto
    ): ContactRequestDto

    @DELETE("api/contact-requests/{id}")
    suspend fun deleteContactRequest(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    )
}

interface CrossrefApi {
    @GET("works")
    suspend fun searchWorks(
        @Query("query.bibliographic") query: String,
        @Query("rows") rows: Int = 10,
        @Query("select") fields: String = "DOI,title,author,published,issued,URL"
    ): CrossrefEnvelope
}
