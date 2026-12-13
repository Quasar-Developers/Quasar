package net.quasarmc.quasar.api.multiblock

import org.bukkit.NamespacedKey

object MultiblockKeys {

	private fun key(name: String) = NamespacedKey("quasar", name)

	val multiblocks    = key("multiblocks")

	val pos            = key("pos")
	val rotation       = key("rotation")
	val type           = key("type")

	val data           = key("data")

	val resourceType   = key("resource_type")
	val resourceAmount = key("resource_amount")
	val energy         = key("energy")

}
