package net.quasarmc.quasar.api.registration

import net.quasarmc.quasar.api.registration.events.RegistrationEvent
import org.bukkit.NamespacedKey
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

/**
 * Helper class that automatically loads hardcoded data into a registry on registry reloads.
 */
class HardcodedCustomRegistryLoader<TValue>(private val registry: NamespacedKey) : Listener {
    constructor(registry: ICustomRegistry<TValue>) : this(registry.key)

    /**
     * Data that will be loaded into the custom registry.
     */
    private val plan = HashMap<NamespacedKey, Plan<TValue, out TValue>>()

    /**
     * Tags that will be loaded into the custom registry
     */
    private val tagModifiers = ArrayList<TagModifier<TValue>>()

    /**
     * Add a new provider to register data for.
     *
     * @param identifier The identifier to use for the registered object.
     * @param provider   A function to provide the object to register on registry reloads.
     */
    fun <TTrue : TValue> register(identifier: NamespacedKey, provider: () -> TTrue): HardcodedCustomResourcePointer<TValue, TTrue> {
        val pointer = HardcodedCustomResourcePointer<TValue, TTrue>(CustomResourceKey(registry, identifier));

        plan[identifier] = Plan(provider, pointer);

        return pointer;
    }

    /**
     * Modify a tag when a registry reloads.
     * Creates it if it does not already exist.
     *
     * @param tag      The tag to modify
     * @param replace  Replace the tag if it already exists
     * @param modifier Lambda with changes to make to the tag
     */
    fun modifyTag(tag: NamespacedKey, replace: Boolean = false, modifier: TagModifier<TValue>.() -> Unit): CustomTagPointer<TValue> {
        tagModifiers.add(TagModifier(registry, replace, tag, modifier))
        return CustomTagPointer(CustomResourceKey(this.registry, tag))
    }

    /**
     * Modify a tag when a registry reloads.
     * Creates it if it does not already exist.
     *
     * @param tag      The tag to modify
     * @param replace  Replace the tag if it already exists
     * @param modifier Lambda with changes to make to the tag
     */
    fun modifyTag(tag: CustomTagPointer<TValue>, replace: Boolean = false, modifier: TagModifier<TValue>.() -> Unit) {
        modifyTag(tag.key.identifier, replace, modifier)
    }

    @EventHandler
    private fun onRegister(ev: RegistrationEvent) {
        ev.registerBase<TValue>(registry) { registry ->
            for ((identifier, value) in plan)
                registry.register(identifier, value.run())

            for (modifier in tagModifiers)
                modifier.run(registry)
        }
    }

    /**
     * In order to ensure that run always contains the type that the provider provides (and to satisfy the type checker),
     * we keep them together in a class so that they're always correct.
     */
    private data class Plan<TPBase, TPValue : TPBase>(val provider: () -> TPValue, val pointer: HardcodedCustomResourcePointer<TPBase, TPValue>) {
        fun run(): TPValue {
            val value = provider()
            pointer.update(value)
            return value;
        }
    }

    class TagModifier<TValue>(
        private val registry: NamespacedKey,
        private val replace:  Boolean,
        private val tag:      NamespacedKey,
        private val modifier: TagModifier<TValue>.() -> Unit
    ) {
        private val members    = arrayListOf<NamespacedKey>()
        private val references = arrayListOf<NamespacedKey>()

        /**
         * Add a member from a resource pointer
         */
        fun member(member: CustomResourcePointer<TValue>) {
            validateRegistry(member.key)
            members.add(member.key.identifier)
        }

        /**
         * Add a member from a collection of resource pointers
         */
        fun member(members: Iterable<CustomResourcePointer<TValue>>) {
            members.forEach { member(it) }
        }

        /**
         * Add a member from varargs
         */
        fun member(vararg members: CustomResourcePointer<TValue>) {
            members.forEach { member(it) }
        }

        /**
         * Add a raw key to the tag.
         */
        fun memberRaw(member: NamespacedKey) {
            members.add(member)
        }

        /**
         * Add a collection of raw keys to the tag.
         */
        fun memberRaw(members: Iterable<NamespacedKey>) {
            this.members.addAll(members)
        }

        /**
         * Add a list of members from varargs
         */
        fun memberRaw(vararg members: NamespacedKey) {
            this.members.addAll(members)
        }

        /**
         * Add a reference from a tag pointer
         */
        fun reference(reference: CustomTagPointer<TValue>) {
            validateRegistry(reference.key, "#")
            this.references.add(reference.key.identifier)
        }

        /**
         * Add a reference from a collection of tag pointers
         */
        fun reference(references: Iterable<CustomTagPointer<TValue>>) {
            references.forEach { reference(it) }
        }

        /**
         * Add an array of references from varargs
         */
        fun reference(vararg references: CustomTagPointer<TValue>) {
            references.forEach { reference(it) }
        }

        /**
         * Add a raw reference to the tag.
         */
        fun referenceRaw(reference: NamespacedKey) {
            references.add(reference)
        }

        /**
         * Add a collection of raw references to the tag
         */
        fun referenceRaw(references: Iterable<NamespacedKey>) {
            this.references.addAll(references)
        }

        /**
         * Add an array of raw references from varargs
         */
        fun referenceRaw(vararg references: NamespacedKey) {
            this.references.addAll(references)
        }

        /**
         * Do not call outside [net.quasarmc.quasar.api.registration.HardcodedCustomRegistryLoader]
         */
        internal fun run(registry: ICustomRegistry<*>) {
            members.clear()
            references.clear()
            modifier(this)

            if (replace)
                registry.replaceTag(tag, listOf())

            registry.appendTag(tag, members)
            registry.appendTagReference(tag, references)
        }

        private fun validateRegistry(resourcekey: CustomResourceKey<*>, prefix: String = "") {
            if (resourcekey.registry != this.registry)
                throw IllegalArgumentException("Attempted register member ${resourcekey.registry}//$prefix${resourcekey.identifier} from a different registry to tag ${this.registry}//#${this.tag}")
        }
    }
}
