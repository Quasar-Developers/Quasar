package net.quasarmc.quasar.api.web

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

    fun init() {
        server = HttpServer.create(InetSocketAddress(
            QuasarPlugin.plugin.config.getString("web.address"),
            QuasarPlugin.plugin.config.getInt("web.port")
        ), 100)
        server.start()
    }

    @EventHandler
    fun onRegistryReload(ev: EndReloadEvent) {
        for ((identifier, handler) in WebHandlerRegistry) {
            server.createContext("/$identifier/") {
                handler.handle(it)
            }
        }
    }
}
