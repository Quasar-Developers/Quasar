package net.quasarmc.quasar.api.registration

import net.quasarmc.quasar.api.registration.registries.CustomRegistryRegistry
import org.bukkit.NamespacedKey

/**
 * A reference to a tag in a registry
 */
open class CustomTagPointer<TValue>(val key: CustomResourceKey<Collection<NamespacedKey>>) {
    /**
     * Get the members of the tag, if it exists
     *
     * @throws NoSuchElementException There is no tag or registry with that resourcekey
     */
    open fun get(): Collection<NamespacedKey>
        = CustomRegistryRegistry[key.registry].getTagFlat(key.identifier)

    /**
     * Check if the tag contains a key
     */
    open operator fun contains(key: NamespacedKey): Boolean
        = key in get()

    /**
     * Check if the tag contains a resourcekey
     */
    open operator fun contains(key: CustomResourceKey<TValue>): Boolean
        = key.registry == this.key.registry && key.identifier in get()

    /**
     * Check if the tag contains an item
     */
    open operator fun contains(key: CustomResourcePointer<TValue>): Boolean
        = contains(key.key)

    override fun toString(): String = "*${key.registry}//#${key.identifier}"
}
