package net.quasarmc.quasar.api.registration

import org.bukkit.NamespacedKey
import org.bukkit.plugin.Plugin

/**
 * Custom registry that automatically handles reloading and provides helpers to simplify registry building.
 */
open class SimpleCustomRegistry<TValue>(
    /**
     * The identifier of the registry
     */
    key: NamespacedKey,

    /**
     * The namespace to register hardcoded values into
     */
    val nativeNamespace: String
) : BareCustomRegistry<TValue>(key), IReloadableCustomRegistry<TValue> {
    private val loader = HardcodedCustomRegistryLoader<TValue>(key)

    override fun reset() {
        this.data.clear()
        this.tags.clear()
        this.frozen = false
    }

    /**
     * Subscribe to required bukkit events.
     *
     * @param plugin The plugin for the addon that owns this registry
     */
    fun registerEventHandlers(plugin: Plugin) {
        plugin.server.pluginManager.registerEvents(loader, plugin)
    }

    /**
     * Add a hardcoded value to automatically register
     *
     * @param identifier The identifier of the object to register
     * @param provider   A function that provides the value to register
     */
    fun <TObject : TValue> registerHardcoded(identifier: NamespacedKey, provider: () -> TObject): HardcodedCustomResourcePointer<TValue, TObject> {
        return loader.register(identifier, provider)
    }

    /**
     * Add a hardcoded value to automatically register. Uses the registry native namespace and provided id to make the full identifier.
     *
     * @param identifier The identifier of the object to register
     * @param provider   A function that provides the value to register
     */
    fun <TObject : TValue> registerHardcoded(id: String, provider: () -> TObject): HardcodedCustomResourcePointer<TValue, TObject> {
        return registerHardcoded(NamespacedKey(nativeNamespace, id), provider);
    }

    /**
     * Add a tag to automatically register.
     *
     * @param tag      The tag to register to
     * @param modifier The modifier to apply to the tag
     */
    fun tagHardcoded(tag: NamespacedKey, modifier: HardcodedCustomRegistryLoader.TagModifier<TValue>.() -> Unit): CustomTagPointer<TValue> {
        return loader.modifyTag(tag, modifier = modifier)
    }

    /**
     * Add a tag to automatically register. Uses the registry's native namespace.
     *
     * @param tag      The tag to register to
     * @param modifier The modifier to apply to the tag
     */
    fun tagHardcoded(tag: String, modifier: HardcodedCustomRegistryLoader.TagModifier<TValue>.() -> Unit): CustomTagPointer<TValue> {
        return tagHardcoded(NamespacedKey(nativeNamespace, tag), modifier)
    }
}
