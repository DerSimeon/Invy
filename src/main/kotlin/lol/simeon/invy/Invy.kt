package lol.simeon.invy

import org.bukkit.plugin.java.JavaPlugin

class Invy : JavaPlugin() {

    val loader: InvyLoader = InvyLoader(this)

    override fun onEnable() {
        loader.initLoader()
    }

    override fun onDisable() {
        loader.shutdown()
    }
}