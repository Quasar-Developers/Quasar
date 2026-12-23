package net.quasarmc.quasar.api.registration

import net.quasarmc.quasar.api.registration.exceptions.KeyAlreadyRegisteredException
import org.bukkit.NamespacedKey
import java.util.*

/**
 * Bare minimum custom registry implementation, for use by the root registry.
 * Prefer SimpleCustomRegistry for normal registries.
 */
open class BareCustomRegistry<TValue>(
    override val key: NamespacedKey
) : ICustomRegistry<TValue> {
    /**
     * Registered values
     */
    protected val data = HashMap<NamespacedKey, TValue>();

    /**
     * Tags
     */
    protected val tags = HashMap<NamespacedKey, BareCustomRegistryTag>()

    /**
     * Is the registry no longer accepting new values?
     */
    protected var frozen = false;

    override fun register(key: NamespacedKey, value: TValue) {
        if (data.contains(key))
            throw KeyAlreadyRegisteredException("Attempted to register already registered key \"${key}\"");

        if (frozen)
            throw IllegalStateException("Attempted to register to a frozen registry")

        data[key] = value;
    }

    override fun get(key: NamespacedKey): TValue {
        return data.getValue(key)
    }

    override fun getOrNull(key: NamespacedKey): TValue? {
        return data[key];
    }

    override fun clearTag(tag: NamespacedKey) {
        if (frozen)
            throw IllegalStateException("Attempted to register to a frozen registry")

        tags.remove(tag)
    }

    override fun appendTag(tag: NamespacedKey, key: NamespacedKey) {
        if (frozen)
            throw IllegalStateException("Attempted to register to a frozen registry")

        if (tag !in tags) {
            tags[tag] = BareCustomRegistryTag(members = hashSetOf(key))
        } else {
            tags[tag]!!.members.add(key)
        }
    }

    override fun appendTag(tag: NamespacedKey, keys: Iterable<NamespacedKey>) {
        if (frozen)
            throw IllegalStateException("Attempted to register to a frozen registry")

        if (tag !in tags) {
            tags[tag] = BareCustomRegistryTag(members = keys.toHashSet())
        } else {
            tags[tag]!!.members.addAll(keys)
        }
    }

    override fun appendTagReference(tag: NamespacedKey, reference: NamespacedKey) {
        if (frozen)
            throw IllegalStateException("Attempted to register to a frozen registry")

        if (tag !in tags) {
            tags[tag] = BareCustomRegistryTag(references = hashSetOf(reference))
        } else {
            tags[tag]!!.references.add(reference)
        }
    }

    override fun appendTagReference(tag: NamespacedKey, references: Iterable<NamespacedKey>) {
        if (frozen)
            throw IllegalStateException("Attempted to register to a frozen registry")

        if (tag !in tags) {
            tags[tag] = BareCustomRegistryTag(references = references.toHashSet())
        } else {
            tags[tag]!!.references.addAll(references)
        }
    }

    override fun replaceTag(tag: NamespacedKey, keys: Iterable<NamespacedKey>, references: Iterable<NamespacedKey>) {
        if (frozen)
            throw IllegalStateException("Attempted to register to a frozen registry")

        if (tag !in tags) {
            tags[tag] = BareCustomRegistryTag(keys.toHashSet(), references.toHashSet())
        } else {
            tags[tag]!!.let {
                it.members.clear()
                it.members.addAll(keys)
                it.references.clear()
                it.references.addAll(references)
            }
        }
    }

    override fun getTagFlatOrNull(key: NamespacedKey): Collection<NamespacedKey>? {
        return tags[key]?.members
    }

    override fun checkTag(tag: NamespacedKey, key: NamespacedKey): Boolean {
        return key in (tags[tag] ?: return false).members
    }

    override fun contains(key: NamespacedKey): Boolean {
        return data.contains(key)
    }

    override fun iterator(): Iterator<Pair<NamespacedKey, TValue>> {
        return CustomRegistryIteratorLow(this.data.iterator());
    }

    override fun keyIterator(): Iterator<NamespacedKey> {
        return data.keys.iterator()
    }

    override fun valueIterator(): Iterator<TValue> {
        return data.values.iterator()
    }

    override fun tagIterator(): Iterator<Pair<NamespacedKey, Collection<NamespacedKey>>> {
        return BareCustomRegistryTagIterator(this.tags)
    }

    override fun freeze() {
        frozen = true

        // freeze tags
        val done = HashSet<NamespacedKey>()
        fun freezeTag(key: NamespacedKey, stack: Deque<NamespacedKey>) {
            if (key in stack) {
                while (stack.first() != key)
                    stack.removeFirst()
                throw RuntimeException("Detected loop in tag references: $key -> ${
                    stack.reversed().joinToString(" -> ")
                }")
            }

            stack.addLast(key)
            for (reference in tags[key]!!.references) {
                freezeTag(reference, stack)
                tags[key]!!.members.addAll(tags[reference]!!.members)
            }
            stack.removeLast()
            tags[key]!!.references.clear()
            done.add(key)
        }

        for ((key, tag) in tags)
            freezeTag(key, ArrayDeque())
    }

    private class CustomRegistryIteratorLow<TIterates>(val iterator: Iterator<Map.Entry<NamespacedKey, TIterates>>) : Iterator<Pair<NamespacedKey, TIterates>> {
        override fun next(): Pair<NamespacedKey, TIterates> = iterator.next().toPair()
        override fun hasNext(): Boolean = iterator.hasNext()
    }

    private class BareCustomRegistryTagIterator(
        tags: Map<NamespacedKey, BareCustomRegistryTag>
    ) : Iterator<Pair<NamespacedKey, Collection<NamespacedKey>>> {
        val iterator = tags.iterator()

        override fun next(): Pair<NamespacedKey, Collection<NamespacedKey>>
            = iterator.next().let { Pair(it.key, it.value.members) }

        override fun hasNext(): Boolean
            = iterator.hasNext()
    }

    protected data class BareCustomRegistryTag(
        /**
         * The members of a tag.
         */
        val members: MutableCollection<NamespacedKey> = hashSetOf(),

        /**
         * Tags that will be merged into this tag when the registry is frozen
         */
        val references: MutableCollection<NamespacedKey> = hashSetOf()
    );
}
