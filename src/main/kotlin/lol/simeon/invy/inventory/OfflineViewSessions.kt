package lol.simeon.invy.inventory

import lol.simeon.invy.Invy
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import java.util.UUID

class OfflineViewSessions(
    private val plugin: Invy,
    private val offlineAccessor: OfflineAccessor,
) {
    enum class Kind { PLAYER_INV, ENDER_CHEST }

    data class Session(
        val viewerId: UUID,
        val targetId: UUID,
        val kind: Kind,
        val gui: Inventory,
    )

    private val sessionsByViewer = HashMap<UUID, Session>()
    private val viewersByTarget = HashMap<UUID, MutableSet<UUID>>() // targetId -> viewerIds
    private val pendingSave = HashSet<UUID>() // viewerId throttle

    fun getSession(viewerId: UUID): Session? = sessionsByViewer[viewerId]

    fun openOfflineInventory(target: OfflinePlayer, viewer: Player) {
        // if target is online, do not do offline editing
        if (target.player != null) {
            viewer.sendMessage("§c${target.name ?: "That player"} is online now. Use live invsee instead.")
            return
        }

        val gui = Bukkit.createInventory(
            null,
            45,
            Component.text("Inventory: ${target.name ?: target.uniqueId}")
        )

        val contents41 = offlineAccessor.readInventory(target)
        for (i in 0 until 41) gui.setItem(i, contents41[i])

        startSession(viewer, target, Kind.PLAYER_INV, gui)
        viewer.openInventory(gui)
    }

    fun openOfflineEnderChest(target: OfflinePlayer, viewer: Player) {
        if (target.player != null) {
            viewer.sendMessage("§c${target.name ?: "That player"} is online now. Use live endersee instead.")
            return
        }

        val gui = Bukkit.createInventory(
            null,
            27,
            Component.text("EnderChest: ${target.name ?: target.uniqueId}")
        )

        val contents27 = offlineAccessor.readEnderChest(target)
        for (i in 0 until 27) gui.setItem(i, contents27[i])

        startSession(viewer, target, Kind.ENDER_CHEST, gui)
        viewer.openInventory(gui)
    }

    private fun startSession(viewer: Player, target: OfflinePlayer, kind: Kind, gui: Inventory) {
        // close any existing session for viewer
        endSession(viewer.uniqueId, closeInventory = false, save = true)

        val s = Session(viewer.uniqueId, target.uniqueId, kind, gui)
        sessionsByViewer[viewer.uniqueId] = s

        viewersByTarget.getOrPut(target.uniqueId) { HashSet() }.add(viewer.uniqueId)
    }

    fun isViewingSessionTop(viewer: Player, s: Session): Boolean {
        return viewer.openInventory.topInventory === s.gui
    }

    fun requestSave(viewerId: UUID) {
        if (!pendingSave.add(viewerId)) return

        Bukkit.getScheduler().runTask(plugin, Runnable {
            pendingSave.remove(viewerId)
            val s = sessionsByViewer[viewerId] ?: return@Runnable
            saveSession(s)
        })
    }

    fun endSession(viewerId: UUID, closeInventory: Boolean, save: Boolean) {
        val s = sessionsByViewer.remove(viewerId) ?: return

        viewersByTarget[s.targetId]?.let { set ->
            set.remove(viewerId)
            if (set.isEmpty()) viewersByTarget.remove(s.targetId)
        }

        pendingSave.remove(viewerId)

        if (save) saveSession(s)

        if (closeInventory) {
            Bukkit.getPlayer(viewerId)?.closeInventory()
        }
    }

    fun closeAllForTargetOnline(targetId: UUID, message: Component) {
        val viewers = viewersByTarget[targetId]?.toList().orEmpty()
        for (viewerId in viewers) {
            val viewer = Bukkit.getPlayer(viewerId)
            if (viewer != null && viewer.isOnline) {
                viewer.sendMessage(message)
                endSession(viewerId, closeInventory = true, save = false)
            } else {
                endSession(viewerId, closeInventory = false, save = false)
            }
        }
    }

    private fun saveSession(s: Session) {
        val target = Bukkit.getOfflinePlayer(s.targetId)

        // refuse to write if player is now online
        if (target.player != null) return

        when (s.kind) {
            Kind.PLAYER_INV -> offlineAccessor.writeInventory(target, guiTo41(s.gui))
            Kind.ENDER_CHEST -> offlineAccessor.writeEnderChest(target, guiTo27(s.gui))
        }
    }

    private fun guiTo41(gui: Inventory): Array<ItemStack?> =
        arrayOfNulls<ItemStack>(41).also { out ->
            for (i in 0 until 41) out[i] = gui.getItem(i)
        }

    private fun guiTo27(gui: Inventory): Array<ItemStack?> =
        arrayOfNulls<ItemStack>(27).also { out ->
            for (i in 0 until 27) out[i] = gui.getItem(i)
        }

    fun closeAll() {
        val viewers = sessionsByViewer.keys.toList()
        for (viewerId in viewers) {
            endSession(viewerId, closeInventory = true, save = true)
        }
    }
}