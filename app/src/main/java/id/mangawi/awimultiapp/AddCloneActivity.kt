package id.mangawi.awimultiapp

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Layar "Tambah Clone": pilihan siap pakai (Facebook, Instagram, dll)
 * plus formulir custom nama + alamat web. Aplikasi yang sama boleh
 * ditambah berkali-kali; duplikat otomatis dapat ruang login terpisah.
 */
class AddCloneActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = Ui.column(this).apply {
            setBackgroundColor(Ui.BG)
            setPadding(Ui.dp(context, 18), Ui.dp(context, 18),
                Ui.dp(context, 18), Ui.dp(context, 18))
        }
        root.addView(Ui.title(this, "Tambah Clone"))
        root.addView(Ui.label(this,
            "Pilih aplikasi, atau buat clone custom. Aplikasi yang sama " +
            "boleh ditambah lagi — clone berikutnya bisa login akun berbeda.",
            13f).apply { setPadding(0, Ui.dp(context, 6), 0, Ui.dp(context, 14)) })

        for (preset in Catalog.presets) {
            root.addView(presetRow(preset))
        }

        root.addView(Ui.title(this, "Clone Custom", 17f).apply {
            setPadding(0, Ui.dp(context, 20), 0, Ui.dp(context, 8))
        })
        val nameInput = input("Nama clone (mis. Toko Saya)")
        val urlInput = input("Alamat web (mis. https://contoh.com)")
        root.addView(nameInput)
        root.addView(urlInput)
        val addButton = TextView(this).apply {
            text = "＋ Tambah Clone Custom"
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            background = Ui.rounded(Ui.ACCENT, 12, context)
            setPadding(0, Ui.dp(context, 14), 0, Ui.dp(context, 14))
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.topMargin = Ui.dp(context, 12)
            layoutParams = lp
            setOnClickListener {
                val name = nameInput.text.toString().trim()
                var url = urlInput.text.toString().trim()
                if (name.isEmpty() || url.isEmpty()) {
                    Toast.makeText(this@AddCloneActivity,
                        "Nama dan alamat web wajib diisi", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "https://$url"
                }
                val card = CloneStore.add(this@AddCloneActivity, name, url, Ui.ACCENT)
                Toast.makeText(this@AddCloneActivity,
                    "Clone \"${card.name}\" ditambahkan", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        root.addView(addButton)

        setContentView(ScrollView(this).apply {
            setBackgroundColor(Ui.BG)
            addView(root)
        })
    }

    private fun presetRow(preset: Preset): LinearLayout {
        val row = Ui.row(this).apply {
            background = Ui.rounded(Ui.SURFACE, 14, context)
            setPadding(Ui.dp(context, 14), Ui.dp(context, 12),
                Ui.dp(context, 14), Ui.dp(context, 12))
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = Ui.dp(context, 10)
            layoutParams = lp
            isClickable = true
            setOnClickListener {
                val card = CloneStore.add(
                    this@AddCloneActivity, preset.name, preset.url, preset.color)
                Toast.makeText(this@AddCloneActivity,
                    "Clone \"${card.name}\" ditambahkan", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        val badge = TextView(this).apply {
            text = preset.name.take(1)
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            background = Ui.rounded(preset.color, 12, context)
            layoutParams = LinearLayout.LayoutParams(
                Ui.dp(context, 44), Ui.dp(context, 44))
        }
        val texts = Ui.column(this).apply {
            setPadding(Ui.dp(context, 12), 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        texts.addView(Ui.label(this, preset.name, 16f, Ui.TEXT))
        texts.addView(Ui.label(this, preset.url, 12f))
        row.addView(badge)
        row.addView(texts)
        row.addView(Ui.label(this, "＋", 20f, Ui.ACCENT))
        return row
    }

    private fun input(hint: String): EditText =
        EditText(this).apply {
            this.hint = hint
            setHintTextColor(Ui.MUTED)
            setTextColor(Ui.TEXT)
            textSize = 15f
            background = Ui.rounded(Ui.SURFACE, 12, context)
            setPadding(Ui.dp(context, 14), Ui.dp(context, 12),
                Ui.dp(context, 14), Ui.dp(context, 12))
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = Ui.dp(context, 10)
            layoutParams = lp
        }
}
