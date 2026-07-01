package com.example.pdf

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.data.model.Field
import com.example.data.model.Profile
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.math.min

object PdfGenerator {

    // A4 dimensions in points: 595 x 842
    private const val A4_WIDTH = 595
    private const val A4_HEIGHT = 842

    // Letter dimensions in points: 612 x 792
    private const val LETTER_WIDTH = 612
    private const val LETTER_HEIGHT = 792

    /**
     * Generates a PDF document from the given Profile and saves it to the Downloads directory.
     * Returns the destination Uri or null if failed.
     */
    fun generateAndSavePdf(context: Context, profile: Profile): Uri? {
        val pdfDocument = PdfDocument()

        val width = if (profile.pageSize.uppercase() == "LETTER") LETTER_WIDTH else A4_WIDTH
        val height = if (profile.pageSize.uppercase() == "LETTER") LETTER_HEIGHT else A4_HEIGHT

        val margin = 40f
        val contentWidth = width - (margin * 2)

        // Paint setup
        val paintTitle = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
            textSize = 22f
            style = Paint.Style.FILL
            isFakeBoldText = true
        }

        val paintSubtitle = Paint().apply {
            isAntiAlias = true
            color = Color.DKGRAY
            textSize = 10f
            style = Paint.Style.FILL
        }

        val paintSectionHeader = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor(profile.accentColor.ifEmpty { "#0D6EFD" })
            textSize = 14f
            style = Paint.Style.FILL
            isFakeBoldText = true
        }

        val paintFieldLabel = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#4A5568") // slate-gray
            textSize = 10f
            style = Paint.Style.FILL
            isFakeBoldText = true
        }

        val paintFieldValue = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
            textSize = 10f
            style = Paint.Style.FILL
        }

        val paintLine = Paint().apply {
            color = Color.parseColor("#E2E8F0") // light gray line
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }

        val paintAccentLine = Paint().apply {
            color = Color.parseColor(profile.accentColor.ifEmpty { "#0D6EFD" })
            strokeWidth = 2f
            style = Paint.Style.STROKE
        }

        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(width, height, pageNum).create()
        var currentPage = pdfDocument.startPage(pageInfo)
        var canvas = currentPage.canvas

        var yPos = margin + 10f

        // 1. Draw Profile Photo if configured
        var photoBitmap: Bitmap? = null
        if (profile.showPhoto && !profile.photoPath.isNullOrEmpty()) {
            photoBitmap = loadBitmapFromPathOrUri(context, profile.photoPath)
        }

        val photoSize = 65f
        if (photoBitmap != null) {
            val photoX = width - margin - photoSize
            val photoY = margin
            
            // Draw photo
            val rect = RectF(photoX, photoY, photoX + photoSize, photoY + photoSize)
            canvas.save()
            if (profile.photoShape.uppercase() == "CIRCLE") {
                val path = android.graphics.Path()
                path.addOval(rect, android.graphics.Path.Direction.CW)
                canvas.clipPath(path)
            } else {
                canvas.clipRect(rect)
            }
            canvas.drawBitmap(photoBitmap, null, rect, Paint(Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        }

        // 2. Draw Header Name
        val headerTextWidth = if (photoBitmap != null) contentWidth - photoSize - 15f else contentWidth
        val wrappedNameLines = wrapText(profile.name.ifEmpty { "Untitled Resume" }, paintTitle, headerTextWidth)
        
        for (line in wrappedNameLines) {
            canvas.drawText(line, margin, yPos + 18f, paintTitle)
            yPos += 22f
        }
        
        yPos += 10f
        
        // Draw elegant top bar decoration
        canvas.drawLine(margin, yPos, width - margin, yPos, paintAccentLine)
        yPos += 20f

        // Draw sections
        for (section in profile.sections) {
            if (section.fields.isEmpty()) continue

            // Check page overflow for section header
            if (yPos + 40f > height - margin) {
                pdfDocument.finishPage(currentPage)
                pageNum++
                pageInfo = PdfDocument.PageInfo.Builder(width, height, pageNum).create()
                currentPage = pdfDocument.startPage(pageInfo)
                canvas = currentPage.canvas
                yPos = margin + 15f
            }

            // Draw Section Title
            canvas.drawText(section.sectionTitle.uppercase(), margin, yPos, paintSectionHeader)
            yPos += 6f
            canvas.drawLine(margin, yPos, width - margin, yPos, paintLine)
            yPos += 18f

            // Draw fields inside Section
            // If it is Personal Details, let's draw them in two columns if possible to make it look incredibly neat
            if (section.isSystemDefault && section.sectionTitle.lowercase().contains("personal")) {
                var colIndex = 0
                var maxColY = yPos
                var colStartX = margin
                val colWidth = contentWidth / 2f - 10f

                for (field in section.fields) {
                    if (field.fieldValue.isEmpty()) continue

                    // Flow content in two columns
                    val x = if (colIndex % 2 == 0) margin else margin + contentWidth / 2f + 5f
                    var localY = yPos

                    val labelLines = wrapText(field.fieldLabel, paintFieldLabel, colWidth)
                    val valueLines = wrapText(field.fieldValue, paintFieldValue, colWidth)

                    // Check if they overflow the page
                    val requiredHeight = (labelLines.size + valueLines.size) * 12f + 8f
                    if (yPos + requiredHeight > height - margin) {
                        pdfDocument.finishPage(currentPage)
                        pageNum++
                        pageInfo = PdfDocument.PageInfo.Builder(width, height, pageNum).create()
                        currentPage = pdfDocument.startPage(pageInfo)
                        canvas = currentPage.canvas
                        yPos = margin + 15f
                        localY = yPos
                        colIndex = 0 // reset column layout on new page
                    }

                    // Draw label
                    for (line in labelLines) {
                        canvas.drawText(line, x, localY, paintFieldLabel)
                        localY += 12f
                    }
                    localY += 2f
                    // Draw value
                    for (line in valueLines) {
                        canvas.drawText(line, x, localY, paintFieldValue)
                        localY += 12f
                    }

                    if (localY > maxColY) {
                        maxColY = localY
                    }

                    if (colIndex % 2 == 1) {
                        // move to next row
                        yPos = maxColY + 10f
                    } else {
                        // on first column, wait for second column to determine yPos increment
                        if (field == section.fields.last()) {
                            yPos = maxColY + 10f
                        }
                    }
                    colIndex++
                }
                yPos += 5f
            } else {
                // Single-column layout for work, education, skills, projects
                for (field in section.fields) {
                    if (field.fieldValue.isEmpty()) continue

                    val labelLines = wrapText(field.fieldLabel, paintFieldLabel, contentWidth)
                    val valueLines = wrapText(field.fieldValue, paintFieldValue, contentWidth)

                    val fieldHeight = (labelLines.size + valueLines.size) * 12f + 8f
                    if (yPos + fieldHeight > height - margin) {
                        pdfDocument.finishPage(currentPage)
                        pageNum++
                        pageInfo = PdfDocument.PageInfo.Builder(width, height, pageNum).create()
                        currentPage = pdfDocument.startPage(pageInfo)
                        canvas = currentPage.canvas
                        yPos = margin + 15f
                    }

                    // Draw label
                    for (line in labelLines) {
                        canvas.drawText(line, margin, yPos, paintFieldLabel)
                        yPos += 12f
                    }
                    yPos += 2f
                    // Draw value
                    for (line in valueLines) {
                        canvas.drawText(line, margin, yPos, paintFieldValue)
                        yPos += 12f
                    }
                    yPos += 8f
                }
            }
            yPos += 10f
        }

        // Finish the final page
        pdfDocument.finishPage(currentPage)

        // Save PDF to downloads directory
        var outputUri: Uri? = null
        try {
            val fileName = "Biodata_${profile.name.replace(" ", "_").ifEmpty { "Resume" }}_${System.currentTimeMillis()}.pdf"
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { outputStream ->
                        pdfDocument.writeTo(outputStream)
                    }
                    outputUri = uri
                }
            } else {
                // Older android versions
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val file = File(downloadsDir, fileName)
                FileOutputStream(file).use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                }
                outputUri = Uri.fromFile(file)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            pdfDocument.close()
        }

        return outputUri
    }

    /**
     * Helper to wrap text into lines based on maximum width.
     */
    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val lines = mutableListOf<String>()
        val paragraphs = text.split("\n")
        
        for (paragraph in paragraphs) {
            if (paragraph.isEmpty()) {
                lines.add("")
                continue
            }
            
            val words = paragraph.split(" ")
            var currentLine = StringBuilder()
            
            for (word in words) {
                val testLine = if (currentLine.isEmpty()) word else "${currentLine} $word"
                val width = paint.measureText(testLine)
                if (width <= maxWidth) {
                    currentLine.append(if (currentLine.isEmpty()) word else " $word")
                } else {
                    if (currentLine.isNotEmpty()) {
                        lines.add(currentLine.toString())
                    }
                    currentLine = StringBuilder(word)
                }
            }
            if (currentLine.isNotEmpty()) {
                lines.add(currentLine.toString())
            }
        }
        return lines
    }

    /**
     * Loads a Bitmap from either a file path, context asset, or Uri.
     */
    private fun loadBitmapFromPathOrUri(context: Context, path: String): Bitmap? {
        return try {
            if (path.startsWith("content://") || path.startsWith("file://")) {
                val uri = Uri.parse(path)
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                bitmap
            } else {
                // Local file path
                val file = File(path)
                if (file.exists()) {
                    BitmapFactory.decodeFile(file.absolutePath)
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
