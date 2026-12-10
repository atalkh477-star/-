package com.ikhlas.library

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val pickPdfLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            val intent = Intent(this, PdfActivity::class.java).apply {
                putExtra("PDF_URI", it.toString())
            }
            startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFFF5F5F5.toInt())
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 48, 32, 48)
            setBackgroundColor(0xFF0D5C46.toInt())
        }

        val title = TextView(this).apply {
            text = "اخلاص کتابتون"
            textSize = 26f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "علمي او ښوونیز افلاین کتابتون"
            textSize = 14f
            setTextColor(0xFFD4AF37.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }

        header.addView(title)
        header.addView(subtitle)

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val btnOpenDevicePdf = Button(this).apply {
            text = "له موبایل څخه PDF کتاب خلاصول"
            textSize = 16f
            setBackgroundColor(0xFF0D5C46.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(24, 24, 24, 24)
            setOnClickListener {
                pickPdfLauncher.launch(arrayOf("application/pdf"))
            }
        }

        contentLayout.addView(btnOpenDevicePdf)

        val assetBooks = try {
            assets.list("")?.filter { it.endsWith(".pdf", ignoreCase = true) } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        if (assetBooks.isNotEmpty()) {
            val sectionTitle = TextView(this).apply {
                text = "په اپلیکیشن کې شته کتابونه:"
                textSize = 18f
                setTextColor(0xFF083D2E.toInt())
                setPadding(0, 40, 0, 16)
            }
            contentLayout.addView(sectionTitle)

            for (book in assetBooks) {
                val bookBtn = Button(this).apply {
                    text = book.removeSuffix(".pdf")
                    textSize = 15f
                    setOnClickListener {
                        val intent = Intent(this@MainActivity, PdfActivity::class.java).apply {
                            putExtra("ASSET_NAME", book)
                        }
                        startActivity(intent)
                    }
                }
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, 16)
                }
                contentLayout.addView(bookBtn, params)
            }
        }

        scrollView.addView(contentLayout)
        root.addView(header)
        root.addView(scrollView)
        setContentView(root)
    }
}
