package net.quasarmc.quasar.api.resource

import net.quasarmc.quasar.api.registration.events.EndReloadEvent
import net.quasarmc.quasar.api.resource.events.ResourcePackRegistrationEvent
import net.quasarmc.quasar.api.resource.registries.ResourcePackRegistry
import net.quasarmc.quasar.core.QuasarPlugin
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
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

    fun resendResourcePacks(pl: Player) {
        pl.clearResourcePacks()

        for ((key, pack) in ResourcePackRegistry) {
            pl.addResourcePack(
                UUID.nameUUIDFromBytes(key.toString().toByteArray()),
                QuasarPlugin.plugin.config.getString("web.baseURL")!! + "/quasar.api:resources/" + key,
                pack.source.provideSHA(),
                null,
                true
            )
        }
    }
}
