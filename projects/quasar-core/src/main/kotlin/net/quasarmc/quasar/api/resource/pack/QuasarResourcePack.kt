package net.quasarmc.quasar.api.resource.pack

import org.bukkit.NamespacedKey

/**
 * A single resource pack managed by the Quasar API.
 */
class QuasarResourcePack(
    /**
     * The identifier for this resource pack. Should match the identifier in the resource pack registry.
     */
    val identifier: NamespacedKey,

    /**
     * The source that resources are loaded from.
     */
    val source: IResourcePackSource
) {

}
