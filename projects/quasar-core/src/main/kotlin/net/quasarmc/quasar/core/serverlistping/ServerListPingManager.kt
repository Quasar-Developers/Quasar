package net.quasarmc.quasar.core.serverlistping

import com.destroystokyo.paper.event.server.PaperServerListPingEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import java.util.*

object ServerListPingManager : Listener {
    @EventHandler
    fun onServerListPing(ev: PaperServerListPingEvent) {
        // TODO(XWH): Add server stats here.
        ev.listedPlayers.clear()
        ev.listedPlayers.add(PaperServerListPingEvent.ListedPlayerInfo("-- teehee! --", UUID.randomUUID()))
    }
}
