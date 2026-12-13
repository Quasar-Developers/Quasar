package net.quasarmc.quasar.api.multiblock

import org.bukkit.World
import org.bukkit.util.BlockVector
import org.bukkit.util.Vector

/**
	A
 */
open class Multiblock(

	val pos: BlockVector,
	val world: World,
	val type: Int?, // TODO(Starri): Multiblock types and structures.

) {

	// helper functions
	// currently used by mbc item
    companion object {

		// TODO(Starri): Call MBC creation+registration in Chunk PDC on item placement.
		//               We can lookup the core's Vector in the Chunk PDC on block placement
		//               and further initialize the multiblock from there.

		/**
		 * Handles registration of a MBC into Chunk PDC.
		 */
		fun createCore(pos: BlockVector) {
			BlockVector(1,3,2)
			MultiblockManager.register(
				TODO()
			)
		}

		/**
		 * Handles removal of a MBC from Chunk PDC.
		 */
		fun destroyCore(pos: BlockVector) {
			MultiblockManager.unregister(
				TODO()
			)
		}

	}

	/** Called every game tick. No-Op by default. */
	open fun tick() {}

	/** Called every twenty game ticks. No-Op by default. */
	open fun slowTick() {}

}
