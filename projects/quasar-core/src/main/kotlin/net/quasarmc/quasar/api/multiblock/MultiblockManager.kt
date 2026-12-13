package net.quasarmc.quasar.api.multiblock

import com.destroystokyo.paper.event.server.ServerTickEndEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

/**
 * MultiblockManager (MBM) handles the ticking of loaded Multiblocks. Only register once on Plugin startup!
 */
// Thanks for coming up with the idea, X!
// TODO(Starri): Restrict class to only one instance.
// TODO(Starri): make less shitty even though this works
sealed class MultiblockManager : Listener {

	companion object {

		// :goo;
		private val evilAndIntimidatingSetOfDoom: MutableSet<Multiblock> = mutableSetOf()

		/** Registers a Multiblock instance. Returns Boolean on success. */
		fun register(mb: Multiblock): Boolean {
			return evilAndIntimidatingSetOfDoom.add(mb)
		}

		/** Unregisters a Multiblock instance. Returns Boolean on success. */
		fun unregister(mb: Multiblock): Boolean {
			return evilAndIntimidatingSetOfDoom.remove(mb)
		}

	}

	/** Calls multiblock ticking. */
	@EventHandler
	private fun onTickEnd(ev: ServerTickEndEvent) {

		tick()
		if (ev.tickNumber % 20 == 0) { slowTick() }

	}

	/** Called every game tick. */
	private fun tick() {
		evilAndIntimidatingSetOfDoom.forEach { mb ->
			mb.tick()
		}
	}

	/** Called every twenty game ticks. */
	private fun slowTick() {
		evilAndIntimidatingSetOfDoom.forEach { mb ->
			mb.slowTick()
		}
	}

}
