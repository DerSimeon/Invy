package lol.simeon.invy.commands

import dev.triumphteam.cmd.bukkit.annotation.Permission
import dev.triumphteam.cmd.core.annotations.Command
import dev.triumphteam.cmd.core.annotations.Suggestion
import lol.simeon.invy.Invy
import lol.simeon.invy.inventory.PlayerUnion
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.entity.Player
import java.util.UUID

@Command("invy")
class InvyCommand(val instance: Invy) {

    val miniMessage: MiniMessage = MiniMessage.miniMessage()

    @Command
    @Permission("invy.use")
    fun handleBase(player: Player) {
        val message = miniMessage.deserialize(
            """
            <gold><bold>Invy - Inventory Spy</bold></gold>
            <yellow>/invy ec &lt;player/uuid&gt;</yellow> - open the ender chest of a player
            <yellow>/invy inv &lt;player/uuid&gt;</yellow> - open the inventory of a player
            """.trimIndent()
        )
        player.sendMessage(message)
    }

    @Command("inventory", alias = ["inv"])
    @Permission("invy.invsee")
    fun handleInventory(player: Player, @Suggestion("invy") target: String) {
        val message = miniMessage.deserialize(
            "<green>Opening inventory of <bold>$target</bold>...</green>"
        )
        player.sendMessage(message)

        val union = getUnion(target, player) ?: return

        instance.loader.inventoryManager.openInventoryForPlayer(union, player)
    }

    @Command("enderchest", alias = ["ec"])
    @Permission("invy.ec")
    fun handleEnderChest(player: Player, @Suggestion("invy") target: String) {
        val message = miniMessage.deserialize(
            "<green>Opening ender chest of <bold>$target</bold>...</green>"
        )
        player.sendMessage(message)

        val union = getUnion(target, player) ?: return

        instance.loader.inventoryManager.openEnderChestForPlayer(union, player)
    }

    private fun getUnion(target: String, player: Player): PlayerUnion? {
        val isUUID = target.length == 36 && target.count { it == '-' } == 4
        val union = if (isUUID) PlayerUnion.byUuid(UUID.fromString(target)) else PlayerUnion.byName(target)

        if (!union.exists()) {
            val errorMessage = miniMessage.deserialize(
                "<red>Player <bold>$target</bold> not found.</red>"
            )
            player.sendMessage(errorMessage)
            return null
        }

        return union
    }
}