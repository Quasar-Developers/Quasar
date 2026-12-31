package net.quasarmc.quasar.api.resource

import net.quasarmc.quasar.api.keyOf
import net.quasarmc.quasar.api.registration.events.EndReloadEvent
import net.quasarmc.quasar.api.resource.events.ResourcePackRegistrationEvent
import net.quasarmc.quasar.api.resource.registries.ResourcePackRegistry
import net.quasarmc.quasar.api.resource.sources.BufferResourcePackSource
import net.quasarmc.quasar.api.resource.sources.RemoteResourcePackSource
import net.quasarmc.quasar.core.QuasarPlugin
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import java.io.File
import java.util.*

/**
 * Manager for resource packs.
 */
object ResourceManager : Listener {
    @EventHandler
    fun onEndReload(ev: EndReloadEvent) {
        // resource registration happens after other registries finish reloading so that resource
        // generators are able to consume registry data
        ResourcePackRegistry.reset()
        ResourcePackRegistrationEvent().callEvent()
        ResourcePackRegistry.freeze()

        for (player in Bukkit.getOnlinePlayers())
            resendResourcePacks(player)
    }

    @EventHandler
    fun onResourcePackRegistration(ev: ResourcePackRegistrationEvent) {
        val section = QuasarPlugin.plugin.config.getMapList("resource.resource-packs") ?: return

        var packNumber = 1
        for (pack in section) {
            val url = pack["url"]
            if (url != null) {
                if (url !is String)
                    throw RuntimeException("Configuration error: Expected a string for url, got $url.")

                val hash = pack["hash"]
                if (hash !is String)
                    throw RuntimeException("Configuration error: Expected a string for hash, got $hash")

                ev.register(QuasarResourcePack(
                    keyOf("quasar.api", "configured/$packNumber"),
                    RemoteResourcePackSource(url, hash)
                ))
            } else {
                val file = pack["file"] ?: throw RuntimeException("Configuration error: Unrecognized resource pack type $pack")
                if (file !is String)
                    throw RuntimeException("Configuration error: Expected a string for file, got $file")

                ev.register(QuasarResourcePack(
                    keyOf("quasar.api", "configured/$packNumber"),
                    BufferResourcePackSource(File(file).readBytes())
                ))
            }

            packNumber += 1
        }
    }

    @EventHandler
    fun onPlayerJoin(ev: PlayerJoinEvent) {
        resendResourcePacks(ev.player)
    }

    fun resendResourcePacks(pl: Player) {
        pl.clearResourcePacks()

        for ((key, pack) in ResourcePackRegistry.cache) {
            pl.addResourcePack(
                UUID.nameUUIDFromBytes(key.toString().toByteArray()),
                pack.url,
                pack.sha,
                if (Bukkit.getServer().resourcePackPrompt != "") {
                    Bukkit.getServer().resourcePackPrompt
                } else null,
                Bukkit.getServer().isResourcePackRequired
            )
        }
    }
}
