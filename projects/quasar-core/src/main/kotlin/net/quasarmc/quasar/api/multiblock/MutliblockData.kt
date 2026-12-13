package net.quasarmc.quasar.api.multiblock

import org.bukkit.Chunk
import org.bukkit.NamespacedKey

/** Chunk PDC Abstraction layer for Multiblocks. */
object MutliblockData {

	/// Schema Info Thing
	/// Rotation(r) Mapping: `0-North, 1-East, 2-South, 3-West`
    /// PDC Header (Position): `xxx,yyy,zzz,r`
	/// PDC Sub-Header (Type): `multiblock_type_string`
	/// PDC Post Sub-Header (Data): Specific to implementation.

	/**
	 * Write multiblock data to the given chunk. Returns Boolean on success.
	 *
	 *
	 */
	fun write(mb: Multiblock, data: List<String>?): Boolean {
		val chunk = mb.world.getChunkAtAsync(mb.pos.blockX.floorDiv(4), mb.pos.blockZ.floorDiv(4))

		chunk.join().persistentDataContainer.set(TODO("NYI"), TODO("NYI"))
	}

	/**
	 * Attempt to read Multiblock at given position. Returns null on failure or Multiblock on success.
	 *
	 *
	 */
	fun read(): Multiblock? {
		return TODO("NYI")
	}

}
