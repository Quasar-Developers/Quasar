package net.quasarmc.quasar.api.registration

import org.bukkit.NamespacedKey

/**
 * Base interface for all custom registries.
 */
interface ICustomRegistry<TValue> : Iterable<Pair<NamespacedKey, TValue>> {
    /**
     * The key of this registry
     */
    val key: NamespacedKey

    /**
     * Register a new value.
     *
     * @param key   The key to register the value as
     * @param value The value to register
     *
     * @throws net.quasarmc.quasar.api.registration.exceptions.KeyAlreadyRegisteredException
     *         A value with the specified key has already been registered.
     * @throws IllegalStateException
     *         The registry is frozen
     */
    fun register(key: NamespacedKey, value: TValue);

    /**
     * Register a new value.
     *
     * @param namespace The namespace to register the value under
     * @param key       The key to register the value as
     * @param value     The value to register
     *
     * @throws net.quasarmc.quasar.api.registration.exceptions.KeyAlreadyRegisteredException
     *         A value with the specified key has already been registered.
     * @throws IllegalStateException
     *         The registry is frozen
     */
    fun register(namespace: String, key: String, value: TValue) = register(NamespacedKey(namespace, key), value);

    /**
     * Get a value from the registry.
     *
     * @param key The key to fetch.
     *
     * @throws NoSuchElementException There is no registered value with the requested key
     */
    operator fun get(key: NamespacedKey): TValue;

    /**
     * Get a value from the registry.
     *
     * @param namespace The namespace to fetch from.
     * @param key       The key to fetch.
     *
     * @throws NoSuchElementException There is no registered value with the requested key
     */
    operator fun get(namespace: String, key: String): TValue = get(NamespacedKey(namespace, key));

    /**
     * Get a value from the registry or return null if not found
     *
     * @param key The key to fetch.
     */
    fun getOrNull(key: NamespacedKey): TValue?;

    /**
     * Get a value from the registry or return null if not found
     *
     * @param namespace The namespace to fetch from.
     * @param key       The key to fetch.
     */
    fun getOrNull(namespace: String, key: String): TValue? = getOrNull(NamespacedKey(namespace, key));

    /**
     * Check if the registry contains a value with the specified key
     *
     * @param key The key to check for
     */
    fun contains(key: NamespacedKey): Boolean

    /**
     * Remove all values from a tag.
     *
     * @param tag The tag to clear
     *
     * @throws IllegalStateException The registry is frozen
     */
    fun clearTag(tag: NamespacedKey)

    /**
     * Add a single value to the key.
     *
     * @param tag The tag to modify
     * @param key The key to add
     *
     * @throws IllegalStateException The registry is frozen
     */
    fun appendTag(tag: NamespacedKey, key: NamespacedKey)

    /**
     * Add multiple values to the key.
     *
     * @param tag The tag to modify
     * @param key The key to add
     *
     * @throws IllegalStateException The registry is frozen
     */
    fun appendTag(tag: NamespacedKey, keys: Iterable<NamespacedKey>)
        = keys.forEach { appendTag(tag, it) }

    /**
     * Add a reference to a tag
     *
     * @param tag       The tag to modify
     * @param reference The reference to add
     *
     * @throws IllegalStateException The registry is frozen
     */
    fun appendTagReference(tag: NamespacedKey, reference: NamespacedKey)

    /**
     * Add a set of references to a tag
     *
     * @param tag        The tag to modify
     * @param references The references to add
     *
     * @throws IllegalStateException The registry is frozen
     */
    fun appendTagReference(tag: NamespacedKey, references: Iterable<NamespacedKey>)
        = references.forEach { appendTagReference(tag, it) }

    /**
     * Replace all values in a tag.
     * MUST not replace the tag member container itself in order to avoid breaking tag pointers.
     *
     * @param tag        The tag to replace
     * @param keys       The new tag values
     * @param references The new tag references
     *
     * @throws IllegalStateException The registry is frozen
     */
    fun replaceTag(tag: NamespacedKey, keys: Iterable<NamespacedKey> = listOf(), references: Iterable<NamespacedKey> = listOf()) {
        clearTag(tag)
        appendTag(tag, keys)
        appendTagReference(tag, references)
    }

    /**
     * Get the items in a tag or throw an error.
     *
     * @param key The tag to return
     *
     * @throws NoSuchElementException The tag does not exist
     */
    fun getTagFlat(key: NamespacedKey): Collection<NamespacedKey>
        = getTagFlatOrNull(key) ?: throw NoSuchElementException("The tag '$key' does not exist.")

    /**
     * Get the items in a tag or return null.
     *
     * @param key The tag to return
     */
    fun getTagFlatOrNull(key: NamespacedKey): Collection<NamespacedKey>?

    /**
     * Check if a key is in a tag
     *
     * @param tag The tag to check against
     * @param key The key to check for
     */
    fun checkTag(tag: NamespacedKey, key: NamespacedKey): Boolean
        = key in getTagFlat(tag)

    /**
     * Check if a resourcekey is in a tag
     *
     * @param tag The tag to check against
     * @param key The resourcekey to check for
     */
    fun checkTag(tag: NamespacedKey, key: CustomResourceKey<TValue>): Boolean
        = key.registry == this.key && checkTag(tag, key.identifier)

    /**
     * Check if an object is in a tag
     *
     * @param tag The tag to check against
     * @param key The object to check for
     */
    fun checkTag(tag: NamespacedKey, item: CustomResourcePointer<TValue>): Boolean
        = checkTag(tag, item.key)

    /**
     * Iterate over the keys in the registry
     */
    fun keyIterator(): Iterator<NamespacedKey>

    /**
     * Iterate over the values in the registry
     */
    fun valueIterator(): Iterator<TValue>

    /**
     * Iterate over the tags in the registry
     */
    fun tagIterator(): Iterator<Pair<NamespacedKey, Collection<NamespacedKey>>>

    /**
     * Freeze the registry, preventing any further modifications to it.
     * Only to be called from [RegistrationManager]
     */
    fun freeze()
}
