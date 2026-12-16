package net.quasarmc.quasar.api.item.registries

import io.papermc.paper.datacomponent.DataComponentTypes
import net.quasarmc.quasar.api.createFormatted
import net.quasarmc.quasar.api.createFormattedLore
import net.quasarmc.quasar.api.item.CustomItem
import net.quasarmc.quasar.api.keyOf
import net.quasarmc.quasar.api.registration.SimpleCustomRegistry
import org.bukkit.Material
import org.bukkit.inventory.ItemRarity

object CustomItemRegistry : SimpleCustomRegistry<CustomItem>(keyOf("quasar.api", "item"), "quasar.api") {
    val TAG_DEBUG_ITEMS = tagHardcoded("debug_items") {
        member(DEBUG_ITEM)
    }

    val DEBUG_ITEM = registerHardcoded("debug_item") {
        CustomItem.Builder(keyOf("quasar.api", "debug_item"), Material.POISONOUS_POTATO)
            .setComponent(DataComponentTypes.ITEM_MODEL, keyOf("quasar", "debug"))
            .setComponent(DataComponentTypes.ITEM_NAME, createFormatted("debug item"))
            .setComponent(DataComponentTypes.LORE, createFormattedLore("""
                <c:red><b>You shouldn't have this!!!</b></c:red>
                
                Some kind of <c:green>perfectly generic object</c>. It's completely
                useless and does absolutely nothing. If you see this, then
                <c:red>something is probably wrong with the plugin</c>.
                
                <c:dark_purple><i>"You clearly don't own a <!i>████████████████</!i>."</i></c>
            """.trimIndent()))
            .setComponent(DataComponentTypes.RARITY, ItemRarity.EPIC)
            .setComponent(DataComponentTypes.MAX_STACK_SIZE, 1)
            .removeComponent(DataComponentTypes.FOOD)
            .removeComponent(DataComponentTypes.CONSUMABLE)
            .setBehavior(CustomItemBehaviorTypeRegistry.DEBUG_CUSTOM_DATA, mapOf(
                keyOf("quasar.api", "works") to true
            ))
            .build()
    }
}
