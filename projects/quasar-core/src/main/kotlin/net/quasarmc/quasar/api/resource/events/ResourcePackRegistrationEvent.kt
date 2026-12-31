package net.quasarmc.quasar.api.resource.events

import net.quasarmc.quasar.api.resource.QuasarResourcePack
import net.quasarmc.quasar.api.resource.registries.ResourcePackRegistry
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Collects resource packs from addons to be distributed by the
 * resource api endpoint.
 */
class ResourcePackRegistrationEvent() : Event() {
    private companion object {
        val HANDLER_LIST = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLER_LIST
    }

    override fun getHandlers(): HandlerList = HANDLER_LIST

    /**
     * Register a new resource pack.
     */
    fun register(value: QuasarResourcePack) {
        ResourcePackRegistry.register(value.identifier, value)
    }
}
