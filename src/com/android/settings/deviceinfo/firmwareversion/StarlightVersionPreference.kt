/*
 * SPDX-FileCopyrightText: 2026 itsaschoolbus
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.deviceinfo.firmwareversion

import android.content.Context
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

    private var version: String? = null

    companion object {
        private const val VERSION_PROPERTY = "ro.custom.version"
        private const val DEVICE_PROPERTY = "ro.custom.device"
        private const val BUILD_DATE_PROPERTY = "ro.custom.build.date"
        private const val VERSION_PREFIX = "PixelOS_"
    }

    override val key: String
        get() = "starlight_version"

    override val purpose: Int
        get() = R.string.starlight_version

    override val title: Int
        get() = R.string.starlight_version

    override val indexable
        get() = false

    override fun getSummary(context: Context): CharSequence? =
        version
            ?: context.getVersion()?.also { version = it }
            ?: context.getString(R.string.device_info_default)

    private fun Context.getVersion(): String? {
        val fullVersion = SystemProperties.get(VERSION_PROPERTY, "")
        val device = SystemProperties.get(DEVICE_PROPERTY, "")
        val buildDate = SystemProperties.get(BUILD_DATE_PROPERTY, "")
        if (device.isEmpty() || buildDate.isEmpty()) return null

        val prefix = VERSION_PREFIX + device + "-"
        val suffix = "-" + buildDate
        if (!fullVersion.startsWith(prefix) || !fullVersion.endsWith(suffix)) return null

        val platformVersion =
            fullVersion.substring(prefix.length, fullVersion.length - suffix.length)
        if (platformVersion.isEmpty()) return null

        return "$platformVersion | $device | いちか | $buildDate"
    }

    override fun bind(preference: Preference, metadata: PreferenceMetadata) {
        super.bind(preference, metadata)
        preference.isCopyingEnabled = true
    }
}
