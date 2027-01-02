package net.quasarmc.quasar.api.resource.sources

import net.quasarmc.quasar.api.resource.IResourcePackSource
import net.quasarmc.quasar.api.resource.ResourcePackData
import java.security.MessageDigest

/**
 * A resource pack stored on the server and served by the integrated web server.
 */
class BufferResourcePackSource(
    /**
     * The buffer containing the resource pack.
     */
    val buffer: ByteArray
) : IResourcePackSource {
    /**
     * The hash of the resource pack
     */
    val hash: ByteArray

    init {
        val alg = MessageDigest.getInstance("SHA-1")
        alg.reset()
        alg.update(buffer)
        hash = alg.digest()
    }

    override fun provideData(): ResourcePackData = ResourcePackData.Buffer(buffer)
    override fun provideSHA(): ByteArray = hash
}
