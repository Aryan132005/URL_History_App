package com.orufy.urlhistoryapp.utils

import android.util.Patterns
import android.webkit.URLUtil

object UrlValidator {
    fun isValidUrl(url: String): Boolean {
        return URLUtil.isValidUrl(url) && Patterns.WEB_URL.matcher(url).matches()
    }

    fun formatUrl(url: String): String {
        var formattedUrl = url.trim()
        if (!formattedUrl.startsWith("http://") && !formattedUrl.startsWith("https://")) {
            formattedUrl = "https://$formattedUrl"
        }
        return formattedUrl
    }

    fun validateAndFormatUrl(input: String): Result<String> {
        val trimmedInput = input.trim()
        if (trimmedInput.isEmpty()) {
            return Result.failure(Exception("Please enter a URL"))
        }
        val formattedUrl = formatUrl(trimmedInput)
        return if (isValidUrl(formattedUrl)) {
            Result.success(formattedUrl)
        } else {
            Result.failure(Exception("Please enter a valid URL"))
        }
    }
}