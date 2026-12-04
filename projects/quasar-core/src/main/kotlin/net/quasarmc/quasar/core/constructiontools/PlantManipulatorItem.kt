package net.quasarmc.quasar.core.constructiontools

import io.papermc.paper.event.player.PlayerPickBlockEvent
import net.quasarmc.quasar.api.item.CustomItem
import net.quasarmc.quasar.api.item.CustomItemBehaviorType
import net.quasarmc.quasar.api.mutateDataUnsafe
import net.quasarmc.quasar.api.util.component.CustomComponentMap
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.block.Block
import org.bukkit.block.data.Ageable
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.ItemStack

/**
 * Stops certain plants from growing.
 *
 * This code is awful holy shit.
 */
class PlantManipulatorItem(
    identifier: NamespacedKey,
    prototype: ItemStack,
    behavior: CustomComponentMap<CustomItemBehaviorType<Any>, Any>
) : CustomItem(identifier, prototype, behavior) {
    private val tips = setOf(Material.CAVE_VINES, Material.KELP, Material.TWISTING_VINES, Material.WEEPING_VINES)
    private val stems = setOf(Material.CAVE_VINES_PLANT, Material.KELP_PLANT, Material.TWISTING_VINES_PLANT, Material.WEEPING_VINES_PLANT)
    private val towardsRoot = mapOf(
        Material.CAVE_VINES           to  1,
        Material.CAVE_VINES_PLANT     to  1,
        Material.KELP_PLANT           to -1,
        Material.KELP                 to -1,
        Material.TWISTING_VINES       to -1,
        Material.TWISTING_VINES_PLANT to -1,
        Material.WEEPING_VINES        to  1,
        Material.WEEPING_VINES_PLANT  to  1
    )
    private val toStems = mapOf(
        Material.CAVE_VINES           to Material.CAVE_VINES_PLANT,
        Material.CAVE_VINES_PLANT     to Material.CAVE_VINES_PLANT,
        Material.KELP_PLANT           to Material.KELP_PLANT,
        Material.KELP                 to Material.KELP_PLANT,
        Material.TWISTING_VINES       to Material.TWISTING_VINES_PLANT,
        Material.TWISTING_VINES_PLANT to Material.TWISTING_VINES_PLANT,
        Material.WEEPING_VINES        to Material.WEEPING_VINES_PLANT,
        Material.WEEPING_VINES_PLANT  to Material.WEEPING_VINES_PLANT
    )
    private val toTips = mapOf(
        Material.CAVE_VINES           to Material.CAVE_VINES,
        Material.CAVE_VINES_PLANT     to Material.CAVE_VINES,
        Material.KELP_PLANT           to Material.KELP,
        Material.KELP                 to Material.KELP,
        Material.TWISTING_VINES       to Material.TWISTING_VINES,
        Material.TWISTING_VINES_PLANT to Material.TWISTING_VINES,
        Material.WEEPING_VINES        to Material.WEEPING_VINES,
        Material.WEEPING_VINES_PLANT  to Material.WEEPING_VINES
    )
    private val needsWater = mapOf(
        Material.CAVE_VINES           to false,
        Material.CAVE_VINES_PLANT     to false,
        Material.KELP_PLANT           to true,
        Material.KELP                 to true,
        Material.TWISTING_VINES       to false,
        Material.TWISTING_VINES_PLANT to false,
        Material.WEEPING_VINES        to false,
        Material.WEEPING_VINES_PLANT  to false
    )

    override fun onInteract(ev: PlayerInteractEvent) {
        val block = ev.clickedBlock ?: return
        val rootStride = towardsRoot[block.type]!!
        val emptyMaterial = if (needsWater[block.type]!!) { Material.WATER } else { Material.AIR }

        ev.isCancelled = true

        if (ev.action == Action.LEFT_CLICK_BLOCK) {
            block.type = emptyMaterial

            block.getRelative(0, rootStride, 0).takeIf { it.type in tips }?.mutateDataUnsafe<Ageable> {
                it.age = 25
            }

            cut(block.getRelative(0, -rootStride, 0), -rootStride, emptyMaterial)
        } else if (ev.action == Action.RIGHT_CLICK_BLOCK) {
            cut(block.getRelative(0, -rootStride, 0), -rootStride, emptyMaterial)

            block.type = toTips[block.type]!!
            block.mutateDataUnsafe<Ageable> {
                it.age = 25
            }
        }
    }

    override fun onPickBlock(ev: PlayerPickBlockEvent) {
        if (ev.block.type !in tips && ev.block.type !in stems)
            return

        ev.isCancelled = true

        var last = ev.block
        while (last.type in stems)
            last = last.getRelative(0, -towardsRoot[ev.block.type]!!, 0)

        val newTip = last.getRelative(0, -towardsRoot[ev.block.type]!!, 0)
        if (newTip.type != if (needsWater[ev.block.type]!!) { Material.WATER } else { Material.AIR })
            return

        last.type = toStems[ev.block.type]!!
        newTip.type = toTips[ev.block.type]!!

        newTip.mutateDataUnsafe<Ageable> { it.age = 25 }
    }

    private fun cut(block: Block, stride: Int, replacement: Material) {
        var cursor = block
        while (cursor.type in tips || cursor.type in stems) {
            cursor.type = replacement
            cursor = cursor.getRelative(0, stride, 0)
        }
    }

    class Builder(identifier: NamespacedKey, material: Material) : CustomItemBuilder<Builder, PlantManipulatorItem>(identifier, material) {
        override fun build(): PlantManipulatorItem {
            val item = PlantManipulatorItem(identifier, ItemStack.of(material), behavior.build())

            augment(item)

            return item
        }
    }
}
