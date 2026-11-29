package net.quasarmc.quasar.core.administration.fakeop.commands

import com.mojang.brigadier.Command
import io.papermc.paper.command.brigadier.Commands
import net.quasarmc.quasar.core.administration.commands.CommandObject
import net.quasarmc.quasar.core.administration.fakeop.FakeOperatorPermissionsManager

object FakeOpCommand : CommandObject() {
    override val command = Commands.literal("fakeop")
        .requires {
            for (level in 4 downTo 0)
                if (it.sender.hasPermission("quasar.core.admin.fakeop.$level"))
                    return@requires true

            return@requires false
        }
        .then(Commands.literal("refresh")
            .executes {
                FakeOperatorPermissionsManager.resendPermissions(it.source.playerOrThrow)

                it.source.sender.sendRichMessage("Refreshed fakeop permission level.")

                return@executes Command.SINGLE_SUCCESS
            })
        .build()
}