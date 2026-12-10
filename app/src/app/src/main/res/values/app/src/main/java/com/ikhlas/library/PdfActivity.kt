package com.ikhlas.library

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.Gravity
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileOutputStream

class PdfActivity : AppCompatActivity() {

    private var pdfRenderer: PdfRenderer? = null
    private var currentPage: PdfRenderer.Page? = null
    private var parcelFileDescriptor: ParcelFileDescriptor? = null
    private var pageIndex = 0

    private lateinit var imageView: ImageView
    private lateinit var pageInfo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF1E1E1E.toInt())
        }

        imageView = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(0xFFFFFFFF.toInt())
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFF0D5C46.toInt())
        }

        val btnPrev = Button(this).apply { text = "مخکینۍ پاڼه" }
        pageInfo = TextView(this).apply {
            text = "1 / 1"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 16f
            setPadding(32, 0, 32, 0)
        }
        val btnNext = Button(this).apply { text = "راتلونکې پاڼه" }

        controls.addView(btnPrev)
        controls.addView(pageInfo)
        controls.addView(btnNext)

        root.addView(imageView)
        root.addView(controls)
        setContentView(root)

        val pdfUriString = intent.getStringExtra("PDF_URI")
        val assetName = intent.getStringExtra("ASSET_NAME")

        try {
            if (pdfUriString != null) {
                val uri = Uri.parse(pdfUriString)
                parcelFileDescriptor = contentResolver.openFileDescriptor(uri, "r")
            } else if (assetName != null) {
                val file = File(cacheDir, assetName)
                if (!file.exists()) {
                    assets.open(assetName).use { input ->
                        FileOutputStream(file).use { output -> input.copyTo(output) }
                    }
                }
                parcelFileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            }

            parcelFileDescriptor?.let {
                pdfRenderer = PdfRenderer(it)
                showPage(0)
            }
        } catch (e: Exception) {
            Toast.makeText(this, "د فایل په خلاصولو کې ستونزه راغله", Toast.LENGTH_LONG).show()
            finish()
        }

        btnPrev.setOnClickListener { if (pageIndex > 0) showPage(pageIndex - 1) }
        btnNext.setOnClickListener {
            pdfRenderer?.let { if (pageIndex < it.pageCount - 1) showPage(pageIndex + 1) }
        }
    }

    private fun showPage(index: Int) {
        pdfRenderer?.let { renderer ->
            if (index < 0 || index >= renderer.pageCount) return
            currentPage?.close()
            pageIndex = index
            currentPage = renderer.openPage(index)
            val page = currentPage!!
            val bitmap = Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            imageView.setImageBitmap(bitmap)
            pageInfo.text = "${pageIndex + 1} / ${renderer.pageCount}"
        }
    }

    override fun onDestroy() {
        currentPage?.close()
        pdfRenderer?.close()
        parcelFileDescriptor?.close()
        super.onDestroy()
    }
}
