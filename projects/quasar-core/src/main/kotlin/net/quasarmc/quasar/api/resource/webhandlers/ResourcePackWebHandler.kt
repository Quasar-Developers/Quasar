package net.quasarmc.quasar.api.resource.webhandlers

import com.sun.net.httpserver.HttpExchange
import net.quasarmc.quasar.api.resource.registries.ResourcePackRegistry
import net.quasarmc.quasar.api.web.registries.WebHandler
import net.quasarmc.quasar.core.QuasarPlugin

/**
 * Responds to resource pack download requests.
 */
object ResourcePackWebHandler : WebHandler() {
    override fun handle(exchange: HttpExchange) {
        val hash = exchange.requestURI.path.split("/").last()

        val pack = ResourcePackRegistry.cacheByHash[hash]
        if (pack != null && pack.buffer != null) {
            exchange.sendResponseHeaders(200, 0)
            exchange.responseBody.write(pack.buffer)
        } else {
            exchange.sendResponseHeaders(404, 0)
            QuasarPlugin.LOGGER.warning("Client requested invalid resource pack hash \"$hash\", this may indicate a misconfigured server.")
        }

        exchange.responseBody.close()
    }
}
