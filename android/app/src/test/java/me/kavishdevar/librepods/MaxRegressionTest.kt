package me.kavishdevar.librepods

import android.content.SharedPreferences
import java.lang.reflect.Proxy
import me.kavishdevar.librepods.bluetooth.BLEManager
import me.kavishdevar.librepods.data.AirPodsMax1
import me.kavishdevar.librepods.data.AirPodsMax2
import me.kavishdevar.librepods.data.AirPodsNotifications
import me.kavishdevar.librepods.data.MaxAppearance
import me.kavishdevar.librepods.data.airPodsMaxArtworkRes
import me.kavishdevar.librepods.services.MaxConnectionNotice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MaxRegressionTest {
    @Test
    fun maxNeverReportsACaseRegardlessOfProximityByte() {
        for (model in listOf(0x0A20, 0x1F20, 0x2D20)) {
            for (lid in 0..255) assertNull(BLEManager.caseLidOpen(model, lid))
        }
    }

    @Test
    fun proStillReportsLidTransitions() {
        assertEquals(true, BLEManager.caseLidOpen(0x1420, 0x03))
        assertEquals(false, BLEManager.caseLidOpen(0x1420, 0x0B))
    }

    @Test
    fun removingAndWearingDoesNotRepeatTheConnectedNotice() {
        val notice = MaxConnectionNotice()
        assertTrue(notice.tryShow("A", isMax = true))
        repeat(10) { assertFalse(notice.tryShow("A", isMax = true)) }
        notice.disconnected("B")
        assertFalse(notice.tryShow("A", isMax = true))
        notice.disconnected("A")
        assertTrue(notice.tryShow("A", isMax = true))
        assertTrue(notice.tryShow("B", isMax = true))
    }

    @Test
    fun handlesLateIdentificationWithoutSuppressingEarbuds() {
        val notice = MaxConnectionNotice()
        assertTrue(notice.tryShow("A", isMax = false))
        assertFalse(notice.tryShow("A", isMax = true))
        repeat(3) { assertTrue(notice.tryShow("B", isMax = false)) }
    }

    @Test
    fun blueOverridesMissingUnknownOrConflictingReports() {
        for (detected in listOf(null, "Unknown (0xff)", "Midnight")) {
            val color = MaxAppearance.BLUE.resolve(detected)
            assertEquals("Blue", color)
            assertEquals(R.drawable.airpods_max_skyblue, airPodsMaxArtworkRes(color, 0))
        }
        assertEquals("Midnight", MaxAppearance.AUTO.resolve("Midnight"))
        assertNull(MaxAppearance.AUTO.resolve("Unknown (0xff)"))
    }

    @Test
    fun blueA3454ResolvesAutomaticallyWithoutChangingOtherModels() {
        val color = MaxAppearance.AUTO.resolve(BLEManager.colorName(0x2D20, 0x14))
        assertEquals("Blue", color)
        assertEquals(R.drawable.airpods_max_skyblue, airPodsMaxArtworkRes(color, 0))
        assertEquals("Unknown (0x14)", BLEManager.colorName(0x1F20, 0x14))
        assertEquals("Unknown (0x14)", BLEManager.colorName(0x0A20, 0x14))
        assertNull(MaxAppearance.AUTO.resolve(BLEManager.colorName(0x2D20, 0xFF)))
    }

    @Test
    fun manualChoiceIsPerDeviceAndSurvivesReload() {
        val stored = mutableMapOf("mac_address" to "A")
        val prefs = Proxy.newProxyInstance(
            javaClass.classLoader, arrayOf(SharedPreferences::class.java)
        ) { _, method, args ->
            check(method.name == "getString")
            stored[args[0]] ?: args[1]
        } as SharedPreferences
        val max = AirPodsMax2()
        val default = if (BuildConfig.DEFAULT_BLUE_MAX2) MaxAppearance.BLUE else MaxAppearance.AUTO
        assertEquals(default, MaxAppearance.choice(prefs, max))
        stored[MaxAppearance.key(prefs, MaxAppearance.CHOICE, max)] = "MIDNIGHT"
        assertEquals(MaxAppearance.MIDNIGHT, MaxAppearance.choice(prefs, AirPodsMax2()))
        assertEquals(MaxAppearance.AUTO, MaxAppearance.choice(prefs, AirPodsMax1()))
        stored["mac_address"] = "B"
        assertEquals(default, MaxAppearance.choice(prefs, max))
        stored["mac_address"] = "A"
        stored[MaxAppearance.key(prefs, MaxAppearance.CHOICE, max)] = "AUTO"
        assertEquals(MaxAppearance.AUTO, MaxAppearance.choice(prefs, max))
    }

    @Test
    fun parallelAppDoesNotSendOriginalConnectionAction() {
        assertEquals(BuildConfig.APPLICATION_ID + ".AIRPODS_CONNECTED", AirPodsNotifications.AIRPODS_CONNECTED)
        assertFalse(AirPodsNotifications.AIRPODS_CONNECTED == "me.kavishdevar.librepods.AIRPODS_CONNECTED")
    }
}
