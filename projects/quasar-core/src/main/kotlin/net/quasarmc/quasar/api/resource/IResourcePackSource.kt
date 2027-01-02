package net.quasarmc.quasar.api.resource

/**
 * A class that provides a resource pack and its contents to the Quasar API. Its members
 * are called on a reload in order to gather the raw data needed to send to clients.
 */
interface IResourcePackSource {
    /**
     * Return the data contained in this pack.
     */
    fun provideData(): ResourcePackData

    /**
     * Return a 40 byte array containing the SHA hash of the data returned by [provideData]
     */
    fun provideSHA(): ByteArray
}

/**
 * Base class for resource pack data
 */
open class ResourcePackData internal constructor() {
    /**
     * Signals for a client to download resource pack data from an external server,
     * rather than the integrated web server.
     */
    class Redirect(val url: String) : ResourcePackData()

    /**
     * Contains data that will be sent to clients through the integrated web server.
     */
    class Buffer(val buffer: ByteArray) : ResourcePackData()
}
