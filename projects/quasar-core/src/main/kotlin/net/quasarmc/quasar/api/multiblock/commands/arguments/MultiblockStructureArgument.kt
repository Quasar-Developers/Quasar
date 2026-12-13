package net.quasarmc.quasar.api.multiblock.commands.arguments

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import net.quasarmc.quasar.api.item.registries.CustomItemRegistry
import net.quasarmc.quasar.api.registration.commands.arguments.BaseCustomNamespacedKeyArgument
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack

// TODO(Starri): Implement mutliblock structure registry
class MultiblockStructureArgument(

	defaultNamespace: String = "quasar",

) : BaseCustomNamespacedKeyArgument<ItemStack, NamespacedKey>(CustomItemRegistry, defaultNamespace) {

	override fun parseArgument(reader: StringReader): ItemStack {
		TODO("Not yet implemented")
	}

	override fun getNativeType(): ArgumentType<NamespacedKey> {
		TODO("Not yet implemented")
	}

}
