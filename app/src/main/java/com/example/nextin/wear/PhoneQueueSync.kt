package com.example.nextin.wear

import android.content.Context
import android.util.Log
import com.example.nextin.data.model.QueueSnapshot
import com.example.nextin.data.model.QueueStatus
import com.example.nextin.domain.queue.QueuePolicy
import com.example.nextin.ui.theme.ThemeSettings
import com.google.android.gms.tasks.Task
import com.google.android.gms.wearable.DataItem
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable

/** The phone is the source of truth, the watch only receives a summary. */
class PhoneQueueSync(context: Context) {
    private val appContext = context.applicationContext
    private val client = Wearable.getDataClient(appContext)
    private var lastPayload: String? = null

    //look through all entries and display the active or expired status one
    fun publish(snapshot: QueueSnapshot, customerUid: String, serverOffsetMillis: Long = 0L): Task<DataItem>? {
        val entry = snapshot.entries.firstOrNull {
            it.customerUid == customerUid && it.status in setOf(
                QueueStatus.WAITING, QueueStatus.CALLED, QueueStatus.EXPIRED
            )
        }
        val business = snapshot.businesses.firstOrNull { it.id == entry?.businessId }
        //counts waiting customers before selected customer at the business
        val ahead = if (entry == null) 0 else snapshot.entries.count {
            it.businessId == entry.businessId && it.status == QueueStatus.WAITING &&
                (it.joinedAtMillis < entry.joinedAtMillis ||
                    (it.joinedAtMillis == entry.joinedAtMillis && it.id < entry.id))
        }
        val status = entry?.status?.name ?: "NONE"
        val name = business?.name ?: ""
        val waitMinutes = if (entry != null && business != null && entry.status == QueueStatus.WAITING) {
            QueuePolicy.estimatedWaitMinutes(business, snapshot.entries, entry.partySize, entry.id) ?: -1
        } else -1
        val deadline = if (entry?.calledAtMillis != null && business != null) {
            entry.calledAtMillis + business.settings.gracePeriodMinutes * 60_000L - serverOffsetMillis
        } else 0L
        val confirmed = entry?.confirmedArrival == true
        val colourBlind = ThemeSettings.get(appContext).colourBlind.value
        val payload = "$status|$name|$ahead|${entry?.id.orEmpty()}|$waitMinutes|${deadline / 1000}|$confirmed|$colourBlind"
        if (payload == lastPayload) return null
        lastPayload = payload

        //phone sending info
        val request = PutDataMapRequest.create("/nextin/queue-status").apply {
            dataMap.putString("status", status)
            dataMap.putString("business", name)
            dataMap.putInt("ahead", ahead)
            dataMap.putLong("updatedAt", System.currentTimeMillis())
            dataMap.putString("entryId", entry?.id.orEmpty())
            dataMap.putInt("waitMinutes", waitMinutes)
            dataMap.putLong("deadline", deadline)
            dataMap.putLong("remaining", if (deadline > 0L) (deadline - System.currentTimeMillis()).coerceAtLeast(0L) else 0L)
            dataMap.putBoolean("confirmed", confirmed)
            dataMap.putInt("graceMinutes", business?.settings?.gracePeriodMinutes ?: 0)
            dataMap.putBoolean("colourBlind", colourBlind)
        }.asPutDataRequest().setUrgent()
        return client.putDataItem(request).addOnFailureListener { error ->
            lastPayload = null //to avoid repeatedly sending identical info
            Log.w("NextInWearSync", "Unable to sync queue status", error)
        }
    }
}
