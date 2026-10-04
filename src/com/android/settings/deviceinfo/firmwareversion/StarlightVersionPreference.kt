/*
 * SPDX-FileCopyrightText: 2026 Project Starlight
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.deviceinfo.firmwareversion

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.SystemProperties
import androidx.preference.Preference
import com.android.settings.R
import com.android.settingslib.metadata.PreferenceMetadata
import com.android.settingslib.metadata.PreferenceSummaryProvider
import com.android.settingslib.preference.PreferenceBinding

class StarlightVersionPreference :
    PreferenceMetadata,
    PreferenceSummaryProvider,
    PreferenceBinding {

    private var cachedVersion: String? = null

    companion object {
        private const val VERSION_PROPERTY = "ro.starlight.version"
        private const val DEVICE_PROPERTY = "ro.starlight.device"
        private const val BUILD_DATE_PROPERTY = "ro.starlight.build.date"
        private const val VERSION_PREFIX = "Starlight-"
    }

    override val key: String
        get() = "starlight_version"

    override val purpose: Int
        get() = R.string.starlight_version

    override val title: Int
        get() = R.string.starlight_version

    override val indexable
        get() = false

    override fun intent(context: Context): Intent? =
        Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/RainyStarlight"))

    override fun getSummary(context: Context): CharSequence? =
        cachedVersion
            ?: context.getVersion()?.also { cachedVersion = it }
            ?: context.getString(R.string.device_info_default)

    private fun Context.getVersion(): String? {
        val fullVersion = SystemProperties.get(VERSION_PROPERTY, "")
        val device = SystemProperties.get(DEVICE_PROPERTY, "")
        val buildDate = SystemProperties.get(BUILD_DATE_PROPERTY, "")
        if (device.isEmpty() || buildDate.isEmpty()) return null

        val prefix = VERSION_PREFIX + device + "-"
        val suffix = "-" + buildDate
        if (!fullVersion.startsWith(prefix) || !fullVersion.endsWith(suffix)) return null

        val version = fullVersion.removePrefix(prefix).removeSuffix(suffix)
        val platformVersion = version.substringBeforeLast('-', "")
        val buildType = version.substringAfterLast('-', "")
        if (platformVersion.isEmpty() || buildType.isEmpty()) return null

        return "$platformVersion | $device | $buildType | $buildDate"
    }

    override fun bind(preference: Preference, metadata: PreferenceMetadata) {
        super.bind(preference, metadata)
        preference.isCopyingEnabled = true
    }
}
