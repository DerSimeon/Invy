package lol.simeon.invy.inventory

import com.mojang.authlib.GameProfile
import net.minecraft.server.level.ClientInformation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.EquipmentSlot
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.craftbukkit.CraftServer
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.inventory.ItemStack
import java.util.*

class OfflineAccessor {
    private fun craftServer(): CraftServer {
        return Bukkit.getServer() as CraftServer
    }

    private fun createOfflineServerPlayer(uuid: UUID, name: String?): ServerPlayer {
        val server = craftServer()
        val level = server.server.overworld()
        val profile = GameProfile(uuid, name ?: uuid.toString().take(16))

        // ClientInformation brauchst du hier nur, damit createPlayer läuft.
        // In Mojang mappings heißt das "ClientInformation".
        val clientInfo = ClientInformation.createDefault()

        // Erstellt einen ServerPlayer, ohne ihn "einloggen" zu lassen.
        return ServerPlayer(
            server.server,
            level,
            profile,
            clientInfo
        )
    }

    /**
     * Lädt Playerdaten von Disk in einen "offline" ServerPlayer.
     * Gibt null zurück, wenn er nicht ladbar ist.
     */
    private fun loadOfflinePlayerData(p: ServerPlayer): Boolean {
        if (Bukkit.getPlayer(p.uuid)?.hasPlayedBefore() == false) {
            return false
        }
        p.bukkitEntity.loadData()
        return true
    }

    private fun saveOfflinePlayerData(p: ServerPlayer) {
        p.bukkitEntity.saveData()
    }

    fun readInventory(target: OfflinePlayer): Array<ItemStack?> {
        val nms = createOfflineServerPlayer(target.uniqueId, target.name)
        if (!loadOfflinePlayerData(nms)) {
            return arrayOfNulls(41)
        }

        val inv = nms.inventory
        // PlayerInventory: main (36) + armor (4) + offhand (1) = 41
        val out = arrayOfNulls<ItemStack>(41)

        // main 0..35
        for (i in 0 until 36) {
            out[i] = CraftItemStack.asBukkitCopy(inv.getItem(i))
        }
        // armor 36..39
        for (i in 0 until 4) {
            out[36 + i] = CraftItemStack.asBukkitCopy(inv.armorContents[i])
        }
        // offhand 40
        out[40] = CraftItemStack.asBukkitCopy(inv.equipment[EquipmentSlot.OFFHAND])

        return out
    }

    fun writeInventory(target: OfflinePlayer, contents41: Array<ItemStack?>) {
        require(contents41.size == 41) { "Expected 41 slots (36 main + 4 armor + 1 offhand)" }

        val nms = createOfflineServerPlayer(target.uniqueId, target.name)
        if (!loadOfflinePlayerData(nms)) {
            return
        }

        val inv = nms.inventory

        // main 0..35
        for (i in 0 until 36) {
            inv.setItem(i, CraftItemStack.asNMSCopy(contents41[i]))
        }
        // armor 0..3
        for (i in 0 until 4) {
            inv.armorContents[i] = CraftItemStack.asNMSCopy(contents41[36 + i])
        }
        // offhand
        inv.equipment[EquipmentSlot.OFFHAND] = CraftItemStack.asNMSCopy(contents41[40])

        saveOfflinePlayerData(nms)
    }

    fun readEnderChest(target: OfflinePlayer): Array<ItemStack?> {
        val nms = createOfflineServerPlayer(target.uniqueId, target.name)
        if (!loadOfflinePlayerData(nms)) {
            return arrayOfNulls(27)
        }

        val ec = nms.enderChestInventory
        val out = arrayOfNulls<ItemStack>(27)
        for (i in 0 until 27) {
            out[i] = CraftItemStack.asBukkitCopy(ec.getItem(i))
        }
        return out
    }

    fun writeEnderChest(target: OfflinePlayer, contents27: Array<ItemStack?>) {
        require(contents27.size == 27) { "Expected 27 slots for ender chest" }

        val nms = createOfflineServerPlayer(target.uniqueId, target.name)
        if (!loadOfflinePlayerData(nms)) {
            return
        }

        val ec = nms.enderChestInventory
        for (i in 0 until 27) {
            ec.setItem(i, CraftItemStack.asNMSCopy(contents27[i]))
        }

        saveOfflinePlayerData(nms)
    }
}