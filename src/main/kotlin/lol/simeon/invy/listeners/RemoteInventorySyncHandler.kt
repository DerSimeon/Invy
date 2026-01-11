package lol.simeon.invy.listeners

import lol.simeon.invy.Invy
import lol.simeon.invy.inventory.InventorySession
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.Inventory
import java.util.UUID

class RemoteInventorySyncHandler(
    private val plugin: Invy,
) : Listener {

    private val sessions = HashMap<UUID, InventorySession>() // adminId -> session

    /**
     * Call this right before/after you open the inventory for the admin.
     *
     * Examples:
     *   track(admin, target, target.inventory); admin.openInventory(target.inventory)
     *   track(admin, target, target.enderChest); admin.openInventory(target.enderChest)
     */
    fun track(admin: Player, target: Player, inventory: Inventory) {
        sessions[admin.uniqueId] = InventorySession(target.uniqueId, inventory)
    }

    fun untrack(admin: Player) {
        sessions.remove(admin.uniqueId)
    }

    private fun resolve(admin: Player): Pair<Player, Inventory>? {
        val s = sessions[admin.uniqueId] ?: return null
        val target = Bukkit.getPlayer(s.targetId) ?: return null
        return target to s.invRef
    }

    private fun isViewing(admin: Player, inv: Inventory): Boolean {
        return admin.openInventory.topInventory === inv
    }

    private fun syncSoon(admin: Player, target: Player) {
        Bukkit.getScheduler().runTask(plugin, Runnable {
            if (!admin.isOnline || !target.isOnline) return@Runnable
            // Good enough for invsee + endersee: refresh both clients after the move is applied.
            admin.updateInventory()
            target.updateInventory()
        })
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onInventoryClick(e: InventoryClickEvent) {
        val admin = e.whoClicked as? Player ?: return
        val (target, inv) = resolve(admin) ?: return
        if (!isViewing(admin, inv)) return

        syncSoon(admin, target)
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onInventoryDrag(e: InventoryDragEvent) {
        val admin = e.whoClicked as? Player ?: return
        val (target, inv) = resolve(admin) ?: return
        if (!isViewing(admin, inv)) return

        syncSoon(admin, target)
    }

    @EventHandler
    fun onInventoryClose(e: InventoryCloseEvent) {
        val admin = e.player as? Player ?: return
        sessions.remove(admin.uniqueId)
    }

    @EventHandler
    fun onTargetQuit(e: PlayerQuitEvent) {
        val targetId = e.player.uniqueId

        val adminsViewing = sessions.filterValues { it.targetId == targetId }.keys.mapNotNull { Bukkit.getPlayer(it) }

        for (admin in adminsViewing) {
            sessions.remove(admin.uniqueId)
            admin.closeInventory()
        }
    }
}