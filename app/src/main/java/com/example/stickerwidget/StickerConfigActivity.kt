package com.example.stickerwidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity

class StickerConfigActivity : AppCompatActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    private var selectedShape = "STAR"
    private var selectedColor = Color.parseColor("#FF595E")
    private var selectedRotation = 0f

    private lateinit var previewImage: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(Activity.RESULT_CANCELED)
        setContentView(R.layout.activity_sticker_config)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        // Bestehende Einstellungen laden (falls Sticker bearbeitet wird)
        val prefs = getSharedPreferences(StickerWidgetProvider.PREFS_NAME, Context.MODE_PRIVATE)
        selectedShape = prefs.getString("shape_$appWidgetId", "STAR") ?: "STAR"
        selectedColor = prefs.getInt("color_$appWidgetId", Color.parseColor("#FF595E"))
        selectedRotation = prefs.getFloat("rotation_$appWidgetId", 0f)

        previewImage = findViewById(R.id.preview_image)
        val seekRotation = findViewById<SeekBar>(R.id.seek_rotation)
        seekRotation.progress = (selectedRotation + 180).toInt()

        updatePreview()

        // Form-Buttons
        findViewById<Button>(R.id.btn_star).setOnClickListener { selectedShape = "STAR"; updatePreview() }
        findViewById<Button>(R.id.btn_heart).setOnClickListener { selectedShape = "HEART"; updatePreview() }
        findViewById<Button>(R.id.btn_circle).setOnClickListener { selectedShape = "CIRCLE"; updatePreview() }
        findViewById<Button>(R.id.btn_square).setOnClickListener { selectedShape = "SQUARE"; updatePreview() }
        findViewById<Button>(R.id.btn_triangle).setOnClickListener { selectedShape = "TRIANGLE"; updatePreview() }

        // Farb-Buttons
        findViewById<Button>(R.id.col_red).setOnClickListener { selectedColor = Color.parseColor("#FF595E"); updatePreview() }
        findViewById<Button>(R.id.col_yellow).setOnClickListener { selectedColor = Color.parseColor("#FFCA3A"); updatePreview() }
        findViewById<Button>(R.id.col_blue).setOnClickListener { selectedColor = Color.parseColor("#1982C4"); updatePreview() }
        findViewById<Button>(R.id.col_green).setOnClickListener { selectedColor = Color.parseColor("#8AC926"); updatePreview() }
        findViewById<Button>(R.id.col_purple).setOnClickListener { selectedColor = Color.parseColor("#6A4C93"); updatePreview() }
        findViewById<Button>(R.id.col_orange).setOnClickListener { selectedColor = Color.parseColor("#FF924C"); updatePreview() }

        // Drehungs-Regler (-180° bis +180°)
        seekRotation.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                selectedRotation = (progress - 180).toFloat()
                updatePreview()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Speichern & Widget auf Homescreen aktualisieren
        findViewById<Button>(R.id.btn_save).setOnClickListener {
            prefs.edit()
                .putString("shape_$appWidgetId", selectedShape)
                .putInt("color_$appWidgetId", selectedColor)
                .putFloat("rotation_$appWidgetId", selectedRotation)
                .apply()

            val appWidgetManager = AppWidgetManager.getInstance(this)
            StickerWidgetProvider.updateAppWidget(this, appWidgetManager, appWidgetId)

            val resultValue = Intent().apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            setResult(Activity.RESULT_OK, resultValue)
            finish()
        }
    }

    private fun updatePreview() {
        val bitmap = StickerWidgetProvider.drawStickerBitmap(selectedShape, selectedColor, selectedRotation)
        previewImage.setImageBitmap(bitmap)
    }
}

