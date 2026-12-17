package id.mangawi.awimultiapp

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

/** Palet + helper UI programatik (tanpa library eksternal). */
object Ui {
    val BG = Color.parseColor("#12141A")
    val SURFACE = Color.parseColor("#1D2029")
    val SURFACE2 = Color.parseColor("#262A36")
    val TEXT = Color.parseColor("#F2F3F5")
    val MUTED = Color.parseColor("#9AA0AE")
    val ACCENT = Color.parseColor("#E53935")

    fun dp(context: Context, v: Int): Int =
        (v * context.resources.displayMetrics.density).toInt()

    fun rounded(color: Int, radiusDp: Int, context: Context): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(context, radiusDp).toFloat()
        }

    fun title(context: Context, text: String, sizeSp: Float = 22f): TextView =
        TextView(context).apply {
            this.text = text
            textSize = sizeSp
            setTextColor(TEXT)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }

    fun label(context: Context, text: String, sizeSp: Float = 14f,
              color: Int = MUTED): TextView =
        TextView(context).apply {
            this.text = text
            textSize = sizeSp
            setTextColor(color)
        }

    fun column(context: Context): LinearLayout =
        LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

    fun row(context: Context): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
}
