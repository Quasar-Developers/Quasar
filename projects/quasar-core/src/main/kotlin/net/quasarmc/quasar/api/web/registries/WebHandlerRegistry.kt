package net.quasarmc.quasar.api.web.registries

import net.quasarmc.quasar.api.keyOf
import net.quasarmc.quasar.api.registration.SimpleCustomRegistry
import net.quasarmc.quasar.api.resource.webhandlers.ResourcePackWebHandler

object WebHandlerRegistry : SimpleCustomRegistry<WebHandler>(keyOf("quasar.api", "web_handler"), "quasar.api") {
    val RESOURCE_PACK = registerHardcoded("resource_pack") { ResourcePackWebHandler }
}
