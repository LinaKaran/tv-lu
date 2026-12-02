package com.shinchanxbgmi.tvlauncher

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.animation.ValueAnimator
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var prefs: SharedPreferences
    private var page = "home"
    private var bgColor = Color.rgb(5, 8, 22)
    private var accentColor = Color.rgb(170, 55, 255)
    private var columns = 5
    private var rgbEnabled = true
    private var rgbSpeed = 9000L
    private var brightness = 80
    private var showClock = true
    private var rgbAnimator: ValueAnimator? = null
    private var currentRgb = Color.MAGENTA
    private val backgrounds = linkedMapOf(
        "Cyber Night" to Color.rgb(5, 8, 22), "Deep Purple" to Color.rgb(22, 7, 38),
        "Midnight Blue" to Color.rgb(5, 18, 39), "Carbon" to Color.rgb(20, 22, 29)
    )
    private val accents = linkedMapOf(
        "Purple" to Color.rgb(170, 55, 255), "Electric Blue" to Color.rgb(30, 140, 255),
        "Neon Green" to Color.rgb(0, 230, 150), "Hot Pink" to Color.rgb(255, 35, 170),
        "Ice Cyan" to Color.rgb(0, 220, 255)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("rgb_launcher_prefs", MODE_PRIVATE)
        loadPrefs(); hideSystemBars(); showHome()
    }
    override fun onResume() { super.onResume(); if (rgbEnabled) startRgb() }
    override fun onPause() { stopRgb(); super.onPause() }
    private fun loadPrefs() {
        bgColor = prefs.getInt("bg", backgrounds["Cyber Night"]!!)
        accentColor = prefs.getInt("accent", accents["Purple"]!!)
        columns = prefs.getInt("columns", 5).coerceIn(3, 6)
        rgbEnabled = prefs.getBoolean("rgb", true)
        rgbSpeed = prefs.getLong("speed", 9000L)
        brightness = prefs.getInt("brightness", 80).coerceIn(20, 100)
        showClock = prefs.getBoolean("clock", true)
    }
    private fun savePrefs() {
        prefs.edit().putInt("bg", bgColor).putInt("accent", accentColor).putInt("columns", columns)
            .putBoolean("rgb", rgbEnabled).putLong("speed", rgbSpeed).putInt("brightness", brightness)
            .putBoolean("clock", showClock).apply()
    }
    private fun hideSystemBars() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    }
    private fun startRgb() {
        if (!rgbEnabled || isFinishing) return
        stopRgb()
        rgbAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = rgbSpeed; repeatCount = ValueAnimator.INFINITE; interpolator = LinearInterpolator()
            addUpdateListener { a ->
                val hue = (a.animatedFraction * 360f)
                currentRgb = Color.HSVToColor(floatArrayOf(hue, 0.95f, brightness / 100f))
                updateRgbDecor()
            }
            start()
        }
    }
    private fun stopRgb() { rgbAnimator?.cancel(); rgbAnimator = null }
    private fun updateRgbDecor() {
        val root = findViewById<LinearLayout>(android.R.id.content)?.getChildAt(0) as? LinearLayout ?: return
        if (root.childCount > 1) (root.getChildAt(1) as? View)?.setBackgroundColor(currentRgb)
    }
    private fun gradient(): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.LEFT_RIGHT,
        intArrayOf(Color.rgb(255, 35, 120), currentRgb, Color.rgb(20, 145, 255), Color.rgb(0, 230, 180))
    ).apply { cornerRadius = 18f }
    private fun rounded(color: Int, radius: Int = 16) = GradientDrawable().apply { setColor(color); cornerRadius = radius.toFloat() }
    private fun txt(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color); if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun button(caption: String, selected: Boolean = false, action: () -> Unit): TextView = TextView(this).apply {
        text = caption; textSize = 14f; gravity = Gravity.CENTER; setTextColor(Color.WHITE); setPadding(12, 13, 12, 13)
        isFocusable = true; isFocusableInTouchMode = true; background = rounded(if (selected) accentColor else Color.rgb(27,31,55), 14)
        setOnClickListener { action() }
        setOnFocusChangeListener { v, focused ->
            v.background = if (focused && rgbEnabled) gradient() else rounded(if (selected) accentColor else Color.rgb(27,31,55), 14)
            v.scaleX = if (focused) 1.04f else 1f; v.scaleY = if (focused) 1.04f else 1f
        }
    }
    private fun rootLayout() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(30,20,30,18); setBackgroundColor(bgColor) }
    private fun header(root: LinearLayout, subtitle: String) {
        val h = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(txt("✦ SHINCHANXBGMI", 25f, Color.WHITE, true)); brand.addView(txt("ANDROID TV  •  $subtitle", 10f, Color.LTGRAY))
        h.addView(brand, LinearLayout.LayoutParams(0,-2,1f))
        if (showClock && page == "home") h.addView(txt(SimpleDateFormat("EEE, dd MMM  •  hh:mm a", Locale.getDefault()).format(Date()),13f,Color.WHITE,true))
        root.addView(h)
        root.addView(View(this).apply { background = if (rgbEnabled) gradient() else rounded(accentColor,4) }, LinearLayout.LayoutParams(-1,4).apply { topMargin=12; bottomMargin=12 })
        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        nav.addView(button("⌂  HOME", page=="home") { showHome() }, LinearLayout.LayoutParams(0,48,1f).apply { rightMargin=8 })
        nav.addView(button("⚙  CUSTOMIZE", page=="editor") { showEditor() }, LinearLayout.LayoutParams(0,48,1f))
        root.addView(nav)
    }
    private fun showHome() {
        page="home"; val root=rootLayout(); header(root,"RGB GAMING EDITION")
        root.addView(txt("WELCOME BACK, PLAYER",17f,Color.WHITE,true).apply { setPadding(0,12,0,4) })
        root.addView(txt("Your entertainment hub • Select an app to launch",11f,Color.LTGRAY))
        root.addView(TextView(this).apply {
            text="⚡  GAME ON!\n\nSHINCHANXBGMI\nGaming  •  Movies  •  Apps"; textSize=22f; gravity=Gravity.CENTER
            setTextColor(Color.WHITE); typeface=Typeface.DEFAULT_BOLD; background=if(rgbEnabled) gradient() else rounded(accentColor,20); setPadding(12,14,12,14)
        }, LinearLayout.LayoutParams(-1,104).apply { topMargin=12; bottomMargin=12 })
        root.addView(txt("YOUR APPS",16f,Color.WHITE,true).apply { setPadding(0,2,0,8) })
        val scroll=ScrollView(this); val content=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        val apps=launchableApps()
        if(apps.isEmpty()) content.addView(txt("No launchable apps found.",16f))
        apps.chunked(columns).forEach { group ->
            val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
            group.forEach { info ->
                val name=info.loadLabel(packageManager).toString(); val pkg=info.activityInfo.packageName
                val tile=TextView(this).apply {
                    text="🎮\n$name"; textSize=13f; gravity=Gravity.CENTER; setTextColor(Color.WHITE); setPadding(5,10,5,10)
                    isFocusable=true; isFocusableInTouchMode=true; background=rounded(Color.rgb(24,29,50),14)
                    setOnClickListener { packageManager.getLaunchIntentForPackage(pkg)?.let { startActivity(it) } ?: Toast.makeText(this@MainActivity,"Cannot open app",Toast.LENGTH_SHORT).show() }
                    setOnFocusChangeListener { v,focused -> v.background=if(focused && rgbEnabled) gradient() else rounded(if(focused) accentColor else Color.rgb(24,29,50),14); v.scaleX=if(focused)1.05f else 1f; v.scaleY=if(focused)1.05f else 1f }
                }
                row.addView(tile,LinearLayout.LayoutParams(0,88,1f).apply { setMargins(5,5,5,5) })
            }; content.addView(row)
        }
        scroll.addView(content); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        val actions=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
        actions.addView(button("🎮  GAMING MODE") { Toast.makeText(this@MainActivity,"Gaming mode",Toast.LENGTH_SHORT).show() },LinearLayout.LayoutParams(0,48,1f).apply { rightMargin=8 })
        actions.addView(button("✦  RGB: ${if(rgbEnabled)"ON" else "OFF"}") { rgbEnabled=!rgbEnabled; savePrefs(); if(rgbEnabled) startRgb() else stopRgb(); showHome() },LinearLayout.LayoutParams(0,48,1f))
        root.addView(actions); setContentView(root); root.post { findFocusable(root)?.requestFocus() }; if(rgbEnabled) startRgb()
    }
    private fun showEditor() {
        stopRgb(); page="editor"; val root=rootLayout(); header(root,"VISUAL EDITOR")
        val scroll=ScrollView(this); val panel=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        panel.addView(txt("CUSTOMIZE YOUR LAUNCHER",20f,Color.WHITE,true)); panel.addView(txt("Choose options with your TV remote. Settings save automatically.",11f,Color.LTGRAY))
        section(panel,"BACKGROUND")
        val bgRow=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
        backgrounds.forEach { (name,color) -> bgRow.addView(button(name,bgColor==color){bgColor=color;savePrefs();showEditor()},LinearLayout.LayoutParams(0,52,1f).apply{setMargins(3,3,3,3)}) }; panel.addView(bgRow)
        section(panel,"RGB RAINBOW LIGHTING")
        panel.addView(button("RGB LIGHTS: ${if(rgbEnabled)"ON" else "OFF"}",rgbEnabled){rgbEnabled=!rgbEnabled;savePrefs();showEditor()},LinearLayout.LayoutParams(-1,52))
        val speed=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
        listOf("Slow" to 16000L,"Medium" to 9000L,"Fast" to 4500L).forEach { (label,value) -> speed.addView(button("$label",rgbSpeed==value){rgbSpeed=value;savePrefs();showEditor()},LinearLayout.LayoutParams(0,50,1f).apply{setMargins(3,3,3,3)}) }; panel.addView(speed)
        section(panel,"RGB BRIGHTNESS: $brightness%")
        val seek=SeekBar(this).apply { max=80; progress=brightness-20; setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(s:SeekBar?,p:Int,user:Boolean){ if(user){brightness=p+20;savePrefs()} }
            override fun onStartTrackingTouch(s:SeekBar?){}; override fun onStopTrackingTouch(s:SeekBar?){showEditor()}
        }) }; panel.addView(seek)
        section(panel,"ACCENT COLOUR")
        val ar=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
        accents.forEach { (name,color) -> ar.addView(button(name,accentColor==color){accentColor=color;savePrefs();showEditor()},LinearLayout.LayoutParams(0,50,1f).apply{setMargins(3,3,3,3)}) }; panel.addView(ar)
        section(panel,"APP GRID & CLOCK")
        val cr=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
        (3..6).forEach { n -> cr.addView(button("$n COL",columns==n){columns=n;savePrefs();showEditor()},LinearLayout.LayoutParams(0,50,1f).apply{setMargins(3,3,3,3)}) }; panel.addView(cr)
        panel.addView(button(if(showClock)"CLOCK: ON" else "CLOCK: OFF",showClock){showClock=!showClock;savePrefs();showEditor()},LinearLayout.LayoutParams(-1,50).apply{topMargin=5})
        panel.addView(button("PREVIEW HOME SCREEN"){showHome()},LinearLayout.LayoutParams(-1,54).apply{topMargin=12})
        panel.addView(button("RESET SETTINGS"){prefs.edit().clear().apply();loadPrefs();showEditor()},LinearLayout.LayoutParams(-1,50).apply{topMargin=5})
        scroll.addView(panel); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f)); setContentView(root); root.post{findFocusable(root)?.requestFocus()}
    }
    private fun section(parent:LinearLayout,title:String){parent.addView(txt(title,13f,if(rgbEnabled)Color.CYAN else accentColor,true).apply{setPadding(0,17,0,7)})}
    private fun findFocusable(v:View):View?{if(v.isFocusable)return v;if(v is ViewGroup)for(i in 0 until v.childCount)findFocusable(v.getChildAt(i))?.let{return it};return null}
    private fun launchableApps():List<ResolveInfo>{val i=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);return packageManager.queryIntentActivities(i,0).filter{it.activityInfo.packageName!=packageName}.sortedBy{it.loadLabel(packageManager).toString().lowercase(Locale.getDefault())}}
}
