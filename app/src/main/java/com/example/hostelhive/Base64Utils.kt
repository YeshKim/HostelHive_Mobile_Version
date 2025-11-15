package com.example.hostelhive

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64

object Base64Utils {

    /**
     * Convert base64 string to Bitmap
     * Handles data:image/jpeg;base64, prefix
     */
    fun base64ToBitmap(base64String: String): Bitmap? {
        return try {
            // Remove the data:image/jpeg;base64, prefix if it exists
            val cleanBase64 = if (base64String.contains(",")) {
                base64String.split(",")[1]
            } else {
                base64String
            }

            // Decode base64 string to byte array
            val decodedBytes = Base64.decode(cleanBase64, Base64.DEFAULT)

            // Convert byte array to Bitmap
            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get first image from base64 list
     */
    fun getFirstImageBitmap(imagesBase64: List<String>?): Bitmap? {
        return if (imagesBase64.isNullOrEmpty()) {
            null
        } else {
            base64ToBitmap(imagesBase64[0])
        }
    }
}