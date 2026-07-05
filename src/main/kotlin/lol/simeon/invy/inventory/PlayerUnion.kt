package lol.simeon.invy.inventory

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.util.UUID

/**
 * A union of an offline and an optional online player.
 */
class PlayerUnion(val offlinePlayer: OfflinePlayer, val onlinePlayer: Player?) {

    fun isOnline(): Boolean {
        return onlinePlayer != null
    }

    fun exists(): Boolean {
        return offlinePlayer.hasPlayedBefore() || isOnline()
    }

    companion object {

        fun byUuid(uuid: UUID): PlayerUnion {
            val onlinePlayer = Bukkit.getPlayer(uuid)
            val offlinePlayer = onlinePlayer ?: Bukkit.getOfflinePlayer(uuid)

            return PlayerUnion(offlinePlayer, onlinePlayer)
        }

        fun byName(name: String): PlayerUnion {
            val onlinePlayer = Bukkit.getOnlinePlayers().firstOrNull {
                it.name.equals(name, ignoreCase = true)
            }
            val offlinePlayer = onlinePlayer ?: Bukkit.getOfflinePlayer(name)

            return PlayerUnion(offlinePlayer, onlinePlayer)
        }
    }
}
