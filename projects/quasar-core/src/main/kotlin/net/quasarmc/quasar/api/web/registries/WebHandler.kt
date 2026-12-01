package net.quasarmc.quasar.api.web.registries

import com.sun.net.httpserver.HttpExchange

/**
 * A single web handler, controlling a single top-level namespace:key
 */
abstract class WebHandler {
    /**
     * Handle a low-level HTTP exchange.
     */
    abstract fun handle(exchange: HttpExchange);
}
