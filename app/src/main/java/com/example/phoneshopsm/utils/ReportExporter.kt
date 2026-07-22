package com.example.phoneshopsm.utils

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.phoneshopsm.data.local.entity.SaleWithDetails
import java.io.OutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    private val formatter = NumberFormat.getCurrencyInstance(Locale.US)

    /**
     * Exports a list of Sales to a CSV file and saves it in the Downloads folder.
     */
    fun exportToCsv(context: Context, sales: List<SaleWithDetails>) {
        try {
            val csvHeader = "Sale ID,Date,Customer,Payment Method,Items,Total Amount,Discount,Net Amount\n"
            val csvData = StringBuilder(csvHeader)

            for (saleDetails in sales) {
                val sale = saleDetails.sale
                val customerName = saleDetails.customer?.name ?: "Walk-in"
                val itemsSummary = saleDetails.items.joinToString(" | ") { 
                    "${it.product?.name ?: "Unknown"} x${it.saleItem.quantity}" 
                }.replace(",", ";") // prevent comma collision in CSV

                val dateStr = dateFormatter.format(Date(sale.date))
                
                csvData.append("${sale.id},")
                csvData.append("$dateStr,")
                csvData.append("$customerName,")
                csvData.append("${sale.paymentMethod},")
                csvData.append("$itemsSummary,")
                csvData.append("${sale.totalAmount},")
                csvData.append("${sale.discount},")
                csvData.append("${sale.netAmount}\n")
            }

            saveFileToDownloads(context, "Sales_Report_${System.currentTimeMillis()}.csv", csvData.toString().toByteArray())
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to export CSV: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Exports a list of Sales to a PDF via the Android PrintManager by rendering HTML.
     */
    fun exportToPdf(context: Context, sales: List<SaleWithDetails>) {
        val webView = WebView(context)
        val html = generateReportHtml(sales)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                val printAdapter = webView.createPrintDocumentAdapter("Sales_Report")
                val jobName = "Sales_Report_${System.currentTimeMillis()}"

                printManager.print(
                    jobName,
                    printAdapter,
                    PrintAttributes.Builder().build()
                )
            }
        }

        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    private fun generateReportHtml(sales: List<SaleWithDetails>): String {
        val totalRevenue = sales.sumOf { it.sale.netAmount }
        val totalSalesCount = sales.size
        
        val rowsHtml = sales.joinToString("") { saleDetails ->
            val sale = saleDetails.sale
            val customerName = saleDetails.customer?.name ?: "Walk-in"
            val dateStr = dateFormatter.format(Date(sale.date))
            """
            <tr>
                <td>#${sale.id}</td>
                <td>$dateStr</td>
                <td>$customerName</td>
                <td>${sale.paymentMethod}</td>
                <td style="text-align: right;">${formatter.format(sale.netAmount)}</td>
            </tr>
            """.trimIndent()
        }

        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8">
            <title>Sales Report</title>
            <style>
                body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; padding: 20px; color: #333; }
                .header { text-align: center; margin-bottom: 30px; }
                .header h1 { margin: 0; font-size: 24px; color: #000; }
                .summary { margin-bottom: 20px; font-size: 16px; font-weight: bold; }
                table { width: 100%; border-collapse: collapse; margin-bottom: 20px; font-size: 14px; }
                th { text-align: left; padding: 10px; border-bottom: 2px solid #333; background-color: #f2f2f2; }
                td { padding: 8px 10px; border-bottom: 1px solid #ddd; }
            </style>
        </head>
        <body>
            <div class="header">
                <h1>Sales Report</h1>
                <p>Generated on ${dateFormatter.format(Date())}</p>
            </div>
            
            <div class="summary">
                <p>Total Sales: $totalSalesCount</p>
                <p>Total Revenue: ${formatter.format(totalRevenue)}</p>
            </div>

            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Date</th>
                        <th>Customer</th>
                        <th>Payment</th>
                        <th style="text-align: right;">Net Amount</th>
                    </tr>
                </thead>
                <tbody>
                    $rowsHtml
                </tbody>
            </table>
        </body>
        </html>
        """.trimIndent()
    }

    private fun saveFileToDownloads(context: Context, fileName: String, data: ByteArray) {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "text/csv")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
        } else {
            // Fallback for older Android versions (not needed here since MinSDK is 26, but good practice)
            resolver.insert(MediaStore.Files.getContentUri("external"), values)
        }

        if (uri != null) {
            try {
                val outputStream: OutputStream? = resolver.openOutputStream(uri)
                if (outputStream != null) {
                    outputStream.write(data)
                    outputStream.close()
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }

                Toast.makeText(context, "Report exported to Downloads folder", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Failed to save file: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Failed to access storage", Toast.LENGTH_SHORT).show()
        }
    }
}
