package net.quasarmc.quasar.api.resource.registries

import net.quasarmc.quasar.api.keyOf
import net.quasarmc.quasar.api.registration.BareCustomRegistry
import net.quasarmc.quasar.api.registration.IManagedRegistry
import net.quasarmc.quasar.api.registration.IReloadableCustomRegistry
import net.quasarmc.quasar.api.resource.QuasarResourcePack

/**
 * All resource packs managed by the Quasar API.
 *
 * Managed by [net.quasarmc.quasar.api.resource.ResourceManager]
 */
object ResourcePackRegistry : BareCustomRegistry<QuasarResourcePack>(
    keyOf("quasar.api", "resource_pack"),
), IReloadableCustomRegistry<QuasarResourcePack>, IManagedRegistry<QuasarResourcePack> {
    override fun reset() {
        this.data.clear()
        this.tags.clear()
        this.frozen = false
    }
}
