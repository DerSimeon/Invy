package lol.simeon.invy.listeners

import lol.simeon.invy.Invy
import lol.simeon.invy.inventory.OfflineViewSessions
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent

class OfflineViewHandler(
    instance: Invy,
    private val sessions: OfflineViewSessions,
) : Listener {

    val miniMessage: MiniMessage = MiniMessage.miniMessage()

    init {
        Bukkit.getPluginManager().registerEvents(this, instance)
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onClick(e: InventoryClickEvent) {
        val viewer = e.whoClicked as? Player ?: return
        val s = sessions.getSession(viewer.uniqueId) ?: return
        if (!sessions.isViewingSessionTop(viewer, s)) return

        // Bukkit applies changes after the event, so save 1 tick later (throttled)
        sessions.requestSave(viewer.uniqueId)
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onDrag(e: InventoryDragEvent) {
        val viewer = e.whoClicked as? Player ?: return
        val s = sessions.getSession(viewer.uniqueId) ?: return
        if (!sessions.isViewingSessionTop(viewer, s)) return

        sessions.requestSave(viewer.uniqueId)
    }

    @EventHandler
    fun onClose(e: InventoryCloseEvent) {
        val viewer = e.player as? Player ?: return
        val s = sessions.getSession(viewer.uniqueId) ?: return
        // only react to "our" GUI, not any inventory close
        if (!sessions.isViewingSessionTop(viewer, s)) return

        sessions.endSession(viewer.uniqueId, closeInventory = false, save = true)
    }

    @EventHandler
    fun onViewerQuit(e: PlayerQuitEvent) {
        sessions.endSession(e.player.uniqueId, closeInventory = false, save = false)
    }

    @EventHandler
    fun onTargetJoin(e: PlayerJoinEvent) {
        val targetId = e.player.uniqueId
        sessions.closeAllForTargetOnline(
            targetId,
            miniMessage.deserialize("<red>The player <bold>${e.player.name}</bold> has come online. Offline inventory editing session closed.</red>")
        )
    }
}