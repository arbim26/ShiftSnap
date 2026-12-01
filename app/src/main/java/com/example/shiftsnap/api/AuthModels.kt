package com.example.shiftsnap.api

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("Id_Pegawai") val idPegawai: String,
    @SerializedName("password")   val password: String
)

data class LoginResponse(
    @SerializedName("status")       val status: String,
    @SerializedName("message")      val message: String,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type")   val tokenType: String,
    @SerializedName("expires_in")   val expiresIn: Int,
    @SerializedName("pegawai")      val pegawai: PegawaiData
)

data class PegawaiData(
    @SerializedName("Id_Pegawai")   val idPegawai: String,
    @SerializedName("Nama_Pegawai") val namaPegawai: String,
    @SerializedName("Jabatan")      val jabatan: String
)

data class MeResponse(
    @SerializedName("status")  val status: String,
    @SerializedName("pegawai") val pegawai: PegawaiData
)

data class BaseResponse(
    @SerializedName("status")  val status: String,
    @SerializedName("message") val message: String
)