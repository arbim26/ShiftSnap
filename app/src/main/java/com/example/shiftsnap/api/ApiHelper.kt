package com.example.shiftsnap.api

import android.util.Log
import com.example.shiftsnap.model.AttendanceRecord
import com.example.shiftsnap.model.ReportHistory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ═══════════════════════════════════════════════════════════════════════════════
// ApiHelper.kt
// Modul: com.example.shiftsnap.api
//
// Kumpulan fungsi helper untuk memanggil ApiService dari Activity/Fragment
// tanpa boilerplate berulang.
//
// Cara penggunaan di Activity:
//
//   sendReportToBackend(
//       apiService = ApiClient.instance,
//       report     = reportHistory,
//       onSuccess  = { response -> showSnackbar("Terkirim: ${response.reportId}") },
//       onError    = { message  -> showSnackbar("Gagal: $message") }
//   )
// ═══════════════════════════════════════════════════════════════════════════════

private const val TAG = "ShiftSnap-API"

/**
 * Mengonversi [ReportHistory] (model in-memory) ke [MachineReportRequest] (DTO API).
 */
fun ReportHistory.toApiRequest(): MachineReportRequest =
    MachineReportRequest(
        operatorId    = operatorId,
        idPegawai     = operatorId,
        machineName   = namaMesin,
        namaMesin     = namaMesin,
        shift         = shift,
        machineStatus = statusMesin,
        statusMesin   = statusMesin,
        cekPelumas    = cekPelumas,
        cekSuhu       = cekSuhu,
        cekListrik    = cekListrik,
        cekBersih     = cekBersih,
        notes         = catatan,
        catatan       = catatan,
        hasPhoto      = fotoTerlampir,
        fotoUri       = fotoUri,
        reportedAt    = timestamp
    )

/**
 * Mengirim satu laporan ke backend menggunakan Coroutine.
 *
 * @param apiService  Instance [ApiService] dari [ApiClient].
 * @param report      Laporan yang akan dikirim.
 * @param scope       CoroutineScope pemanggil (defaultnya lifecycleScope Activity).
 * @param onSuccess   Callback sukses – dipanggil di Main thread dengan response body.
 * @param onError     Callback gagal  – dipanggil di Main thread dengan pesan error.
 */
fun sendReportToBackend(
    apiService: ApiService,
    report:     ReportHistory,
    scope:      CoroutineScope = CoroutineScope(Dispatchers.Main),
    onSuccess:  (MachineReportResponse) -> Unit = {},
    onError:    (String) -> Unit = {}
) {
    scope.launch {
        try {
            Log.d(TAG, "Mengirim laporan: ${report.namaMesin} – ${report.id}")

            // Jalankan network call di IO thread, hasilnya di-switch ke Main
            val response = withContext(Dispatchers.IO) {
                apiService.submitReport(report.toApiRequest())
            }

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.isSuccess) {
                    Log.i(TAG, "Laporan berhasil dikirim. Server ID: ${body.displayReportId}")
                    onSuccess(body)
                } else {
                    val msg = body?.message ?: "Respons server tidak valid"
                    Log.w(TAG, "Server menolak laporan: $msg")
                    onError(msg)
                }
            } else {
                val msg = "HTTP ${response.code()} – ${response.message()}"
                Log.e(TAG, "Gagal: $msg")
                onError(msg)
            }

        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Koneksi gagal"
            Log.e(TAG, "Exception saat mengirim laporan", e)
            onError(msg)
        }
    }
}

/**
 * Contoh penggunaan standalone (dapat dipanggil dari ViewModel atau Activity):
 *
 * ```kotlin
 * // Di dalam Activity, dengan lifecycleScope:
 * binding.btnKirimServer.setOnClickListener {
 *     sendReportToBackend(
 *         apiService = ApiClient.instance,
 *         report     = currentReport,
 *         scope      = lifecycleScope,
 *         onSuccess  = { resp ->
 *             Toast.makeText(this, "Berhasil! ID: ${resp.reportId}", Toast.LENGTH_SHORT).show()
 *         },
 *         onError    = { msg ->
 *             Toast.makeText(this, "Gagal: $msg", Toast.LENGTH_LONG).show()
 *         }
 *     )
 * }
 * ```
 */
@Suppress("unused", "KDocUnresolvedReference")
fun usageExample() { /* lihat komentar di atas */ }

/**
 * Mengirim satu record absensi ke backend menggunakan Coroutine.
 *
 * @param apiService  Instance [ApiService] dari [ApiClient].
 * @param record      Record absensi yang akan dikirim.
 * @param scope       CoroutineScope pemanggil (defaultnya lifecycleScope Activity).
 * @param onSuccess   Callback sukses – dipanggil di Main thread dengan response body.
 * @param onError     Callback gagal  – dipanggil di Main thread dengan pesan error.
 */
fun sendAttendanceToBackend(
    apiService: ApiService,
    record:     AttendanceRecord,
    scope:      CoroutineScope = CoroutineScope(Dispatchers.Main),
    onSuccess:  (AttendanceResponse) -> Unit = {},
    onError:    (String) -> Unit = {}
) {
    scope.launch {
        try {
            Log.d(TAG, "Mengirim absensi: ${record.tipe} – ${record.operatorId}")

            val request = AttendanceRequest(
                operatorId = record.operatorId,
                tipe       = record.tipe,
                latitude   = record.latitude,
                longitude  = record.longitude,
                shift      = record.shift
            )

            val response = withContext(Dispatchers.IO) {
                apiService.submitAttendance(request)
            }

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && (body.success == true || body.status.equals("success", ignoreCase = true) || body.status == "200")) {
                    Log.i(TAG, "Absensi berhasil dikirim. Server ID: ${body.attendanceId ?: body.id}")
                    onSuccess(body)
                } else {
                    val msg = body?.message ?: "Respons server tidak valid"
                    Log.w(TAG, "Server menolak absensi: $msg")
                    onError(msg)
                }
            } else {
                val msg = "HTTP ${response.code()} – ${response.message()}"
                Log.e(TAG, "Gagal: $msg")
                onError(msg)
            }

        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Koneksi gagal"
            Log.e(TAG, "Exception saat mengirim absensi", e)
            onError(msg)
        }
    }
}

/**
 * Mengambil riwayat laporan & absensi dari database backend API.
 */
fun fetchHistoryFromBackend(
    apiService: ApiService,
    operatorId: String,
    scope: CoroutineScope = CoroutineScope(Dispatchers.Main),
    onSuccess: (List<ReportHistory>, List<AttendanceRecord>) -> Unit = { _, _ -> },
    onError: (String) -> Unit = {}
) {
    scope.launch {
        try {
            Log.d(TAG, "Mengambil riwayat dari database backend untuk operator: $operatorId")

            val reportsResponse = withContext(Dispatchers.IO) {
                apiService.getReports(operatorId)
            }
            val attendanceResponse = withContext(Dispatchers.IO) {
                apiService.getAttendance(operatorId)
            }

            val reportsList = mutableListOf<ReportHistory>()
            if (reportsResponse.isSuccessful) {
                val body = reportsResponse.body()
                val items = body?.data ?: body?.reports ?: emptyList()
                reportsList.addAll(items.map { it.toReportHistory() })
            }

            val attendanceList = mutableListOf<AttendanceRecord>()
            if (attendanceResponse.isSuccessful) {
                val body = attendanceResponse.body()
                val items = body?.data ?: body?.attendance ?: emptyList()
                attendanceList.addAll(items.map { it.toAttendanceRecord() })
            }

            Log.i(TAG, "Berhasil mengambil riwayat dari DB API: ${reportsList.size} laporan, ${attendanceList.size} absensi")
            onSuccess(reportsList, attendanceList)
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Gagal mengambil data dari database API"
            Log.e(TAG, "Exception saat mengambil riwayat dari backend", e)
            onError(msg)
        }
    }
}
