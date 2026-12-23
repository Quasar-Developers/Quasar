package net.quasarmc.quasar.api.registration.events

import net.quasarmc.quasar.api.registration.ICustomRegistry
import net.quasarmc.quasar.api.registration.registries.CustomRegistryRegistry
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Event signaling that the root registry is now accepting data.
 *
 * Addons that wish to add custom registries should handle this event.
 */
class RegistryRegistrationEvent(
    /**
     * If this event was fired as part of the Quasar API init and includes non-reloadable registries.
     */
    val init: Boolean = false
): Event() {
    private companion object {
        val HANDLER_LIST = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLER_LIST
    }

    override fun getHandlers(): HandlerList = HANDLER_LIST

    /**
     * Register a new registry.
     *
     * @param value The registry to register
     *
     * @throws net.quasarmc.quasar.api.registration.exceptions.KeyAlreadyRegisteredException
     *         A value with the specified identifier has already been registered
     */
    fun register(value: ICustomRegistry<*>)
        = CustomRegistryRegistry.register(value)

    fun register(value: ICustomRegistry<*>, precedes: Set<ICustomRegistry<*>> = setOf(), follows: Set<ICustomRegistry<*>> = setOf())
        = CustomRegistryRegistry.register(value, precedes, follows)
}
