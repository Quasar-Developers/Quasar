package net.quasarmc.quasar.core.administration.items

import net.quasarmc.quasar.api.item.CustomItem
import net.quasarmc.quasar.api.item.CustomItemBehaviorType
import net.quasarmc.quasar.api.mutateDataIfMatches
import net.quasarmc.quasar.api.util.component.CustomComponentMap
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.block.data.Ageable
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.inventory.ItemStack

/**
 * Stops certain plants from growing.
 */
class PlantTrimmerItem(
    identifier: NamespacedKey,
    prototype: ItemStack,
    behavior: CustomComponentMap<CustomItemBehaviorType<Any>, Any>
) : CustomItem(identifier, prototype, behavior) {
    private val offsets = mapOf(
        Material.CAVE_VINES           to  1,
        Material.CAVE_VINES_PLANT     to  1,
        Material.KELP_PLANT           to -1,
        Material.KELP                 to -1,
        Material.TWISTING_VINES       to -1,
        Material.TWISTING_VINES_PLANT to -1,
        Material.WEEPING_VINES        to  1,
        Material.WEEPING_VINES_PLANT  to  1
    )

    override fun onBlockBreak(ev: BlockBreakEvent) {
        val offset = offsets[ev.block.type] ?: return

        ev.isCancelled = true
        ev.block.breakNaturally(ev.player.activeItem)

        ev.block.getRelative(0, offset, 0).mutateDataIfMatches<Ageable> {
            it.age = 25
        }
    }

    class Builder(identifier: NamespacedKey, material: Material) : CustomItemBuilder<Builder, PlantTrimmerItem>(identifier, material) {
        override fun build(): PlantTrimmerItem {
            val item = PlantTrimmerItem(identifier, ItemStack.of(material), behavior.build())

            augment(item)

            return item
        }
    }
}
