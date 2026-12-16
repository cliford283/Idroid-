package com.cliford.idroid

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val white = Color.WHITE
    private val muted = Color.rgb(224, 226, 238)
    private lateinit var root: FrameLayout
    private var controlVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.rgb(12, 16, 35)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        buildHome()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Float) =
        GradientDrawable().apply { setColor(color); cornerRadius = radius }

    private fun label(value: String, size: Float, color: Int = white, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private data class AppItem(val label: String, val icon: android.graphics.drawable.Drawable, val intent: Intent)

    @Suppress("DEPRECATION")
    private fun loadApps(): List<AppItem> {
        val query = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(query, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
            .map {
                AppItem(
                    it.loadLabel(packageManager).toString(),
                    it.loadIcon(packageManager),
                    Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                        .setClassName(it.activityInfo.packageName, it.activityInfo.name)
                )
            }
    }

    private fun buildHome() {
        root = FrameLayout(this)
        root.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.rgb(43, 66, 112), Color.rgb(17, 25, 54), Color.rgb(8, 12, 28))
        )
        val home = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(48), dp(22), dp(18))
        }
        root.addView(home, FrameLayout.LayoutParams(-1, -1))

        val status = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        status.addView(label(SimpleDateFormat("h:mm", Locale.getDefault()).format(Date()), 15f, white, true),
            LinearLayout.LayoutParams(0, dp(30), 1f))
        status.addView(label("●  ▮▮▮  ▰", 12f))
        home.addView(status)

        val date = label(SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()), 15f, muted)
        date.gravity = Gravity.START or Gravity.CENTER_VERTICAL
        date.setPadding(0, dp(22), 0, dp(2))
        home.addView(date)

        val heading = label("Welcome to Idroid", 27f, white, true)
        heading.gravity = Gravity.START or Gravity.CENTER_VERTICAL
        home.addView(heading)

        val search = label("⌕     Search apps", 16f, muted)
        search.background = rounded(0x44FFFFFF, dp(28).toFloat())
        search.setPadding(dp(16), 0, dp(16), 0)
        val searchParams = LinearLayout.LayoutParams(-1, dp(48))
        searchParams.topMargin = dp(18)
        home.addView(search, searchParams)

        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply { columnCount = 4; useDefaultMargins = false }
        val apps = loadApps()
        apps.take(28).forEach { app ->
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(3), dp(11), dp(3), dp(6))
                setOnClickListener {
                    try { startActivity(app.intent) }
                    catch (_: Exception) { Toast.makeText(this@MainActivity, "Unable to open app", Toast.LENGTH_SHORT).show() }
                }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(app.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            cell.addView(icon, LinearLayout.LayoutParams(dp(54), dp(54)))
            val name = label(app.label, 11f)
            name.maxLines = 1
            name.ellipsize = android.text.TextUtils.TruncateAt.END
            val nameParams = LinearLayout.LayoutParams(-1, dp(22))
            nameParams.topMargin = dp(5)
            cell.addView(name, nameParams)
            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(94)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            }
            grid.addView(cell, params)
        }
        scroll.addView(grid)
        val scrollParams = LinearLayout.LayoutParams(-1, 0, 1f)
        scrollParams.topMargin = dp(5)
        home.addView(scroll, scrollParams)

        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = rounded(0x44FFFFFF, dp(25).toFloat())
            setPadding(dp(8), dp(9), dp(8), dp(9))
        }
        apps.take(4).forEach { app ->
            val icon = ImageView(this).apply {
                setImageDrawable(app.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
                setOnClickListener { try { startActivity(app.intent) } catch (_: Exception) {} }
            }
            dock.addView(icon, LinearLayout.LayoutParams(0, dp(48), 1f))
        }
        val dockParams = LinearLayout.LayoutParams(-1, dp(68))
        dockParams.topMargin = dp(7)
        home.addView(dock, dockParams)
        home.addView(label("━━━━━", 17f, 0xCCFFFFFF.toInt()), LinearLayout.LayoutParams(-1, dp(25)))

        val topTap = View(this)
        topTap.setOnClickListener { toggleControlCentre() }
        root.addView(topTap, FrameLayout.LayoutParams(-1, dp(42), Gravity.TOP))
        setContentView(root)
    }

    private fun toggleControlCentre() {
        if (controlVisible) {
            root.removeViewAt(root.childCount - 1)
            controlVisible = false
            return
        }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(55), dp(20), dp(24))
            background = rounded(0xEE202A49.toInt(), dp(28).toFloat())
        }
        panel.addView(label("Control Centre", 24f, white, true))
        listOf("✈  Airplane mode", "◉  Wi-Fi", "ᛒ  Bluetooth", "☾  Focus", "☼  Brightness", "◐  Dark appearance")
            .chunked(2).forEach { pair ->
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                pair.forEach { item ->
                    val tile = label(item, 14f, white, true)
                    tile.background = rounded(0xFF46577F.toInt(), dp(17).toFloat())
                    tile.setPadding(dp(7), dp(16), dp(7), dp(16))
                    val lp = LinearLayout.LayoutParams(0, dp(68), 1f)
                    lp.setMargins(dp(5), dp(7), dp(5), dp(7))
                    row.addView(tile, lp)
                }
                panel.addView(row)
            }
        panel.addView(label("Tap the top edge to close", 13f, muted))
        root.addView(panel, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))
        controlVisible = true
    }
}
