package com.officialmrlyco.composegestureplayer.core

/**
 * Defines a reusable bundle of gestures.
 * This allows developers to swap the entire UX paradigm (e.g., YouTube vs TikTok) with a single line of code.
 */
interface GesturePlugin {
    
    val pluginName: String
    
    /**
     * Called by the GestureEngine to register this plugin's specific behaviors.
     */
    fun applyTo(engine: GestureEngine)
}

/**
 * Extension function to easily apply a plugin to an engine.
 */
fun GestureEngine.applyPlugin(plugin: GesturePlugin) {
    plugin.applyTo(this)
}
