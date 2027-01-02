package net.quasarmc.quasar.api.web

import com.sun.net.httpserver.HttpContext
import com.sun.net.httpserver.HttpServer
import net.quasarmc.quasar.api.registration.events.EndReloadEvent
import net.quasarmc.quasar.api.web.registries.WebHandlerRegistry
import net.quasarmc.quasar.core.QuasarPlugin
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import java.net.InetSocketAddress

/**
 * Manager class for the integrated web server.
 */
object WebManager : Listener {
    lateinit var server: HttpServer

    val contexts = ArrayList<HttpContext>()

    fun init() {
        server = HttpServer.create(InetSocketAddress(
            QuasarPlugin.plugin.config.getString("web.address"),
            QuasarPlugin.plugin.config.getInt("web.port")
        ), 100)
        server.start()
    }

    @EventHandler
    fun onRegistryReload(ev: EndReloadEvent) {
        for (context in contexts)
            server.removeContext(context)
        contexts.clear()

        for ((identifier, handler) in WebHandlerRegistry) {
            contexts.add(server.createContext("/$identifier/") {
                try {
                    handler.handle(it)
                } catch (e: Exception) {
                    QuasarPlugin.LOGGER.severe("Error in web handler $identifier:\n${e.stackTraceToString()}")
                }
            })
        }
    }
}
