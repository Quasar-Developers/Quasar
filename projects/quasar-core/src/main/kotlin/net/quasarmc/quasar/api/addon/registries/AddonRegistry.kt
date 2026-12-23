package net.quasarmc.quasar.api.addon.registries

import net.quasarmc.quasar.api.addon.Addon
import net.quasarmc.quasar.api.addon.AddonManager;
import net.quasarmc.quasar.api.keyOf
import net.quasarmc.quasar.api.registration.BareCustomRegistry
import net.quasarmc.quasar.api.registration.IManagedRegistry

/**
 * Registry containing Quasar API addons. Do not mutate this registry directly! Use [AddonManager] instead.
 */
object AddonRegistry : BareCustomRegistry<Addon<*>>(keyOf("quasar.api", "addon")), IManagedRegistry<Addon<*>>;
