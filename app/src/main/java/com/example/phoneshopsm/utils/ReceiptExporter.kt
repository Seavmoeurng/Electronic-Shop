package com.example.phoneshopsm.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Picture
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.phoneshopsm.data.local.entity.SaleWithDetails
import java.io.OutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReceiptExporter {

    fun generateHtml(saleDetails: SaleWithDetails, merchantName: String = ""): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        val dateFormatter = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.US)
        val displayMerchantName = merchantName.ifBlank { "Phone & Laptop Shop" }
        
        val itemsHtml = saleDetails.items.joinToString("") { item ->
            """
            <tr>
                <td style="padding: 4px 0;">
                    <div style="color: #FFF9F0; font-size: 14px;">${item.product?.name ?: "Unknown"}</div>
                    <div style="color: #B58E64; font-size: 10px;">@${formatter.format(item.saleItem.unitPrice)} each</div>
                </td>
                <td style="padding: 4px 0; color: #FFF9F0; font-size: 14px; text-align: center; vertical-align: top; padding-top: 6px;">x${item.saleItem.quantity}</td>
                <td style="padding: 4px 0; color: #FFF9F0; font-size: 14px; text-align: right; vertical-align: top; padding-top: 6px;">${formatter.format(item.saleItem.total)}</td>
            </tr>
            """.trimIndent()
        }

        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8">
            <title>Receipt ${saleDetails.sale.id}</title>
            <style>
                body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; background-color: #FFF9F0; padding: 0; margin: 0; color: #5A3E2B; width: 350px; margin: auto; }
                .receipt-container { background-color: #FFF9F0; padding: 0 0 20px 0; border: 1px solid #ddd; }
                .header { background-color: #2E1A11; text-align: center; padding: 20px 10px; margin-bottom: 20px; }
                .header h1 { margin: 0 0 5px 0; font-size: 24px; color: #E5C07B; }
                .header p { margin: 2px 0; color: #B58E64; font-size: 12px; }
                .info { margin: 0 20px 20px 20px; font-size: 14px; }
                .info-row { display: flex; justify-content: space-between; margin-bottom: 5px; }
                .info-row span:first-child { font-weight: bold; }
                .items-table { background-color: #2E1A11; margin: 0 10px 20px 10px; padding: 10px; }
                table { width: 100%; border-collapse: collapse; }
                th { color: #E5C07B; font-size: 14px; text-align: left; padding-bottom: 5px; }
                th.center { text-align: center; }
                th.right { text-align: right; }
                .dotted-line { border-bottom: 1px dashed #B58E64; margin: 5px 0 10px 0; }
                .totals { margin: 0 20px; }
                .total-row { display: flex; justify-content: space-between; margin-bottom: 5px; font-size: 14px; color: #B58E64; }
                .total-box { background-color: #2E1A11; border-radius: 4px; display: flex; justify-content: space-between; padding: 10px; margin: 10px 0; color: #E5C07B; font-weight: bold; font-size: 18px; }
                .change-row { color: #43A047; }
                .solid-line { border-bottom: 1px solid #5A3E2B; margin: 15px 20px; }
                .footer { text-align: center; font-size: 12px; color: #5A3E2B; margin: 0 20px; }
                .footer-bold { font-weight: bold; font-size: 14px; margin-bottom: 5px; }
                .footer-tiny { font-size: 10px; margin-top: 5px; }
            </style>
        </head>
        <body>
            <div class="receipt-container">
                <div class="header">
                    <h1>$displayMerchantName</h1>
                    <p>ហាងលក់ទូរស័ព្ទ • Phnom Penh</p>
                    <p>Tel: 012-333-444 | @PhoneShopKH</p>
                </div>
                
                <div class="info">
                    <div class="info-row"><span>Invoice #:</span> <span>INV-${"%06d".format(saleDetails.sale.id)}</span></div>
                    <div class="info-row"><span>Date:</span> <span>${dateFormatter.format(Date(saleDetails.sale.date))}</span></div>
                    <div class="info-row"><span>Payment:</span> <span>${saleDetails.sale.paymentMethod}</span></div>
                </div>

                <div class="items-table">
                    <table>
                        <thead>
                            <tr>
                                <th>ផលិតផល / Item</th>
                                <th class="center" style="width: 40px;">Qty</th>
                                <th class="right" style="width: 70px;">Amount</th>
                            </tr>
                        </thead>
                    </table>
                    <div class="dotted-line"></div>
                    <table>
                        <tbody>
                            $itemsHtml
                        </tbody>
                    </table>
                </div>

                <div class="totals">
                    <div class="total-row"><span>Subtotal:</span> <span>${formatter.format(saleDetails.sale.totalAmount)}</span></div>
                    ${if (saleDetails.sale.discount > 0) "<div class=\"total-row\"><span>Discount:</span> <span>-${formatter.format(saleDetails.sale.discount)}</span></div>" else ""}
                    
                    <div class="total-box"><span>TOTAL:</span> <span>${formatter.format(saleDetails.sale.netAmount)}</span></div>
                    
                    <div class="total-row"><span>Paid (${saleDetails.sale.paymentMethod}):</span> <span>${formatter.format(saleDetails.sale.netAmount)}</span></div>
                    <div class="total-row change-row"><span>Change / ប្រាក់អាប់:</span> <span>$0.00</span></div>
                </div>

                <div class="solid-line"></div>

                <div class="footer">
                    <div class="footer-bold">✦ អរគុណ! សូមអញ្ជើញមកម្តងទៀត ✦</div>
                    <div>Thank you for choosing $displayMerchantName</div>
                    <div class="footer-tiny">POS v1.0 • Powered by Jetpack Compose</div>
                </div>
            </div>
        </body>
        </html>
        """.trimIndent()
    }


    fun printToPdf(context: Context, saleDetails: SaleWithDetails, merchantName: String = "") {
        val webView = WebView(context)
        val html = generateHtml(saleDetails, merchantName)
        
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                val printAdapter = webView.createPrintDocumentAdapter("Receipt_${saleDetails.sale.id}")
                val jobName = "Receipt_${saleDetails.sale.id}_Document"
                
                printManager.print(
                    jobName,
                    printAdapter,
                    PrintAttributes.Builder().build()
                )
            }
        }
        
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    fun saveAsImage(context: Context, saleDetails: SaleWithDetails, merchantName: String = "") {
        val webView = WebView(context)
        val html = generateHtml(saleDetails, merchantName)

        // Give it an arbitrary large size so it renders fully
        webView.layout(0, 0, 800, 1200)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                // Short delay to ensure rendering completes
                view.postDelayed({
                    try {
                        val picture: Picture = view.capturePicture()
                        if (picture.width > 0 && picture.height > 0) {
                            val bitmap = Bitmap.createBitmap(picture.width, picture.height, Bitmap.Config.ARGB_8888)
                            val canvas = Canvas(bitmap)
                            canvas.drawColor(android.graphics.Color.WHITE)
                            picture.draw(canvas)
                            
                            saveBitmapToGallery(context, bitmap, "Receipt_${saleDetails.sale.id}")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(context, "Failed to save image", Toast.LENGTH_SHORT).show()
                    }
                }, 500)
            }
        }

        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    private fun saveBitmapToGallery(context: Context, bitmap: Bitmap, title: String) {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "$title.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/PhoneShop")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)

        if (uri != null) {
            try {
                val outputStream: OutputStream? = resolver.openOutputStream(uri)
                if (outputStream != null) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                    outputStream.close()
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
                
                Toast.makeText(context, "Receipt saved to Pictures/PhoneShop", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Error saving receipt", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Failed to access MediaStore", Toast.LENGTH_SHORT).show()
        }
    }
}
