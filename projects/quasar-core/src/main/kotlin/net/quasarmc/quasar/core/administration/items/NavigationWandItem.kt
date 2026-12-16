package net.quasarmc.quasar.core.administration.items

import net.quasarmc.quasar.api.item.CustomItemBehaviorType
import net.quasarmc.quasar.api.toVector
import net.quasarmc.quasar.api.util.component.CustomComponentMap
import org.bukkit.FluidCollisionMode
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.block.BlockFace
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.ItemStack
import kotlin.math.ceil
import kotlin.math.floor

class NavigationWandItem(
    identifier: NamespacedKey,
    prototype: ItemStack,
    behavior: CustomComponentMap<CustomItemBehaviorType<Any>, Any>
) : RestrictedItem(identifier, prototype, behavior) {
    val MAX_DISTANCE = 16 * 30; // 30 chunks

    override val permissions = listOf("quasar.core.admin.navigation_wand")

    override fun onInteract(ev: PlayerInteractEvent) {
        if (!(ev.action == Action.LEFT_CLICK_BLOCK || ev.action == Action.LEFT_CLICK_AIR) ||
            ev.action == Action.LEFT_CLICK_BLOCK && ev.useInteractedBlock() == Event.Result.DENY ||
            !doPermissionCheck(ev.player, ev.hand))
            return

        println(ev.player.location.rotation)
        println(ev.player.location.rotation.toVector())

        val result = ev.player.world.rayTraceBlocks(
            ev.player.eyeLocation,
            ev.player.location.rotation.toVector().multiply(MAX_DISTANCE),
            MAX_DISTANCE.toDouble(),
            FluidCollisionMode.NEVER,
            true
        )
        if (result != null) {
            //ev.player.world.spawnParticle(Particle.LARGE_SMOKE, result.hitPosition.toLocation(ev.player.world, ev.player.yaw, ev.player.pitch), 0, 0.0, 0.0, 0.0)
            // TODO(XWH): implement direct thing to set location with relative rotation
            //            needs nms i think
            ev.player.teleport(fixLocation(
                result.hitPosition.toLocation(ev.player.world, ev.player.yaw, ev.player.pitch),
                result.hitBlockFace!!,
                ev.player
            ))
        }

        ev.setUseInteractedBlock(Event.Result.DENY)
    }

    fun fixLocation(loc: Location, face: BlockFace, player: Player): Location {
        val loc = loc.clone()

        // correct partially clipping into targeted block
        if (face == BlockFace.SOUTH) {
            loc.z += player.width / 2
        } else if (face == BlockFace.NORTH) {
            loc.z -= player.width / 2
        } else if (face == BlockFace.WEST) {
            loc.x -= player.width / 2
        } else if (face == BlockFace.EAST) {
            loc.x += player.width / 2
        }

        // correct y value
        if (face == BlockFace.DOWN) {
            loc.y -= player.height
        } else if (face != BlockFace.UP) {
            loc.y -= player.eyeHeight
        }

        // if in a block clamp to integer values so they can be pushed out
        // what if jonabug?? affected players can write the code to fix it themselves :godo:
        if (loc.block.isSolid) {
            loc.y = ceil(loc.y)
            while (loc.block.isSolid)
                loc.y += 1
        } else if (loc.clone().add(0.0, player.height, 0.0).block.isSolid) {
            loc.y = floor(loc.y)
            while (loc.clone().add(0.0, player.height, 0.0).block.isSolid)
                loc.y -= 1
        }

        return loc
    }

    class Builder(
        identifier: NamespacedKey,
        material: Material
    ) : CustomItemBuilder<Builder, NavigationWandItem>(identifier, material) {
        override fun build(): NavigationWandItem {
            val item = NavigationWandItem(identifier, ItemStack.of(material), behavior.build())

            augment(item)

            return item
        }
    }
}
