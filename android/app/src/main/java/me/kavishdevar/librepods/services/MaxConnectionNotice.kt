package me.kavishdevar.librepods.services

/** Accessed on the main thread by the island and the Bluetooth receiver. */
internal class MaxConnectionNotice {
    private var shownFor: String? = null

    fun tryShow(address: String, isMax: Boolean): Boolean {
        // The first wear event can arrive before model identification.
        // Remember it, but only suppress subsequent notices on Max.
        if (address.isBlank()) return !isMax
        if (isMax && address == shownFor) return false
        shownFor = address
        return true
    }

    fun disconnected(address: String) {
        if (address == shownFor) shownFor = null
    }
}
