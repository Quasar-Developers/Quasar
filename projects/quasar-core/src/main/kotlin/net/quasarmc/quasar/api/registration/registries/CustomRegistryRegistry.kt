package net.quasarmc.quasar.api.registration.registries

import net.quasarmc.quasar.api.keyOf
import net.quasarmc.quasar.api.registration.*
import org.bukkit.NamespacedKey

/**
 * The root registry that stores all other custom registries.
 *
 * Do not register directly, handle the RegistryRegistrationEvent instead.
 */
object CustomRegistryRegistry : BareCustomRegistry<ICustomRegistry<*>>(
    keyOf("quasar.api", "root")
), IReloadableCustomRegistry<ICustomRegistry<*>>, IManagedRegistry<ICustomRegistry<*>> {
    /**
     * Registries with their dependencies stored before their dependents
     */
    private var orderedData = ArrayList<CustomRegistryGraphNode>()

    override fun register(key: NamespacedKey, value: ICustomRegistry<*>) {
        register(key, value, setOf(), setOf())
    }

    /**
     * Register a registry that should register before or after other registries
     *
     * @param key      The key to register the registry as
     * @param value    The value to register
     * @param precedes Registries that should register after it
     * @param follows  Registries that should register before it
     *
     * @throws net.quasarmc.quasar.api.registration.exceptions.KeyAlreadyRegisteredException
     *         A value with the specified key has already been registered.
     * @throws IllegalStateException
     *         The registry is frozen
     */
    fun register(key: NamespacedKey, value: ICustomRegistry<*>, precedes: Set<ICustomRegistry<*>> = setOf(), follows: Set<ICustomRegistry<*>> = setOf()) {
        super<BareCustomRegistry>.register(key, value)

        orderedData.add(CustomRegistryGraphNode(
            key, value,
            precedes.map { it.key }.toSet(), follows.map { it.key }.toSet(),
            mutableSetOf(), mutableSetOf()
        ))
    }

    fun register(namespace: String, key: String, value: ICustomRegistry<*>, precedes: Set<ICustomRegistry<*>> = setOf(), follows: Set<ICustomRegistry<*>> = setOf()) {
        register(keyOf(namespace, key), value, precedes, follows)
    }

    fun register(registry: ICustomRegistry<*>, precedes: Set<ICustomRegistry<*>>, follows: Set<ICustomRegistry<*>>) {
        register(registry.key, registry, precedes, follows)
    }

    fun register(registry: ICustomRegistry<*>) {
        register(registry, setOf(), setOf())
    }

    /**
     * Get the object specified by the given resource key
     *
     * @param key The resource key of the requested object
     *
     * @throws NoSuchElementException
     *         The requested object does not exist
     *         (either because the registry could not be found or because the object was not registered)
     */
    inline operator fun <reified TValue> get(key: CustomResourceKey<TValue>): TValue
        = this[key.registry][key.identifier] as TValue

    /**
     * Returns an iterator over the registered registries in the order in which
     * the API performs operations on them. No specific ordering is guaranteed except
     * for that dependency registries will come before their dependents.
     */
    fun orderedIterator(): Iterator<Pair<NamespacedKey, ICustomRegistry<*>>>
        = OrderedCustomRegistryRegistryIterator();

    override fun freeze() {
        val keyToNode = orderedData.associateBy { it.key }

        // link plan nodes
        for (reg in orderedData) {
            for (other in reg.follows)
                keyToNode[other]?.linkNext(reg)
                    ?: throw NoSuchElementException("Registry '${reg.key}' follows unregistered registry '$other'")

            for (other in reg.precedes)
                keyToNode[other]?.linkPrev(reg)
                    ?: throw NoSuchElementException("Registry '${reg.key}' precedes unregistered registry '$other'")
        }

        // hook up everything to the first empty node (or do nothing if the graph is already connected)
        for (reg in orderedData) {
            if (!reg.next.isEmpty() || !reg.prev.isEmpty())
                continue

            for (other in orderedData)
                if (other != reg)
                    reg.linkNext(other)
        }

        // sort and check for loops
        val sorted = ArrayList<CustomRegistryGraphNode>(orderedData.size)
        val checked = HashSet<CustomRegistryGraphNode>()
        fun walkFrom(node: CustomRegistryGraphNode, path: ArrayDeque<CustomRegistryGraphNode>) {
            if (node in path) {
                while (path.first() != node)
                    path.removeFirst()
                path.reverse()
                throw Exception("Detected loop in registry order: ${node.key} -> ${path.map { it.key }.joinToString(" -> ")}")
            }

            if (node in checked)
                return

            path.addLast(node)
            for (next in node.prev)
                walkFrom(next, path)
            path.removeLast()
            checked.add(node)
            sorted.add(node)
        }

        for (reg in orderedData)
            walkFrom(reg, ArrayDeque())

        orderedData = sorted
    }

    override fun reset() {
        this.data.clear()
        this.orderedData.clear()
    }

    class OrderedCustomRegistryRegistryIterator : Iterator<Pair<NamespacedKey, ICustomRegistry<*>>> {
        private val iterator = orderedData.iterator()

        override fun next(): Pair<NamespacedKey, ICustomRegistry<*>> {
            val next = iterator.next()
            return Pair(next.key, next.registry)
        }

        override fun hasNext(): Boolean {
            return iterator.hasNext()
        }
    }
}

/**
 * A registry and the registries it should load/freeze/whatever before/after.
 */
private class CustomRegistryGraphNode(
    val key: NamespacedKey,
    val registry: ICustomRegistry<*>,

    val precedes: Set<NamespacedKey>,
    val follows: Set<NamespacedKey>,

    val prev: MutableSet<CustomRegistryGraphNode>,
    val next: MutableSet<CustomRegistryGraphNode>,
) {
    fun linkNext(other: CustomRegistryGraphNode) {
        this.next.add(other)
        other.prev.add(this)
    }

    fun linkPrev(other: CustomRegistryGraphNode)
        = other.linkNext(this)

    override fun hashCode(): Int
        = key.hashCode()
}
