package dev.linkwall.wallpaper

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SlotStore(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val _slots = MutableStateFlow(load())
    val slots: StateFlow<WallpaperSlots> = _slots.asStateFlow()

    fun assign(target: ApplyTarget, videoName: String) = change { it.assign(target, videoName) }

    fun reserveForRule(target: ApplyTarget, videoName: String) = change { it.reservedForRule(target, videoName) }

    fun remove(videoName: String) = change { it.without(videoName) }

    private fun change(transform: (WallpaperSlots) -> WallpaperSlots) {
        _slots.update(transform)
        preferences.edit {
            WallpaperSlot.entries.forEach { putString(it.name, _slots.value.assigned(it)) }
        }
    }

    private fun load(): WallpaperSlots = WallpaperSlots(
        WallpaperSlot.entries.mapNotNull { slot -> preferences.getString(slot.name, null)?.let { slot to it } }.toMap(),
    )

    private companion object {
        const val FILE_NAME = "wallpaper_slots"
    }
}
