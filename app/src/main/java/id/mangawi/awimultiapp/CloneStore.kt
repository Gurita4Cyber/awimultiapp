package id.mangawi.awimultiapp

import android.content.Context
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Satu kartu clone: nama, alamat web, warna aksen, dan slot prosesnya. */
data class CloneCard(
    val id: String,
    val name: String,
    val url: String,
    val color: Int,
    val slot: Int // 0 = proses utama, 2..9 = proses terisolasi
)

/** Pilihan siap pakai di layar "Tambah Clone". */
data class Preset(val name: String, val url: String, val color: Int)

object Catalog {
    val presets = listOf(
        Preset("Facebook", "https://m.facebook.com/", 0xFF1877F2.toInt()),
        Preset("Instagram", "https://www.instagram.com/", 0xFFE1306C.toInt()),
        Preset("TikTok", "https://www.tiktok.com/", 0xFF25F4EE.toInt()),
        Preset("WhatsApp Web", "https://web.whatsapp.com/", 0xFF25D366.toInt()),
        Preset("Gmail", "https://mail.google.com/", 0xFFEA4335.toInt()),
        Preset("X / Twitter", "https://x.com/", 0xFF1D9BF0.toInt()),
        Preset("Telegram Web", "https://web.telegram.org/", 0xFF229ED9.toInt()),
        Preset("YouTube", "https://m.youtube.com/", 0xFFFF0000.toInt()),
        Preset("Tokopedia", "https://www.tokopedia.com/", 0xFF03AC0E.toInt()),
        Preset("Shopee", "https://shopee.co.id/", 0xFFEE4D2D.toInt())
    )
}

/**
 * Penyimpanan kartu clone + pembagian slot proses terisolasi.
 *
 * Aturan main:
 * - Clone pertama untuk sebuah alamat web berjalan di proses utama.
 * - Clone berikutnya untuk alamat yang sama (duplikat) mendapat slot
 *   terisolasi (:clone2..:clone9, maksimal 8) supaya login-nya terpisah.
 * - Kalau slot habis atau Android di bawah API 28, duplikat dibuka di
 *   proses utama (sesi bersama) — tetap jalan, tidak crash.
 * - Menghapus kartu membebaskan slotnya dan membersihkan data WebView
 *   slot itu (best-effort) agar sesi lama tidak diwarisi kartu baru.
 * Semua penulisan hanya dari proses utama.
 */
object CloneStore {
    const val MIN_SLOT = 2
    const val MAX_SLOT = 9
    private const val PREFS = "awimultiapp_clones"
    private const val KEY = "cards_json"

    fun supportsIsolation(): Boolean = Build.VERSION.SDK_INT >= 28

    fun load(context: Context): MutableList<CloneCard> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return mutableListOf()
        val out = mutableListOf<CloneCard>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(
                    CloneCard(
                        o.getString("id"), o.getString("name"),
                        o.getString("url"), o.getInt("color"), o.getInt("slot")
                    )
                )
            }
        } catch (e: Exception) {
            // Data rusak: mulai dari kosong daripada crash.
        }
        return out
    }

    private fun save(context: Context, cards: List<CloneCard>) {
        val arr = JSONArray()
        for (c in cards) {
            arr.put(
                JSONObject()
                    .put("id", c.id).put("name", c.name).put("url", c.url)
                    .put("color", c.color).put("slot", c.slot)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, arr.toString()).commit()
    }

    /**
     * Tambah clone baru. Nama otomatis diberi nomor kalau sudah ada kartu
     * dengan nama dasar yang sama ("Facebook", "Facebook 2", ...).
     * Mengembalikan kartu yang dibuat.
     */
    fun add(context: Context, baseName: String, url: String, color: Int): CloneCard {
        val cards = load(context)
        val sameUrl = cards.count { it.url == url }
        val sameName = cards.count {
            it.name == baseName || it.name.startsWith("$baseName ")
        }
        val name = if (sameName == 0) baseName else "$baseName ${sameName + 1}"
        var slot = 0
        if (sameUrl > 0 && supportsIsolation()) {
            val used = cards.map { it.slot }.toSet()
            for (s in MIN_SLOT..MAX_SLOT) {
                if (s !in used) { slot = s; break }
            }
            if (slot > 0) wipeSlotData(context, slot)
        }
        val card = CloneCard(
            id = System.currentTimeMillis().toString() + "_" + cards.size,
            name = name, url = url, color = color, slot = slot
        )
        cards.add(card)
        save(context, cards)
        return card
    }

    fun remove(context: Context, card: CloneCard) {
        val cards = load(context)
        cards.removeAll { it.id == card.id }
        save(context, cards)
        if (card.slot in MIN_SLOT..MAX_SLOT) wipeSlotData(context, card.slot)
    }

    fun activityClassFor(slot: Int): Class<out WebCloneActivity> = when (slot) {
        2 -> WebCloneActivity2::class.java
        3 -> WebCloneActivity3::class.java
        4 -> WebCloneActivity4::class.java
        5 -> WebCloneActivity5::class.java
        6 -> WebCloneActivity6::class.java
        7 -> WebCloneActivity7::class.java
        8 -> WebCloneActivity8::class.java
        9 -> WebCloneActivity9::class.java
        else -> WebCloneActivity::class.java
    }

    private fun wipeSlotData(context: Context, slot: Int) {
        try { File(context.dataDir, "app_webview_clone$slot").deleteRecursively() }
        catch (e: Exception) { /* best-effort */ }
        try { File(context.cacheDir, "app_webview_clone$slot").deleteRecursively() }
        catch (e: Exception) { /* best-effort */ }
    }
}
