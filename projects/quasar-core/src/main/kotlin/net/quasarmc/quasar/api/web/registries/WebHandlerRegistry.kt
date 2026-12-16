package net.quasarmc.quasar.api.web.registries

import net.quasarmc.quasar.api.keyOf
import net.quasarmc.quasar.api.registration.SimpleCustomRegistry

object WebHandlerRegistry : SimpleCustomRegistry<WebHandler>(keyOf("quasar.api", "web_handler"), "quasar.api") {

}
