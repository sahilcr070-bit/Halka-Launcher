package com.halka.launcher

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

class App(val name: String, val icon: Drawable, val component: ComponentName)

class MainActivity : Activity() {
    private var all = listOf<App>()
    private var shown = listOf<App>()
    private lateinit var home: LinearLayout
    private lateinit var drawer: LinearLayout
    private lateinit var search: EditText

    private val adapter = object : BaseAdapter() {
        override fun getCount() = shown.size
        override fun getItem(position: Int) = shown[position]
        override fun getItemId(position: Int) = position.toLong()
        override fun getView(position: Int, old: View?, parent: ViewGroup): View {
            val view = old as? TextView ?: TextView(this@MainActivity).apply {
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                textSize = 12f
                maxLines = 1
                setPadding(dp(4), dp(12), dp(4), dp(12))
            }
            val app = shown[position]
            app.icon.setBounds(0, 0, dp(52), dp(52))
            view.setCompoundDrawables(null, app.icon, null, null)
            view.text = app.name
            return view
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(android.R.style.Theme_DeviceDefault_Wallpaper_NoTitleBar)
        super.onCreate(savedInstanceState)

        home = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, dp(60), 0, dp(40))
        }
        home.addView(clock("h:mm", "HH:mm", 72f))
        home.addView(clock("EEEE, d MMMM", "EEEE, d MMMM", 18f))
        home.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        home.addView(Button(this).apply {
            text = "Apps"
            setOnClickListener { showDrawer(true) }
        }, LinearLayout.LayoutParams(dp(160), dp(56)))

        search = EditText(this).apply {
            hint = "App dhoondo..."
            setSingleLine()
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) = filter()
            })
        }
        val grid = GridView(this)
        grid.numColumns = 4
        grid.adapter = adapter
        grid.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(shown[position].component)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            showDrawer(false)
        }
        drawer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.argb(235, 10, 10, 15))
            fitsSystemWindows = true
        }
        drawer.addView(search)
        drawer.addView(grid)

        val root = FrameLayout(this)
        root.addView(home)
        root.addView(drawer)
        setContentView(root)
        showDrawer(false)
    }

    private fun clock(f12: String, f24: String, size: Float) = TextClock(this).apply {
        format12Hour = f12
        format24Hour = f24
        textSize = size
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        setShadowLayer(8f, 0f, 2f, Color.BLACK)
    }

    private fun showDrawer(open: Boolean) {
        search.setText("")
        drawer.visibility = if (open) View.VISIBLE else View.GONE
        home.visibility = if (open) View.GONE else View.VISIBLE
    }

    private fun filter() {
        shown = all.filter { it.name.contains(search.text.toString(), true) }
        adapter.notifyDataSetChanged()
    }

    override fun onResume() {
        super.onResume()
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        all = packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .map {
                App(
                    it.loadLabel(packageManager).toString(),
                    it.loadIcon(packageManager),
                    ComponentName(it.activityInfo.packageName, it.activityInfo.name)
                )
            }
            .sortedBy { it.name.lowercase() }
        filter()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        showDrawer(false)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        showDrawer(false)
    }
}
