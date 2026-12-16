package net.quasarmc.quasar.api.registration

/**
 * A registry managed by a plugin system rather than the registration manager,
 * Does not participate in the normal registry lifecycle.
 */
interface IManagedRegistry<TValue> : ICustomRegistry<TValue>
