package lol.simeon.invy

import dev.triumphteam.cmd.bukkit.BukkitCommandManager
import dev.triumphteam.cmd.core.suggestion.SuggestionKey
import lol.simeon.invy.commands.InvyCommand
import lol.simeon.invy.inventory.InventoryManager
import lol.simeon.invy.inventory.OfflineAccessor
import lol.simeon.invy.inventory.OfflineViewSessions
import lol.simeon.invy.listeners.OfflineViewHandler
import lol.simeon.invy.listeners.RemoteInventorySyncHandler
import org.bukkit.command.CommandSender

class InvyLoader(val instance: Invy) {

    val inventoryManager: InventoryManager = InventoryManager(instance)
    val remoteInventorySyncHandler: RemoteInventorySyncHandler = RemoteInventorySyncHandler(instance)
    val offlineAccessor: OfflineAccessor = OfflineAccessor()
    val offlineViewSessions: OfflineViewSessions = OfflineViewSessions(instance, offlineAccessor)
    val bukkitCommandManager: BukkitCommandManager<CommandSender> = BukkitCommandManager.create(instance)

    fun initLoader() {
        bukkitCommandManager.registerSuggestion(SuggestionKey.of("invy")) {
            val suggestions = mutableListOf<String>()
            suggestions.addAll(instance.server.onlinePlayers.map { it.name })
            suggestions.addAll(instance.server.offlinePlayers.map { it.name ?: "" })
            suggestions.filter { it.isNotEmpty() }
        }
        bukkitCommandManager.registerCommand(InvyCommand(instance))
        OfflineViewHandler(instance, offlineViewSessions)
    }

    fun shutdown() {
        offlineViewSessions.closeAll()
    }
}