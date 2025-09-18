package com.example.samudrarakshakv1

import android.content.Intent
import android.location.Geocoder
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.appcompat.widget.SearchView
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var map: MapView

    // State variables
    private var role: String = ""
    private var username: String = ""
    private var language: String = "en" // "en", "kn", "te", "ta", "ml"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ---------- Splash Screen ----------
        val splashLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(50, 50, 50, 50)
            background = android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFF00AAFF.toInt(), 0xFF0055AA.toInt())
            )
            val logo = TextView(this@MainActivity).apply {
                text = "\uD83C\uDF0A"
                textSize = 80f
                gravity = Gravity.CENTER
            }
            addView(logo)
            val splashText = TextView(this@MainActivity).apply {
                text = "Samudra Rakshak\nby Pathfinders"
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 32f
                gravity = Gravity.CENTER
            }
            addView(splashText)
            val tagline = TextView(this@MainActivity).apply {
                text = "Real-Time Alerts, Real Lives Saved."
                setTextColor(0xCCFFFFFF.toInt())
                textSize = 16f
                gravity = Gravity.CENTER
            }
            addView(tagline)
            addView(ProgressBar(this@MainActivity))
        }

        setContentView(splashLayout)

        Handler(Looper.getMainLooper()).postDelayed({
            loadMapLayout()
        }, 2000)
    }

    // ---------- Map Layout & Main App ----------
    private fun loadMapLayout() {
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        setContentView(R.layout.activity_main)

        //  Map setup
        map = findViewById(R.id.map)

        if (map != null) {
            map.setMultiTouchControls(true)
            map.controller.setZoom(6.0)
            map.controller.setCenter(GeoPoint(13.0827, 80.2707))

            // Example hazard marker
            val marker = Marker(map)
            marker.position = GeoPoint(13.0827, 80.2707)
            marker.title = "⚠️ High Waves Alert"
            marker.subDescription = "Reported by citizen at Chennai beach"
            map.overlays.add(marker)
        } else {
            Toast.makeText(this, "MapView not found in layout!", Toast.LENGTH_LONG).show()
        }

        // Report Hazard button
        findViewById<Button>(R.id.btnReportHazard).setOnClickListener {
            startActivity(Intent(this, ReportActivity::class.java))
        }

        // BottomNavigationView handling
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_dashboard -> {
                    showDashboard()
                    true
                }
                R.id.navigation_alerts -> {
                    showAlerts()
                    true
                }
                R.id.navigation_role -> {
                    showRoleLoginDialog()
                    true
                }
                R.id.navigation_more -> {
                    showLanguageMenu()
                    true
                }
                else -> false
            }
        }

        // Search Bar handling
        val searchBar = findViewById<SearchView>(R.id.searchBar)
        searchBar.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrEmpty()) {
                    try {
                        val geocoder = Geocoder(this@MainActivity, Locale.getDefault())
                        val addresses = geocoder.getFromLocationName(query, 1)

                        if (!addresses.isNullOrEmpty()) {
                            val location = addresses[0]
                            val point = GeoPoint(location.latitude, location.longitude)
                            map.controller.setZoom(8.0)
                            map.controller.setCenter(point)

                            val searchMarker = Marker(map)
                            searchMarker.position = point
                            searchMarker.title = "📍 $query"
                            map.overlays.add(searchMarker)

                            Toast.makeText(
                                this@MainActivity,
                                "Moved to: $query",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                this@MainActivity,
                                "No results found for $query",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@MainActivity,
                            "Search error: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean = false
        })

        updateLanguageTexts()
    }

    // ---------- Simple Role Login ----------
    private fun showRoleLoginDialog() {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 10)
        }

        val roleSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                listOf("Citizen", "Official", "Analyst")
            )
        }
        val usernameInput = EditText(this).apply { hint = "Username" }
        val passwordInput = EditText(this).apply {
            hint = "Password"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        dialogLayout.addView(roleSpinner)
        dialogLayout.addView(usernameInput)
        dialogLayout.addView(passwordInput)

        AlertDialog.Builder(this, R.style.CustomAlertDialog)
            .setTitle("Login")
            .setView(dialogLayout)
            .setPositiveButton("Login") { dialog, _ ->
                role = roleSpinner.selectedItem.toString()
                username = usernameInput.text.toString()
                val password = passwordInput.text.toString()

                if (username.isNotEmpty() && password.isNotEmpty()) {
                    Toast.makeText(this, "Welcome $username ($role)", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    // ---------- Simple Dashboard ----------
    private fun showDashboard() {
        val message = """
            🌐 Role: $role
            👤 Username: $username
            🌍 Language: $language
        """.trimIndent()

        AlertDialog.Builder(this, R.style.CustomAlertDialog)
            .setTitle("📊 Dashboard")
            .setMessage(message)
            .setPositiveButton("Close") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    // ---------- Simple Alerts ----------
    private fun showAlerts() {
        AlertDialog.Builder(this, R.style.CustomAlertDialog)
            .setTitle("🚨 Alerts")
            .setMessage("You have 3 new hazard reports near your location.")
            .setPositiveButton("View Map") { dialog, _ ->
                map.controller.setZoom(9.0)
                dialog.dismiss()
            }
            .setNegativeButton("Close") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    // ---------- Language Popup ----------
    private fun showLanguageMenu() {
        val popup = PopupMenu(this, findViewById(R.id.bottomNav))
        popup.menu.add("English")
        popup.menu.add("Kannada")
        popup.menu.add("Telugu")
        popup.menu.add("Tamil")
        popup.menu.add("Malayalam")

        popup.setOnMenuItemClickListener { lang ->
            language = when (lang.title.toString()) {
                "Kannada" -> "kn"
                "Telugu" -> "te"
                "Tamil" -> "ta"
                "Malayalam" -> "ml"
                else -> "en"
            }
            updateLanguageTexts()
            Toast.makeText(this, "Language set to: ${lang.title}", Toast.LENGTH_SHORT).show()
            true
        }
        popup.show()
    }

    // ---------- Multi-language support ----------
    private fun updateLanguageTexts() {
        findViewById<Button>(R.id.btnReportHazard)?.text = getTextForKey("reportHazard")
    }

    private fun getTextForKey(key: String): String {
        val texts = mapOf(
            "reportHazard" to mapOf(
                "en" to "📷 Report Hazard",
                "kn" to "📷 ಅಪಾಯವನ್ನು ವರದಿ ಮಾಡಿ",
                "te" to "📷 ప్రమాదాన్ని నివేదిక చేయండి",
                "ta" to "📷 அபாயத்தை பதிவு செய்",
                "ml" to "📷 അപകടം റിപ്പോര്ട്ട് ചെയ്യുക"
            ),
            "dashboard" to mapOf(
                "en" to "Dashboard",
                "kn" to "ಡ್ಯಾಶ್‌ಬೋರ್ಡ್",
                "te" to "డ్యాష్‌బోర్డ్",
                "ta" to "டாஷ்போர்டு",
                "ml" to "ഡാഷ്ബോർഡ്"
            ),
            "alerts" to mapOf(
                "en" to "Alerts",
                "kn" to "ಅಲರ್ಟ್‌ಗಳು",
                "te" to "అలర్ట్‌లు",
                "ta" to "அலர்ட்கள்",
                "ml" to "അലർട്ടുകൾ"
            )
        )
        return texts[key]?.get(language) ?: texts[key]?.get("en") ?: key
    }
}
