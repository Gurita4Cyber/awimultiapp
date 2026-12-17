package id.mangawi.awimultiapp

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.FrameLayout
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.net.URI

/**
 * Layar utama AwiMultiApp by Mang Awi AI.
 *
 * Tab "Clone Saya": grid kartu clone web. Ketuk untuk membuka (tiap
 * duplikat punya ruang login sendiri), tekan lama untuk menghapus,
 * ubin "＋ Tambah" untuk menambah clone baru.
 *
 * Tab "Aplikasi Terpasang": daftar aplikasi di HP, ketuk untuk membuka,
 * plus catatan jujur soal dual-account aplikasi native (profil kerja /
 * fitur dual apps bawaan HP).
 */
class MainActivity : Activity() {

    private lateinit var content: FrameLayout
    private lateinit var tabClone: TextView
    private lateinit var tabApps: TextView
    private var showingApps = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = Ui.column(this).apply { setBackgroundColor(Ui.BG) }

        val header = Ui.column(this).apply {
            setPadding(Ui.dp(context, 18), Ui.dp(context, 18),
                Ui.dp(context, 18), Ui.dp(context, 6))
        }
        header.addView(Ui.title(this, "AwiMultiApp", 26f))
        header.addView(Ui.label(this,
            "Multi akun tanpa iklan • by Mang Awi AI", 13f))
        root.addView(header)

        val tabs = Ui.row(this).apply {
            setPadding(Ui.dp(context, 18), Ui.dp(context, 10),
                Ui.dp(context, 18), Ui.dp(context, 10))
        }
        tabClone = tabButton("Clone Saya") { showTab(apps = false) }
        tabApps = tabButton("Aplikasi Terpasang") { showTab(apps = true) }
        tabs.addView(tabClone)
        tabs.addView(tabApps)
        root.addView(tabs)

        content = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        root.addView(content)
        setContentView(root)
        showTab(apps = false)
    }

    override fun onResume() {
        super.onResume()
        // Segarkan grid setelah kembali dari layar tambah clone / clone.
        if (::content.isInitialized) showTab(showingApps)
    }

    private fun tabButton(text: String, onClick: () -> Unit): TextView =
        TextView(this).apply {
            this.text = text
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(Ui.dp(context, 16), Ui.dp(context, 10),
                Ui.dp(context, 16), Ui.dp(context, 10))
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.marginEnd = Ui.dp(context, 10)
            layoutParams = lp
            setOnClickListener { onClick() }
        }

    private fun paintTabs() {
        tabClone.background = Ui.rounded(
            if (showingApps) Ui.SURFACE else Ui.ACCENT, 12, this)
        tabClone.setTextColor(if (showingApps) Ui.MUTED else Color.WHITE)
        tabApps.background = Ui.rounded(
            if (showingApps) Ui.ACCENT else Ui.SURFACE, 12, this)
        tabApps.setTextColor(if (showingApps) Color.WHITE else Ui.MUTED)
    }

    private fun showTab(apps: Boolean) {
        showingApps = apps
        paintTabs()
        content.removeAllViews()
        content.addView(if (apps) buildAppsView() else buildCloneView())
    }

    // ---------- Tab Clone Saya ----------

    private fun buildCloneView(): View {
        val cards = CloneStore.load(this)
        val wrap = Ui.column(this)

        if (cards.isEmpty()) {
            wrap.addView(Ui.label(this,
                "Belum ada clone.\nKetuk ubin ＋ Tambah untuk membuat clone " +
                "pertama — misalnya Facebook, lalu tambahkan lagi untuk " +
                "akun kedua dengan login terpisah.",
                14f).apply {
                gravity = Gravity.CENTER
                setPadding(Ui.dp(context, 28), Ui.dp(context, 36),
                    Ui.dp(context, 28), Ui.dp(context, 8))
            })
        }

        val grid = GridView(this).apply {
            numColumns = 3
            horizontalSpacing = Ui.dp(context, 12)
            verticalSpacing = Ui.dp(context, 12)
            setPadding(Ui.dp(context, 18), Ui.dp(context, 8),
                Ui.dp(context, 18), Ui.dp(context, 18))
            clipToPadding = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        // Item terakhir selalu ubin "Tambah".
        val items: List<CloneCard?> = cards + listOf(null)
        grid.adapter = object : BaseAdapter() {
            override fun getCount() = items.size
            override fun getItem(position: Int) = items[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?,
                                 parent: ViewGroup?): View {
                val card = items[position]
                return if (card == null) addTile() else cloneTile(card)
            }
        }
        grid.setOnItemClickListener { _, _, position, _ ->
            val card = items[position]
            if (card == null) {
                startActivity(Intent(this, AddCloneActivity::class.java))
            } else {
                openClone(card)
            }
        }
        grid.setOnItemLongClickListener { _, _, position, _ ->
            val card = items[position] ?: return@setOnItemLongClickListener true
            AlertDialog.Builder(this)
                .setTitle("Hapus clone \"${card.name}\"?")
                .setMessage("Kartu clone ini dihapus dan sesi login di " +
                    "ruang clone ini dibersihkan. Akun aslinya tidak terpengaruh.")
                .setPositiveButton("Hapus") { _, _ ->
                    CloneStore.remove(this, card)
                    Toast.makeText(this, "Clone \"${card.name}\" dihapus",
                        Toast.LENGTH_SHORT).show()
                    showTab(apps = false)
                }
                .setNegativeButton("Batal", null)
                .show()
            true
        }
        wrap.addView(grid)
        wrap.addView(Ui.label(this,
            "Tekan lama kartu untuk menghapus • maksimal 8 clone duplikat " +
            "dengan login terpisah (Android 9+)",
            11f).apply {
            gravity = Gravity.CENTER
            setPadding(Ui.dp(context, 18), 0, Ui.dp(context, 18),
                Ui.dp(context, 12))
        })
        return wrap
    }

    private fun cloneTile(card: CloneCard): View {
        val tile = Ui.column(this).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            background = Ui.rounded(Ui.SURFACE, 16, context)
            setPadding(Ui.dp(context, 8), Ui.dp(context, 16),
                Ui.dp(context, 8), Ui.dp(context, 14))
        }
        val badge = TextView(this).apply {
            text = card.name.take(1).uppercase()
            textSize = 24f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = Ui.rounded(card.color, 16, context)
            layoutParams = LinearLayout.LayoutParams(
                Ui.dp(context, 56), Ui.dp(context, 56))
        }
        val name = Ui.label(this, card.name, 14f, Ui.TEXT).apply {
            gravity = Gravity.CENTER
            maxLines = 2
            setPadding(0, Ui.dp(context, 10), 0, 0)
        }
        val host = try { URI(card.url).host ?: card.url }
                   catch (e: Exception) { card.url }
        val sub = Ui.label(this,
            if (card.slot > 0) "$host • ruang ${card.slot - 1}" else host,
            10f).apply {
            gravity = Gravity.CENTER
            maxLines = 1
        }
        tile.addView(badge); tile.addView(name); tile.addView(sub)
        return tile
    }

    private fun addTile(): View {
        val tile = Ui.column(this).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            background = Ui.rounded(Ui.SURFACE2, 16, context)
            setPadding(Ui.dp(context, 8), Ui.dp(context, 16),
                Ui.dp(context, 8), Ui.dp(context, 14))
        }
        val badge = TextView(this).apply {
            text = "＋"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = Ui.rounded(Ui.ACCENT, 16, context)
            layoutParams = LinearLayout.LayoutParams(
                Ui.dp(context, 56), Ui.dp(context, 56))
        }
        val name = Ui.label(this, "Tambah", 14f, Ui.TEXT).apply {
            gravity = Gravity.CENTER
            setPadding(0, Ui.dp(context, 10), 0, 0)
        }
        val sub = Ui.label(this, "clone baru", 10f).apply {
            gravity = Gravity.CENTER
        }
        tile.addView(badge); tile.addView(name); tile.addView(sub)
        return tile
    }

    private fun openClone(card: CloneCard) {
        val intent = Intent(this, CloneStore.activityClassFor(card.slot)).apply {
            putExtra(WebCloneActivity.EXTRA_NAME, card.name)
            putExtra(WebCloneActivity.EXTRA_URL, card.url)
            putExtra(WebCloneActivity.EXTRA_COLOR, card.color)
        }
        startActivity(intent)
    }

    // ---------- Tab Aplikasi Terpasang ----------

    private data class InstalledApp(val label: String, val pkg: String)

    private fun buildAppsView(): View {
        val wrap = Ui.column(this)

        val note = Ui.label(this,
            "Ketuk aplikasi untuk membukanya.\n\n" +
            "Catatan jujur: AwiMultiApp meng-clone aplikasi versi web " +
            "dengan ruang login terpisah. Untuk dua akun di aplikasi " +
            "native (mis. dua WhatsApp), cara resmi dan paling stabil " +
            "adalah fitur bawaan HP:\n" +
            "• Xiaomi/Redmi: Pengaturan → Aplikasi → Aplikasi ganda\n" +
            "• Samsung: Pengaturan → Fitur lanjutan → Dual Messenger\n" +
            "• Oppo/Realme/Vivo: Pengaturan → Clone Apps / App Cloner\n" +
            "• HP lain: Profil kerja (Work Profile) lewat aplikasi " +
            "seperti Shelter dari Play Store, lalu pasang aplikasi " +
            "kedua di profil kerja itu.",
            13f).apply {
            background = Ui.rounded(Ui.SURFACE, 14, context)
            setPadding(Ui.dp(context, 14), Ui.dp(context, 12),
                Ui.dp(context, 14), Ui.dp(context, 12))
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.setMargins(Ui.dp(context, 18), Ui.dp(context, 4),
                Ui.dp(context, 18), Ui.dp(context, 12))
            layoutParams = lp
        }
        wrap.addView(note)

        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(intent, 0)
            .map { InstalledApp(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
            .distinctBy { it.pkg }
            .filter { it.pkg != packageName }
            .sortedBy { it.label.lowercase() }

        val list = ListView(this).apply {
            divider = null
            setPadding(Ui.dp(context, 18), 0, Ui.dp(context, 18), Ui.dp(context, 18))
            clipToPadding = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        list.adapter = object : BaseAdapter() {
            override fun getCount() = apps.size
            override fun getItem(position: Int) = apps[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?,
                                 parent: ViewGroup?): View {
                val app = apps[position]
                val row = Ui.row(this@MainActivity).apply {
                    background = Ui.rounded(Ui.SURFACE, 14, context)
                    setPadding(Ui.dp(context, 12), Ui.dp(context, 10),
                        Ui.dp(context, 12), Ui.dp(context, 10))
                    val lp = android.widget.AbsListView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT)
                    layoutParams = lp
                }
                val icon = ImageView(this@MainActivity).apply {
                    try { setImageDrawable(pm.getApplicationIcon(app.pkg)) }
                    catch (e: Exception) { /* ikon bawaan */ }
                    layoutParams = LinearLayout.LayoutParams(
                        Ui.dp(context, 40), Ui.dp(context, 40))
                }
                val texts = Ui.column(this@MainActivity).apply {
                    setPadding(Ui.dp(context, 12), 0, 0, 0)
                }
                texts.addView(Ui.label(this@MainActivity, app.label, 15f, Ui.TEXT))
                texts.addView(Ui.label(this@MainActivity, app.pkg, 11f))
                row.addView(icon)
                row.addView(texts)
                // Jarak antar baris lewat pembungkus.
                val outer = LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(0, 0, 0, Ui.dp(context, 8))
                    addView(row)
                }
                return outer
            }
        }
        list.setOnItemClickListener { _, _, position, _ ->
            val app = apps[position]
            val launch = pm.getLaunchIntentForPackage(app.pkg)
            if (launch != null) {
                startActivity(launch)
            } else {
                Toast.makeText(this, "Aplikasi tidak bisa dibuka dari sini",
                    Toast.LENGTH_SHORT).show()
            }
        }
        wrap.addView(list)
        return wrap
    }
}
