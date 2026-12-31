package net.quasarmc.quasar.api.resource.sources

import net.quasarmc.quasar.api.resource.IResourcePackSource
import net.quasarmc.quasar.api.resource.ResourcePackData

/**
 * A resource pack downloaded from a remote server, like what the resource pack system in the
 * vanilla server does.
 *
 * TODO(XWH): Download and compute hash if not present.
 */
class RemoteResourcePackSource(
    /**
     * The URL to download the pack from.
     */
    val url: String,

    /**
     * The SHA-256 hash of the pack. If not provided, it will be automatically computed by the server
     * after downloading a copy of the resource pack.
     */
    var hash: ByteArray?
) : IResourcePackSource {
    /**
     * The same as the normal constructor, but takes a 40-character hexadecimal string instead of a hash
     */
    constructor(url: String, hash: String) : this(url, hash.hexToByteArray());

    override fun provideData() = ResourcePackData.Redirect(url)
    override fun provideSHA() = hash!!
}
