package com.example.shiftsnap.api

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("Id_Pegawai") val idPegawai: String,
    @SerializedName("password")   val password:  String
)

data class LoginResponse(
    @SerializedName("status")        val status:      String,
    @SerializedName("message")       val message:     String?,
    @SerializedName("access_token")  val accessToken: String?,
    @SerializedName("token_type")    val tokenType:   String?,
    @SerializedName("expires_in")    val expiresIn:   Long?,
    @SerializedName("pegawai")       val pegawai:     PegawaiDto?
)

data class RefreshResponse(
    @SerializedName("status")        val status:      String,
    @SerializedName("access_token")  val accessToken: String?,
    @SerializedName("token_type")    val tokenType:   String?,
    @SerializedName("expires_in")    val expiresIn:   Long?,
    @SerializedName("message")       val message:     String?
)

data class MeResponse(
    @SerializedName("status")  val status:  String,
    @SerializedName("pegawai") val pegawai: PegawaiDto?
)

data class MessageResponse(
    @SerializedName("status")  val status:  String,
    @SerializedName("message") val message: String?
)

data class PegawaiDto(
    @SerializedName("Id_Pegawai")   val idPegawai:   String,
    @SerializedName("Nama_Pegawai") val namaPegawai: String,
    @SerializedName("Jabatan")      val jabatan:     String
)

data class AbsensiDto(
    @SerializedName("id")          val id:          Long,
    @SerializedName("Id_Pegawai")  val idPegawai:   String,
    @SerializedName("tipe")        val tipe:        String,
    @SerializedName("waktu")       val waktu:       String?,
    @SerializedName("foto_url")    val fotoUrl:     String?,
    @SerializedName("latitude")    val latitude:    Double,
    @SerializedName("longitude")   val longitude:   Double,
    @SerializedName("keterangan")  val keterangan:  String?,
    @SerializedName("created_at")  val createdAt:   String?
)

data class AbsensiListResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data")   val data:   AbsensiPage?
)

data class AbsensiPage(
    @SerializedName("data")          val items:       List<AbsensiDto>,
    @SerializedName("current_page")  val currentPage: Int,
    @SerializedName("last_page")     val lastPage:    Int,
    @SerializedName("total")         val total:       Int
)

data class AbsensiItemResponse(
    @SerializedName("status")  val status:  String,
    @SerializedName("message") val message: String?,
    @SerializedName("data")    val data:    AbsensiDto?
)
