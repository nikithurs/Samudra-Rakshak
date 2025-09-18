package com.example.samudrarakshakv1

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.samudrarakshakv1.data.AppDatabase
import com.example.samudrarakshakv1.data.Report
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.util.*

class ReportActivity : AppCompatActivity() {

    private lateinit var imagePreview: ImageView
    private var imageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report)

        val hazardType = findViewById<Spinner>(R.id.spinnerHazardType)
        val description = findViewById<EditText>(R.id.editDescription)
        val btnUpload = findViewById<Button>(R.id.btnUploadPhoto)
        val btnSubmit = findViewById<Button>(R.id.btnSubmitReport)
        imagePreview = findViewById(R.id.imagePreview)

        // Simple hazard dropdown
        hazardType.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("High Waves", "Flooding", "Storm Surge", "Other")
        )

        // Photo upload
        btnUpload.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, 1001)
        }

        // Submit
        btnSubmit.setOnClickListener {
            val type = hazardType.selectedItem.toString()
            val desc = description.text.toString()
            val time = System.currentTimeMillis()

            lifecycleScope.launch {
                val db = AppDatabase.getDatabase(applicationContext)
                val report = Report(
                    id = 0,
                    hazardType = type,
                    description = desc,
                    latitude = 12.9716,   // 📍 Replace with GPS later
                    longitude = 77.5946,  // 📍 Replace with GPS later
                    timestamp = time
                )
                db.reportDao().insert(report)
                Toast.makeText(this@ReportActivity, "Report submitted!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    // Handle image result
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == Activity.RESULT_OK) {
            imageUri = data?.data
            imagePreview.setImageURI(imageUri)
        }
    }
}
