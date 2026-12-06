package net.quasarmc.quasar.core.administration.commands

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.FloatArgumentType
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver

object SpeedCommand : CommandObject() {
    override val command = Commands.literal("speed")
        .requires { it.sender.hasPermission("quasar.core.admin.command.speed") }
        .then(Commands.argument("player", ArgumentTypes.player())
            .then(Commands.literal("walk")
                .then(Commands.argument("speed", FloatArgumentType.floatArg(-10.0f, 10.0f))
                    .executes { ctx ->
                        val player = ctx.getArgument("player", PlayerSelectorArgumentResolver::class.java)
                                        .resolve(ctx.source)
                                        .first()

                        player.walkSpeed = FloatArgumentType.getFloat(ctx, "speed") / 10

                        return@executes Command.SINGLE_SUCCESS
                    }))
            .then(Commands.literal("flight")
                .then(Commands.argument("speed", FloatArgumentType.floatArg(-10.0f, 10.0f))
                    .executes { ctx ->
                        val player = ctx.getArgument("player", PlayerSelectorArgumentResolver::class.java)
                            .resolve(ctx.source)
                            .first()

                        player.flySpeed = FloatArgumentType.getFloat(ctx, "speed") / 10

                        return@executes Command.SINGLE_SUCCESS
                    })))
        .build()
}
