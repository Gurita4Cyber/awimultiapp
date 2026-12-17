package id.mangawi.awimultiapp

import android.app.Application
import android.os.Build
import android.webkit.WebView

/**
 * AwiMultiApp by Mang Awi AI.
 *
 * Fondasi sesi login terpisah per clone duplikat: clone duplikat berjalan
 * di proses terpisah (:clone2 .. :clone9, lihat AndroidManifest) dan
 * proses itu memanggil WebView.setDataDirectorySuffix() sebelum WebView
 * apa pun dibuat, sehingga tiap proses punya folder cookie/data sendiri.
 * Hasilnya "Facebook" dan "Facebook 2" bisa login akun yang berbeda.
 *
 * setDataDirectorySuffix + getProcessName butuh API 28+. Di Android lebih
 * lama kode ini tidak melakukan apa-apa dan clone dibuka di proses utama
 * (sesi bersama) — tanpa crash.
 */
class AwiMultiApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT < 28) return
        val slot = Application.getProcessName()
            .substringAfter(":clone", "").toIntOrNull()
        if (slot != null && slot in CloneStore.MIN_SLOT..CloneStore.MAX_SLOT) {
            try {
                WebView.setDataDirectorySuffix("clone$slot")
            } catch (e: Exception) {
                // Gagal mengatur suffix tidak boleh membuat aplikasi crash.
            }
        }
    }
}
