package net.quasarmc.quasar.api.resource.registries

import net.quasarmc.quasar.api.keyOf
import net.quasarmc.quasar.api.registration.IReloadableCustomRegistry
import net.quasarmc.quasar.api.registration.SimpleCustomRegistry
import net.quasarmc.quasar.api.resource.pack.QuasarResourcePack

/**
 * All resource packs managed by the Quasar API.
 */
object ResourcePackRegistry : SimpleCustomRegistry<QuasarResourcePack>(
    keyOf("quasar", "resource_pack"),
    "quasar.api"
), IReloadableCustomRegistry<QuasarResourcePack> {

}
