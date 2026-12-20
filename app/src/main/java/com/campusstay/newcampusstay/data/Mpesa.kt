package com.campusstay.newcampusstay.data

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Real M-Pesa STK push through the Campus Stay server (Safaricom Daraja).
 * Set the server address in res/values/mpesa.xml (mpesa_server_url). Empty = demo payments.
 */
object Mpesa {
    fun serverUrl(ctx: Context): String {
        val id = ctx.resources.getIdentifier("mpesa_server_url", "string", ctx.packageName)
        return if (id == 0) "" else ctx.getString(id).trim().trimEnd('/')
    }

    fun enabled(ctx: Context) = Cloud.ready && Cloud.signedIn && serverUrl(ctx).isNotEmpty()

    /** Asks the server to send the M-Pesa prompt. Returns the checkout id to watch. */
    suspend fun startPush(ctx: Context, phoneDigits: String, amount: Int, reference: String, listingId: Int): Result<String> = runCatching {
        val token = FirebaseAuth.getInstance().currentUser?.getIdToken(false)?.await()?.token ?: error("Please sign in again.")
        withContext(Dispatchers.IO) {
            val conn = (URL("${serverUrl(ctx)}/mpesa/stk").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"; doOutput = true; connectTimeout = 15_000; readTimeout = 45_000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $token")
            }
            val body = JSONObject().put("phone", "254$phoneDigits").put("amount", amount).put("reference", reference)
                .put("description", "Campus Stay").put("listingId", listingId).toString()
            conn.outputStream.use { it.write(body.toByteArray()) }
            val ok = conn.responseCode in 200..299
            val text = (if (ok) conn.inputStream else conn.errorStream)?.bufferedReader()?.readText().orEmpty()
            val json = runCatching { JSONObject(text) }.getOrNull()
            if (!ok) error(json?.optString("error")?.takeIf { it.isNotBlank() } ?: "M-Pesa didn't respond (${conn.responseCode}).")
            json?.optString("checkoutId")?.takeIf { it.isNotBlank() } ?: error("M-Pesa didn't return a checkout id.")
        }
    }

    /** Calls back once the payment is paid (with the M-Pesa receipt) or failed (with the reason). */
    fun watch(checkoutId: String, onPaid: (receipt: String) -> Unit, onFailed: (String) -> Unit): ListenerRegistration =
        FirebaseFirestore.getInstance().collection("payments").document(checkoutId).addSnapshotListener { snap, _ ->
            when (snap?.getString("status")) {
                "paid" -> onPaid(snap.getString("receipt") ?: checkoutId)
                "failed" -> onFailed(
                    when (snap.getLong("resultCode")?.toInt()) {
                        1032 -> "You cancelled the M-Pesa prompt."
                        1 -> "Not enough money in M-Pesa."
                        2001 -> "Wrong M-Pesa PIN."
                        1037 -> "The prompt timed out. Make sure your phone is on."
                        else -> snap.getString("resultMessage") ?: "Payment didn't go through."
                    },
                )
            }
        }
}
