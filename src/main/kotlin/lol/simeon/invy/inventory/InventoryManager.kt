package lol.simeon.invy.inventory

import lol.simeon.invy.Invy
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

class InventoryManager(val instance: Invy) {

    fun openInventoryForPlayer(playerUnion: PlayerUnion, viewer: Player) {
        if (playerUnion.isOnline()) {
            openOnlineInventory(playerUnion.onlinePlayer!!, viewer)
        } else {
            openOfflineInventory(playerUnion.offlinePlayer, viewer)
        }
    }

    fun openEnderChestForPlayer(playerUnion: PlayerUnion, viewer: Player) {
        if (playerUnion.isOnline()) {
            openOnlineEnderChest(playerUnion.onlinePlayer!!, viewer)
        } else {
            openOfflineEnderChest(playerUnion.offlinePlayer.player!!, viewer)
        }
    }

    private fun openOnlineInventory(onlinePlayer: Player, viewer: Player) {
        instance.loader.remoteInventorySyncHandler.track(viewer, onlinePlayer, onlinePlayer.inventory)
        viewer.openInventory(onlinePlayer.inventory)
    }

    private fun openOfflineInventory(offlinePlayer: OfflinePlayer, viewer: Player) {
        instance.loader.offlineViewSessions.openOfflineInventory(offlinePlayer, viewer)
    }

    private fun openOnlineEnderChest(onlinePlayer: Player, viewer: Player) {
        instance.loader.remoteInventorySyncHandler.track(viewer, onlinePlayer, onlinePlayer.enderChest)
        viewer.openInventory(onlinePlayer.enderChest)
    }

    private fun openOfflineEnderChest(offlinePlayer: OfflinePlayer, viewer: Player) {
        instance.loader.offlineViewSessions.openOfflineEnderChest(offlinePlayer, viewer)
    }


}