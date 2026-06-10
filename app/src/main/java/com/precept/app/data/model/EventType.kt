package com.precept.app.data.model

import androidx.compose.ui.graphics.Color

enum class EventType(
    val displayName: String,
    val icon: String,
    val resetsStreak: Boolean,
    val color: Color
) {
    SUCCESS("成功禁欲", "✓", false, Color(0xFF2D6A4F)),
    RELAPSE("自慰/破戒", "✗", true, Color(0xFFDC2626)),
    WET_DREAM("遗精", "☽", false, Color(0xFF3B82F6)),
    PORNO("看黄", "⊙", true, Color(0xFFF97316)),
    URGE("欲望来袭", "↑", false, Color(0xFFEAB308)),
    EXERCISE("运动", "⊕", false, Color(0xFF8B5CF6)),
    CUSTOM("自定义", "✎", false, Color(0xFF9CA3AF));

    companion object {
        private const val CUSTOM_PREFIX = "CUSTOM:"

        fun fromName(name: String): EventType =
            entries.find { it.name == name } ?: CUSTOM

        fun getCustomName(eventTypeStr: String): String? {
            return if (eventTypeStr.startsWith(CUSTOM_PREFIX)) {
                eventTypeStr.removePrefix(CUSTOM_PREFIX)
            } else {
                null
            }
        }

        fun toStorageString(type: EventType, customName: String? = null): String {
            return if (type == CUSTOM && !customName.isNullOrBlank()) {
                "$CUSTOM_PREFIX$customName"
            } else {
                type.name
            }
        }
    }
}