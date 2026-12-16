package net.quasarmc.quasar.core.administration.items

import net.quasarmc.quasar.api.item.CustomItemBehaviorType
import net.quasarmc.quasar.api.toVector
import net.quasarmc.quasar.api.util.component.CustomComponentMap
import org.bukkit.*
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
    companion object {
        /**
         * Stupid hack to handle a click firing both a LEFT_CLICK_BLOCK and LEFT_CLICK_AIR event
         * in lieu of an actual working solution.
         */
        var lastPlayer: Player? = null
        var lastTick: Int = 0
    }

    val MAX_DISTANCE = 16 * 30; // 30 chunks

    override val permissions = listOf("quasar.core.admin.navigation_wand")

    override fun onInteract(ev: PlayerInteractEvent) {
        if (lastPlayer == ev.player && lastTick == Bukkit.getCurrentTick() || // evil hack
            !doPermissionCheck(ev.player, ev.hand))
            return

        if (ev.action == Action.LEFT_CLICK_BLOCK || ev.action == Action.LEFT_CLICK_AIR) {
            if (ev.action == Action.LEFT_CLICK_BLOCK && ev.useInteractedBlock() == Event.Result.DENY)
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
                // TODO(XWH): implement direct thing to set location with relative rotation
                //            needs nms i think
                val finalLocation = fixLocation(
                    result.hitPosition.toLocation(ev.player.world, ev.player.yaw, ev.player.pitch),
                    result.hitBlockFace!!,
                    ev.player
                )

                if (!ev.player.isSneaking) {
                    ev.player.teleport(finalLocation)
                } else {
                    ev.player.world.spawnParticle(
                        Particle.DUST,
                        result.hitPosition.toLocation(ev.player.world, ev.player.yaw, ev.player.pitch),
                        0,
                        0.0, 0.0, 0.0,
                        Particle.DustOptions(Color.RED, 4.0f)
                    )
                    ev.player.world.spawnParticle(
                        Particle.DUST,
                        finalLocation,
                        0,
                        0.0, 0.0, 0.0,
                        Particle.DustOptions(Color.BLUE, 4.0f)
                    )
                }
            }
        } else if (ev.action == Action.RIGHT_CLICK_BLOCK || ev.action == Action.RIGHT_CLICK_AIR) {
            var target = ev.player.world.rayTraceBlocks(
                ev.player.eyeLocation,
                ev.player.location.rotation.toVector().multiply(MAX_DISTANCE),
                MAX_DISTANCE.toDouble(),
                FluidCollisionMode.NEVER,
                true
            )
            if (target == null)
                return

            // raytrace through blocks
            var attempt = 0
            var location = Location(ev.player.world, 6565.0, 6565.0, 6565.0)
            var face = target.hitBlockFace!!
            while (target != null && attempt < 5) {
                attempt += 1
                location = target.hitPosition.toLocation(ev.player.world)
                    .add(ev.player.location.rotation.toVector().multiply(1.0001))
                face = target.hitBlockFace!!

                target = ev.player.world.rayTraceBlocks(
                    location,
                    ev.player.location.rotation.toVector(),
                    1.0,
                    FluidCollisionMode.NEVER,
                    true
                )
            }

            if (location.block.isSolid)
                return

            ev.player.teleport(fixLocation(location, face.oppositeFace, ev.player)
                .setRotation(ev.player.location.rotation))
        }

        lastPlayer = ev.player
        lastTick = Bukkit.getCurrentTick()

        ev.setUseInteractedBlock(Event.Result.DENY)
        ev.setUseItemInHand(Event.Result.DENY)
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
