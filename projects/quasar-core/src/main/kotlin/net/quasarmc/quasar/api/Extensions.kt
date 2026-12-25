package net.quasarmc.quasar.api

import com.mojang.brigadier.StringReader
import io.papermc.paper.datacomponent.item.ItemLore
import io.papermc.paper.math.Rotation
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.minecraft.resources.Identifier
import org.bukkit.NamespacedKey
import org.bukkit.block.Block
import org.bukkit.block.data.BlockData
import org.bukkit.util.Vector
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shorthand for constructing a [NamespacedKey]
 */
fun keyOf(namespace: String, key: String) = NamespacedKey(namespace, key)

/**
 * Format text with minimessage
 */
fun createFormatted(text: String): Component = MiniMessage.miniMessage().deserialize(text)

/**
 * Format multiline text and split it into lines
 */
fun createFormattedLines(text: String): List<Component> = text.split('\n').map { createFormatted(it) }

/**
 * Format lore text.
 */
fun createFormattedLore(text: String): ItemLore = ItemLore.lore(text.split('\n').map { createFormatted("<!i><c:white>$it</c></!i>") })

/**
 * Check if a reader is at the end of the string or the next character is whitespace
 */
fun StringReader.isAtArgumentEnd(): Boolean = !this.canRead() || this.peek() == ' '

/**
 * Convert a NMS namespaced key to a Bukkit namespaced key
 */
fun Identifier.toBukkitKey(): NamespacedKey = NamespacedKey(this.namespace, this.path)

fun NamespacedKey.toNMSKey(): Identifier = Identifier.fromNamespaceAndPath(this.namespace, this.key)

/**
 * Mutate a block's blockstate.
 *
 * @throws IllegalArgumentException The blockdata did not match the specified type
 */
inline fun <reified TData : BlockData> Block.mutateData(mutator: (state: TData) -> Unit): Block {
    val data = this.blockData
    if (data !is TData)
        throw IllegalArgumentException("Expected blockdata to be ${TData::class.java.simpleName} but got ${data.javaClass.simpleName}")

    this.blockData = data.apply(mutator)

    return this
}

/**
 * Mutate a block's blockstate without type checking.
 */
inline fun <reified TData : BlockData> Block.mutateDataUnsafe(mutator: (state: TData) -> Unit): Block {
    this.blockData = (this.blockData as TData).apply(mutator)
    return this
}

/**
 * Mutate a block's blockstate if it matches the specified type
 */
inline fun <reified TData : BlockData> Block.mutateDataIfMatches(mutator: (state: TData) -> Unit): Block {
    val data = this.blockData
    if (data !is TData)
        return this

    this.blockData = data.apply(mutator)

    return this
}

/**
 * Convert a rotation into a vector
 */
fun Rotation.toVector(): Vector {
    val yawRad = (yaw() + 90) / 180 * Math.PI
    val pitchRad = pitch() / 180 * Math.PI

    return Vector(
        cos(yawRad) * cos(-pitchRad),
        sin(-pitchRad),
        sin(yawRad) * cos(-pitchRad)
    )
}
