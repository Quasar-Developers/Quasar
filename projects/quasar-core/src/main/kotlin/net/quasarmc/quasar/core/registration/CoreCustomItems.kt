package net.quasarmc.quasar.core.registration

import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers
import io.papermc.paper.registry.keys.SoundEventKeys
import net.quasarmc.quasar.api.createFormatted
import net.quasarmc.quasar.api.createFormattedLore
import net.quasarmc.quasar.api.item.CustomItem
import net.quasarmc.quasar.api.item.registries.CustomItemRegistry
import net.quasarmc.quasar.api.keyOf
import net.quasarmc.quasar.api.registration.HardcodedCustomRegistryLoader
import net.quasarmc.quasar.core.administration.items.AdminEraseEntityItem
import net.quasarmc.quasar.core.administration.items.NavigationWandItem
import net.quasarmc.quasar.core.constructiontools.PlantManipulatorItem
import org.bukkit.Material
import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.inventory.ItemRarity

/**
 * All custom items for the quasar core content.
 *
 * @see CustomItemRegistry - quasar api content / debug content
 */
object CoreCustomItems {
    val loader = HardcodedCustomRegistryLoader<CustomItem>(CustomItemRegistry);

    val TAG_ADMIN_ITEMS = loader.modifyTag(keyOf("quasar.core", "admin_items")) {
        member(
            VIRTUAL_SIN_FORGIVENESS,
            ENTITY_ERASER,
            ADMIN_PLANT_MANIPULATOR,
            NAVIGATION_WAND
        )
    }

    init {
        loader.modifyTag(CustomItemRegistry.TAG_DEBUG_ITEMS) {
            reference(TAG_ADMIN_ITEMS)
        }
    }

    val VIRTUAL_SIN_FORGIVENESS = loader.register(keyOf("quasar.core", "virtual_sin_forgiveness")) {
        AdminEraseEntityItem.Builder(keyOf("quasar.core", "virtual_sin_forgiveness"), Material.POISONOUS_POTATO)
            .deleteInventory(false)
            .deleteLoot(false)
            .sound(SoundEventKeys.ENTITY_WARDEN_SONIC_BOOM.key())
            .spawnParticles(true)
            .setComponent(DataComponentTypes.ITEM_MODEL, keyOf("quasar", "beam"))
            .setComponent(DataComponentTypes.ITEM_NAME, createFormatted("Virtual Sin Forgiveness"))
            .setComponent(DataComponentTypes.CUSTOM_NAME, createFormatted("<!i><b><c:white><shadow:green>Virtual Sin Forgiveness</shadow></c></b></!i>"))
            .setComponent(DataComponentTypes.LORE, createFormattedLore("""
                <c:yellow><b>You know what it does.</b></c>
                
                <c:dark_purple><i>"<c:green>TRUST me you should definitely turn violent and kill everyone with this.</c>"</i></c>
            """.trimIndent()))
            .setComponent(DataComponentTypes.RARITY, ItemRarity.EPIC)
            .setComponent(DataComponentTypes.MAX_STACK_SIZE, 1)
            .setComponent(DataComponentTypes.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.itemAttributes()
                .addModifier(Attribute.ATTACK_DAMAGE, AttributeModifier(
                    keyOf("quasar", "attack_damage"),
                    Double.MAX_VALUE / 100,
                    AttributeModifier.Operation.ADD_NUMBER))
                .addModifier(Attribute.ATTACK_SPEED, AttributeModifier(
                    keyOf("quasar", "attack_speed"),
                    Double.MAX_VALUE / 100,
                    AttributeModifier.Operation.ADD_NUMBER))
                .build())
            .removeComponent(DataComponentTypes.FOOD)
            .removeComponent(DataComponentTypes.CONSUMABLE)
            .build()
    }

    val ENTITY_ERASER = loader.register(keyOf("quasar.core", "entity_eraser")) {
        AdminEraseEntityItem.Builder(keyOf("quasar.core", "entity_eraser"), Material.POISONOUS_POTATO)
            .deleteLoot(true)
            .deleteInventory(false)
            .setComponent(DataComponentTypes.ITEM_MODEL, keyOf("minecraft", "iron_ingot"))
            .setComponent(DataComponentTypes.ITEM_NAME, createFormatted("Entity Eraser"))
            .setComponent(DataComponentTypes.LORE, createFormattedLore("""
                <c:yellow>Kills entities and removes their loot.</c>
                
                <c:dark_purple><i>"Raiders hate this one simple trick"</i></c>
            """.trimIndent()))
            .setComponent(DataComponentTypes.RARITY, ItemRarity.EPIC)
            .setComponent(DataComponentTypes.MAX_STACK_SIZE, 1)
            .removeComponent(DataComponentTypes.FOOD)
            .removeComponent(DataComponentTypes.CONSUMABLE)
            .build()
    }

    val ADMIN_PLANT_MANIPULATOR = loader.register(keyOf("quasar.core", "admin_plant_manipulator")) {
        PlantManipulatorItem.Builder(keyOf("quasar.core", "admin_plant_manipulator"), Material.POISONOUS_POTATO)
            .setComponent(DataComponentTypes.ITEM_MODEL, keyOf("minecraft", "shears"))
            .setComponent(DataComponentTypes.ITEM_NAME, createFormatted("Admin Plant Manipulator"))
            .setComponent(DataComponentTypes.LORE, createFormattedLore("""
                <c:yellow>Manipulates plants.</c>
                
                <c:grey>LMB:</c> Cut from current block.
                <c:grey>RMB:</c> Cut until current block.
                <c:grey>MMB:</c> Grow one block
                
                <c:grey>Any operation on a vine will lock it and stop it from growing on its own.</c>
                <c:grey>Pressing RMB on the tip of a vine will do this without changing the vine.</c>
                
                <c:dark_purple><i>"All that grinding towards HV just for <b>this</b>??????"</i></c>
            """.trimIndent()))
            .setComponent(DataComponentTypes.RARITY, ItemRarity.EPIC)
            .setComponent(DataComponentTypes.MAX_STACK_SIZE, 1)
            .removeComponent(DataComponentTypes.FOOD)
            .removeComponent(DataComponentTypes.CONSUMABLE)
            .build()
    }

    val NAVIGATION_WAND = loader.register(keyOf("quasar.core", "navigation_wand")) {
        NavigationWandItem.Builder(keyOf("quasar.core", "navigation_wand"), Material.POISONOUS_POTATO)
            .setComponent(DataComponentTypes.ITEM_MODEL, keyOf("minecraft", "compass"))
            .setComponent(DataComponentTypes.ITEM_NAME, createFormatted("Navigation Wand"))
            .setComponent(DataComponentTypes.LORE, createFormattedLore("""
                <c:yellow>WorldEdit navwand but evil.</c>
                
                <c:grey>LMB:</c> Teleport to clicked location.
                <c:grey>RMB:</c> Clip through blocks.
                
                <c:dark_purple><i>"<c:green>I'm going to patch Worldedit FUCK I hate this thing</c>"</i></c>
            """.trimIndent()))
            .setComponent(DataComponentTypes.RARITY, ItemRarity.EPIC)
            .setComponent(DataComponentTypes.MAX_STACK_SIZE, 1)
            .removeComponent(DataComponentTypes.FOOD)
            .removeComponent(DataComponentTypes.CONSUMABLE)
            .build()
    }
}
