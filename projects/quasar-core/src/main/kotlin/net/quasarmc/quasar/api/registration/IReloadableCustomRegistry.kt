package net.quasarmc.quasar.api.registration

/**
 * Custom registry class that is managed by the [RegistrationManager] and participates in registry reloads.
 */
interface IReloadableCustomRegistry<TValue> : ICustomRegistry<TValue> {
    /**
     * Reset a reloadable registry to its initial state.
     * Only to be called from [RegistrationManager]
     */
    fun reset()
}
