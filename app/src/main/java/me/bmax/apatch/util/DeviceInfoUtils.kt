package me.bmax.apatch.util

import android.os.Build
import android.util.Log

fun getSELinuxStatus(): String {
    val shell = getRootShell()
    val list = ArrayList<String>()
    val result = shell.newJob().add("getenforce").to(list, list).exec()
    val output = result.out.joinToString("\n").trim()

    return if (result.isSuccess) output
    else if (output.endsWith("Permission denied")) "Enforcing"
    else "Unknown"
}

private fun getSystemProperty(key: String): Boolean {
    try {
        val c = Class.forName("android.os.SystemProperties")
        val get = c.getMethod(
            "getBoolean",
            String::class.java,
            Boolean::class.javaPrimitiveType
        )
        return get.invoke(c, key, false) as Boolean
    } catch (e: Exception) {
        Log.e("APatch", "[DeviceUtils] Failed to get system property: ", e)
    }
    return false
}

// Check to see if device supports A/B (seamless) system updates
fun isABDevice(): Boolean {
    return getSystemProperty("ro.build.ab_update")
}

fun getSystemVersion(): String {
    return "${Build.VERSION.RELEASE} ${if (Build.VERSION.PREVIEW_SDK_INT != 0) "Preview" else ""} (API ${Build.VERSION.SDK_INT})"
}

private fun getSystemPropertyString(key: String): String? {
    try {
        val c = Class.forName("android.os.SystemProperties")
        val get = c.getMethod("get", String::class.java)
        return (get.invoke(c, key) as? String)?.trim()?.takeIf { it.isNotEmpty() }
    } catch (e: Exception) {
        Log.e("APatch", "[DeviceUtils] Failed to get system property: $key", e)
    }
    return null
}

/**
 * The Android release the device runs, e.g. "15".
 */
fun getAndroidVersion(): String = Build.VERSION.RELEASE

/**
 * The Android security patch level, e.g. "2026-10-01".
 */
fun getSecurityPatch(): String = Build.VERSION.SECURITY_PATCH.orEmpty()

/**
 * The ROM (OS) version reported by the running system, e.g. HyperOS
 * "3.0.307.0.VKHCNXM" or MIUI "14.0.5.0.TKHCNXM".
 *
 * Falls back to the ROM build id on devices that expose none of the
 * vendor properties, and returns an empty string when nothing is known.
 */
fun getOsVersion(): String {
    listOf(
        "ro.mi.os.version.incremental",
        "ro.mi.os.version.name"
    ).mapNotNull { key ->
        getSystemPropertyString(key)
            ?.removePrefix("HyperOS")
            ?.removePrefix("OS")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }.maxByOrNull { it.length }?.let { return it }

    // MIUI
    getSystemPropertyString("ro.miui.ui.version.name")?.let { name ->
        val code = getSystemPropertyString("ro.miui.ui.version.code")
        return if (code.isNullOrEmpty()) name else "$name.$code"
    }

    // Generic ROM
    return getSystemPropertyString("ro.build.display.id").orEmpty()
}

fun getDeviceInfo(): String {
    var manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
    if (!Build.BRAND.equals(Build.MANUFACTURER, ignoreCase = true)) {
        manufacturer += " " + Build.BRAND.replaceFirstChar { it.uppercase() }
    }
    return "$manufacturer ${Build.MODEL} "
}
