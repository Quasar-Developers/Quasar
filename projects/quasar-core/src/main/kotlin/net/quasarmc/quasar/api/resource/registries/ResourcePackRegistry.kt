package net.quasarmc.quasar.api.resource.registries

import net.quasarmc.quasar.api.keyOf
import net.quasarmc.quasar.api.registration.BareCustomRegistry
import net.quasarmc.quasar.api.registration.IManagedRegistry
import net.quasarmc.quasar.api.registration.IReloadableCustomRegistry
import net.quasarmc.quasar.api.resource.QuasarResourcePack
import net.quasarmc.quasar.api.resource.ResourcePackData
import net.quasarmc.quasar.core.QuasarPlugin
import org.bukkit.NamespacedKey

/**
 * All resource packs managed by the Quasar API.
 *
 * Managed by [net.quasarmc.quasar.api.resource.ResourceManager]
 */
object ResourcePackRegistry : BareCustomRegistry<QuasarResourcePack>(
    keyOf("quasar.api", "resource_pack"),
), IReloadableCustomRegistry<QuasarResourcePack>, IManagedRegistry<QuasarResourcePack> {
    lateinit var cache: Map<NamespacedKey, CachedResourcePackData>
        private set

    lateinit var cacheByHash: Map<String, CachedResourcePackData>
        private set

    override fun reset() {
        this.data.clear()
        this.tags.clear()
        this.frozen = false
    }

    override fun freeze() {
        super.freeze()

        val newCache = HashMap<NamespacedKey, CachedResourcePackData>()
        val newCacheByHash = HashMap<String, CachedResourcePackData>()
        for ((key, pack) in this) {
            val hash = pack.source.provideSHA()
            val data = when (val data = pack.source.provideData()) {
                is ResourcePackData.Redirect -> CachedResourcePackData(
                    data.url,
                    null,
                    hash)
                is ResourcePackData.Buffer -> CachedResourcePackData(
                    QuasarPlugin.plugin.config.getString("web.baseURL")!! + "quasar.api:resource_pack/" + hash.toHexString(),
                    data.buffer,
                    hash
                )
                else -> throw RuntimeException("unreachable")
            }

            newCache[key] = data
            newCacheByHash[hash.toHexString()] = data
        }
        cache = newCache
        cacheByHash = newCacheByHash
    }

    /**
     * Data cached from accessing a source once.
     */
    class CachedResourcePackData(
        val url:    String,
        val buffer: ByteArray?,
        val sha:    ByteArray
    )
}
