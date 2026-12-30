package com.example.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.model.CompletedOrder
import com.example.model.PaymentMethod
import com.example.model.formatMoney
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Uses Android's built-in PrintManager to print a clean thermal-style HTML receipt.
 * Requires no additional runtime permissions.
 */
object ReceiptPrinter {
    private var activeWebView: WebView? = null

    fun printReceipt(
        context: Context,
        order: CompletedOrder,
        storeAddress: String,
        storeGstin: String,
        storePhone: String,
    ): Boolean {
        return runCatching {
            val webView = WebView(context)
            activeWebView = webView
            webView.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): Boolean = false

                override fun onPageFinished(view: WebView?, url: String?) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                        ?: return
                    val jobName = "FreshMart_Receipt_${order.orderNumber}"
                    val adapter = webView.createPrintDocumentAdapter(jobName)
                    val attributes = PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A5)
                        .build()
                    printManager.print(jobName, adapter, attributes)
                    activeWebView = null
                }
            }
            val html = buildReceiptHtml(order, storeAddress, storeGstin, storePhone)
            webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
            true
        }.getOrDefault(false)
    }

    private fun escapeHtml(text: String): String =
        text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")

    private fun buildReceiptHtml(
        order: CompletedOrder,
        storeAddress: String,
        storeGstin: String,
        storePhone: String,
    ): String {
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Date(order.timestampMillis))

        val itemRows = order.items.joinToString("\n") { item ->
            """
            <tr>
                <td class="name">${escapeHtml(item.product.name)}<div class="sub">${escapeHtml(item.product.unitLabel)}</div></td>
                <td class="num">${item.quantity}</td>
                <td class="num">${formatMoney(item.product.price)}</td>
                <td class="num bold">${formatMoney(item.lineTotal)}</td>
            </tr>
            """.trimIndent()
        }

        val discountRow = if (order.discountAmount > 0.0) {
            """<tr><td>Discount (${escapeHtml(order.discountLabel)})</td><td class="num">-${formatMoney(order.discountAmount)}</td></tr>"""
        } else {
            ""
        }

        val cashRows = if (order.paymentMethod == PaymentMethod.CASH) {
            """
            <tr><td>Amount Received</td><td class="num">${formatMoney(order.amountReceived)}</td></tr>
            <tr><td>Change Returned</td><td class="num bold">${formatMoney(order.changeDue)}</td></tr>
            """.trimIndent()
        } else {
            ""
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8" />
              <style>
                body { font-family: monospace; color: #1E1B18; max-width: 340px; margin: 0 auto; padding: 16px; }
                .center { text-align: center; }
                h1 { margin: 0; font-size: 22px; letter-spacing: 0.5px; }
                .muted { color: #67625A; font-size: 11px; margin: 2px 0; }
                .hr { border-top: 1px dashed #1E1B18; margin: 12px 0; }
                table { width: 100%; border-collapse: collapse; font-size: 12px; }
                th { text-align: left; border-bottom: 1px solid #1E1B18; padding: 6px 0; font-size: 11px; }
                th.num, td.num { text-align: right; white-space: nowrap; }
                td { padding: 6px 0; vertical-align: top; }
                .sub { font-size: 10px; color: #67625A; }
                .bold { font-weight: bold; }
                .total-row td { font-size: 16px; font-weight: bold; border-top: 2px solid #1E1B18; border-bottom: 2px solid #1E1B18; padding: 8px 0; }
              </style>
            </head>
            <body>
              <div class="center">
                <h1>${escapeHtml(order.storeName)}</h1>
                <p class="muted">${escapeHtml(storeAddress)}</p>
                <p class="muted">${escapeHtml(storeGstin)} | ${escapeHtml(storePhone)}</p>
              </div>
              <div class="hr"></div>
              <table>
                <tr><td>Order: <b>#${escapeHtml(order.orderNumber)}</b></td><td class="num">${escapeHtml(dateStr)}</td></tr>
                <tr><td>Cashier: ${escapeHtml(order.cashierName)}</td><td class="num">Mode: <b>${order.paymentMethod.label}</b></td></tr>
              </table>
              <div class="hr"></div>
              <table>
                <thead>
                  <tr><th>Item</th><th class="num">Qty</th><th class="num">Price</th><th class="num">Amt</th></tr>
                </thead>
                <tbody>
                  $itemRows
                </tbody>
              </table>
              <div class="hr"></div>
              <table>
                <tr><td>Subtotal</td><td class="num">${formatMoney(order.subtotal)}</td></tr>
                $discountRow
                <tr><td>GST (${order.gstPercent.toInt()}%)</td><td class="num">${formatMoney(order.gstAmount)}</td></tr>
                <tr class="total-row"><td>GRAND TOTAL</td><td class="num">${formatMoney(order.total)}</td></tr>
                $cashRows
              </table>
              <div class="hr"></div>
              <div class="center">
                <p class="bold" style="font-size:12px;margin:4px 0;">Thank you for shopping with us!</p>
                <p class="muted">Please retain this receipt for exchange within 7 days.</p>
              </div>
            </body>
            </html>
        """.trimIndent()
    }
}
