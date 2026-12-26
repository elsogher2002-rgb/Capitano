package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

object SponsorAdHelper {
    const val OFFICIAL_SPONSOR_AD_URL = "https://asiafilm.org/4/dcf9b228728a274f247d818c148f81ea"

    const val SOURCE_MAIN_MENU = "MAIN_MENU"
    const val SOURCE_POST_MATCH = "POST_MATCH"
    const val SOURCE_LOW_FUNDS = "LOW_FUNDS"
    const val SOURCE_QUICK_SIM = "QUICK_SIM"
    const val SOURCE_SKIP_MATCH = "SKIP_MATCH"

    fun openSponsorAdInNewPage(context: Context): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(OFFICIAL_SPONSOR_AD_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}
