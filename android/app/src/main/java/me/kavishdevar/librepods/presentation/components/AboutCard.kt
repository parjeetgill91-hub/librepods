/*
    LibrePods - AirPods liberated from Apple’s ecosystem
    Copyright (C) 2025 LibrePods contributors

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>.
*/

@file:OptIn(ExperimentalEncodingApi::class)

package me.kavishdevar.librepods.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.data.Capability
import me.kavishdevar.librepods.presentation.theme.DesignSystem
import me.kavishdevar.librepods.presentation.theme.LocalDesignSystem
import kotlin.io.encoding.ExperimentalEncodingApi

@Composable
fun AboutCard(
    modelName: String,
    actualModel: String,
    serialNumbers: List<String>,
    version: String?,
    capabilities: Set<Capability>,
    isConnected: Boolean,
    navigateToVersion: () -> Unit
) {
    val serialNumbers = when (LocalDesignSystem.current) {
        DesignSystem.Apple -> listOf(
            serialNumbers[0],
            "􀀛 ${serialNumbers[1]}",
            "􀀧 ${serialNumbers[2]}"
        )

        DesignSystem.Material -> listOf(
            serialNumbers[0],
            stringResource(R.string.left) + " " + serialNumbers[1],
            stringResource(R.string.right) + " " + serialNumbers[2],
        )
    }

    val serialNumber = remember { mutableIntStateOf(0) }

    StyledList (title = stringResource(R.string.about)) {
        StyledListItem(
            name = stringResource(R.string.model_name),
            description = modelName
        )

        StyledListItem(
            name = stringResource(R.string.model_number),
            description = actualModel
        )

        StyledListItem (
            name = stringResource(R.string.serial_number),
            description = serialNumbers[serialNumber.intValue],
            onClick = { serialNumber.intValue = (serialNumber.intValue + 1) % serialNumbers.size }
        )

        StyledListItem(
            name = stringResource(R.string.version),
            description = version,
            onClick = navigateToVersion,
        )
    }

    val supportedFeatures = buildList {
        if (Capability.LISTENING_MODE in capabilities) add("Noise control")
        if (Capability.STEM_CONFIG in capabilities) add("Stem press controls")
        if (Capability.SWIPE_FOR_VOLUME in capabilities) add("Stem volume swipe")
        if (Capability.HEAD_GESTURES in capabilities) add("Head gestures")
        if (Capability.CONVERSATION_AWARENESS in capabilities) add("Conversation Awareness")
        if (Capability.ADAPTIVE_AUDIO in capabilities) add("Adaptive Audio")
        if (Capability.ADAPTIVE_VOLUME in capabilities) add("Adaptive Volume")
        if (Capability.SLEEP_DETECTION in capabilities) add("Sleep detection")
        if (Capability.HEARING_AID in capabilities) add("Hearing Aid controls")
        if (Capability.HRM in capabilities) add("Heart rate sensor")
    }
    StyledList(
        title = stringResource(R.string.device_compatibility),
        description = stringResource(R.string.device_compatibility_description)
    ) {
        StyledListItem(
            name = stringResource(R.string.connection_status),
            description = stringResource(
                if (isConnected) R.string.airpods_connection_ready
                else R.string.airpods_connection_not_ready
            )
        )
        StyledListItem(
            name = stringResource(R.string.model_features),
            description = supportedFeatures.ifEmpty { listOf(stringResource(R.string.no_model_features_detected)) }
                .joinToString(" · ")
        )
    }
}
