package net.quasarmc.quasar.core.administration.fakeop

import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent
import net.quasarmc.quasar.core.QuasarPlugin
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerTeleportEvent

/**
 * Sends a fake permission level to clients upon joining.
 * This should fix the F3+F4 menu stop opping random people holy shit.
 */
object FakeOperatorPermissionsManager : Listener {
    /**
     * Resend a players fakeop level, if they have one set.
     */
    fun resendPermissions(player: Player) {
        player.sendOpLevel(getFakePermissionLevel(player) ?: return)
    }

    /**
     * Get a player's fakeop level or return null if they do not have one set.
     */
    fun getFakePermissionLevel(player: Player): Byte? {
        for (level in 4 downTo 0)
            if (player.hasPermission("quasar.core.admin.fakeop.$level"))
                return level.toByte();

        return null;
    }

    @EventHandler
    fun onPlayerJoin(ev: PlayerJoinEvent) {
        resendPermissions(ev.player)
    }

    @EventHandler
    fun onPlayerTeleport(ev: PlayerTeleportEvent) {
        // resend permissions AFTER teleporting
        Bukkit.getScheduler().runTask(QuasarPlugin.plugin, Runnable {
            resendPermissions(ev.player)
        })
    }

    @EventHandler
    fun onPostPlayerRespawn(ev: PlayerPostRespawnEvent) {
        resendPermissions(ev.player)
    }
}
