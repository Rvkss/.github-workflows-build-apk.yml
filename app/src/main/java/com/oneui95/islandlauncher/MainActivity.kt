package com.oneui95.islandlauncher

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var allApps: List<AppInfo>
    private lateinit var homeAdapter: AppGridAdapter
    private lateinit var drawerAdapter: AppGridAdapter
    private lateinit var islandBinder: IslandBinder

    private lateinit var appDrawerLayer: View
    private lateinit var drawerSearchInput: EditText
    private lateinit var ramStatsText: TextView
    private lateinit var ramProgress: ProgressBar
    private lateinit var weatherTemp: TextView
    private lateinit var weatherCity: TextView
    private lateinit var dockAppsContainer: LinearLayout

    private val handler = Handler(Looper.getMainLooper())
    private val ramTicker = object : Runnable {
        override fun run() {
            updateRamWidget()
            handler.postDelayed(this, 4000)
        }
    }

    private val islandListener: () -> Unit = {
        runOnUiThread { islandBinder.render() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rootHome: View = findViewById(R.id.rootHome)
        val islandView: View = findViewById(R.id.dynamicIslandInclude)
        islandBinder = IslandBinder(this, islandView)

        appDrawerLayer = findViewById(R.id.appDrawerLayer)
        drawerSearchInput = findViewById(R.id.drawerSearchInput)
        ramStatsText = findViewById(R.id.ramStatsText)
        ramProgress = findViewById(R.id.ramProgress)
        weatherTemp = findViewById(R.id.weatherTemp)
        weatherCity = findViewById(R.id.weatherCity)
        dockAppsContainer = findViewById(R.id.dockAppsContainer)

        val homeGrid: RecyclerView = findViewById(R.id.homeAppsGrid)
        val drawerGrid: RecyclerView = findViewById(R.id.drawerAppsGrid)
        homeGrid.layoutManager = GridLayoutManager(this, 4)
        drawerGrid.layoutManager = GridLayoutManager(this, 4)

        allApps = loadInstalledApps()
        homeAdapter = AppGridAdapter(allApps.take(12)) { launchApp(it) }
        drawerAdapter = AppGridAdapter(allApps) { launchApp(it) }
        homeGrid.adapter = homeAdapter
        drawerGrid.adapter = drawerAdapter

        populateDock(allApps.take(4))

        findViewById<View>(R.id.btnOpenDrawer).setOnClickListener {
            appDrawerLayer.visibility = View.VISIBLE
        }
        findViewById<Button>(R.id.btnCloseDrawer).setOnClickListener {
            appDrawerLayer.visibility = View.GONE
            drawerSearchInput.setText("")
        }

        drawerSearchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val q = s?.toString()?.trim()?.lowercase() ?: ""
                val filtered = if (q.isEmpty()) allApps else allApps.filter {
                    it.label.lowercase().contains(q)
                }
                drawerAdapter.updateList(filtered)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Long press home screen opens Settings
        rootHome.setOnLongClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
            true
        }

        // Tap RAM box to optimize/refresh
        findViewById<View>(R.id.ramBox).setOnClickListener {
            System.gc()
            updateRamWidget()
            Toast.makeText(this, "RAM refreshed", Toast.LENGTH_SHORT).show()
        }

        // Tap Weather box to refresh weather
        findViewById<View>(R.id.weatherBox).setOnClickListener {
            fetchWeather()
        }

        weatherTemp.text = Prefs.getCachedTemp(this)
        weatherCity.text = Prefs.getCity(this)
        fetchWeather()
    }

    override fun onResume() {
        super.onResume()
        islandBinder.applyTopOffset()
        islandBinder.render()
        IslandState.addListener(islandListener)
        handler.post(ramTicker)
        weatherCity.text = Prefs.getCity(this)
    }

    override fun onPause() {
        super.onPause()
        IslandState.removeListener(islandListener)
        handler.removeCallbacks(ramTicker)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (appDrawerLayer.visibility == View.VISIBLE) {
            appDrawerLayer.visibility = View.GONE
        }
    }

    private fun loadInstalledApps(): List<AppInfo> {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val pm = packageManager
        return pm.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .map {
                AppInfo(
                    label = it.loadLabel(pm).toString(),
                    packageName = it.activityInfo.packageName,
                    icon = it.loadIcon(pm)
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    private fun populateDock(dockApps: List<AppInfo>) {
        dockAppsContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        for (app in dockApps) {
            val view = inflater.inflate(R.layout.item_app_icon, dockAppsContainer, false)
            val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            view.layoutParams = lp
            view.findViewById<ImageView>(R.id.appIcon).setImageDrawable(app.icon)
            view.findViewById<TextView>(R.id.appLabel).visibility = View.GONE
            view.setOnClickListener { launchApp(app) }
            dockAppsContainer.addView(view)
        }
    }

    private fun launchApp(app: AppInfo) {
        val launchIntent = packageManager.getLaunchIntentForPackage(app.packageName)
        if (launchIntent != null) {
            startActivity(launchIntent)
            appDrawerLayer.visibility = View.GONE
        }
    }

    private fun updateRamWidget() {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val totalGb = mi.totalMem / (1024.0 * 1024.0 * 1024.0)
        val availGb = mi.availMem / (1024.0 * 1024.0 * 1024.0)
        val usedGb = (totalGb - availGb).coerceAtLeast(0.0)
        val pct = ((usedGb / totalGb) * 100).toInt().coerceIn(0, 100)
        ramStatsText.text = String.format("%.1f / %.1f GB", usedGb, totalGb)
        ramProgress.progress = pct
    }

    private fun fetchWeather() {
        val lat = Prefs.getLat(this)
        val lon = Prefs.getLon(this)
        val city = Prefs.getCity(this)
        thread {
            try {
                val url = URL("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                }
                val body = conn.inputStream.bufferedReader().readText()
                val json = JSONObject(body)
                val temp = json.getJSONObject("current_weather").getDouble("temperature")
                val formatted = "${temp.toInt()}°C"
                Prefs.setCachedTemp(this, formatted)
                runOnUiThread {
                    weatherTemp.text = formatted
                    weatherCity.text = city
                }
            } catch (_: Exception) {
                runOnUiThread {
                    weatherCity.text = "$city (offline)"
                }
            }
        }
    }
}
