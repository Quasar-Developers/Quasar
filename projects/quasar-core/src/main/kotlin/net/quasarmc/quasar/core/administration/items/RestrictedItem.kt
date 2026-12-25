package net.quasarmc.quasar.core.administration.items

import net.quasarmc.quasar.api.item.CustomItem
import net.quasarmc.quasar.api.item.CustomItemBehaviorType
import net.quasarmc.quasar.api.util.component.CustomComponentMap
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack

/**
 * An item that requires certain permissions to use
 */
abstract class RestrictedItem(
    identifier: NamespacedKey,
    prototype: ItemStack,
    behavior: CustomComponentMap<CustomItemBehaviorType<Any>, Any>,
) : CustomItem(identifier, prototype, behavior) {
    /**
     * Permissions to check for.
     */
    abstract val permissions: Iterable<String>

    /**
     * Run the permission check.
     *
     * @param player     The player that failed the permission check
     * @param hand       The hand the player is holding the item in
     *
     * @return Returns true if the check passed.
     */
    fun doPermissionCheck(player: Player, hand: EquipmentSlot?): Boolean {
        for (permission in permissions)
            if (!player.hasPermission(permission))
                if (!onPermissionCheckFail(player, permission, hand))
                    return false

        return true
    }

    /**
     * Override to modify the behavior of an item when the permission check fails.
     *
     * @param player     The player that failed the permission check
     * @param permission The permission that the player lacks
     * @param hand       The hand the player is holding the item in
     *
     * @return If true, cancels the failure and allows the item to be used as long as other permission checks pass.
     */
    open fun onPermissionCheckFail(player: Player, permission: String, hand: EquipmentSlot?): Boolean {
        player.sendRichMessage("<c:red><b><i>You do not have <c:green><hover:show_text:$permission>[permission]</hover></c> to use this item</i></b></c>")
        return false
    }
}
