package net.quasarmc.quasar.api.multiblock.commands

import com.mojang.brigadier.tree.LiteralCommandNode
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands
import net.quasarmc.quasar.api.multiblock.commands.arguments.MultiblockStructureArgument
import net.quasarmc.quasar.core.administration.commands.CommandObject

// TODO(Starri): Implement machine placing and checking
object MultiblockCommand : CommandObject() {

	override val command: LiteralCommandNode<CommandSourceStack> = Commands.literal("machine")
		.requires { source -> source.sender.hasPermission("quasar.core.admin.command.machine") }

		// place multiblock structure
		.then(Commands.literal("place"))
			.then(Commands.argument("structure", MultiblockStructureArgument()))
		        .executes {
					TODO("NYI - Pending multiblock registries")
		        }

		// check multiblock structure
		.then(Commands.literal("check"))
			.then(Commands.argument("structure", MultiblockStructureArgument()))
				.executes {
					TODO("NYI - Pending multiblock registries")
				}

		.build()

}
