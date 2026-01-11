package lol.simeon.invy.inventory

import org.bukkit.inventory.Inventory
import java.util.UUID

data class InventorySession(
    val targetId: UUID,
    val invRef: Inventory,
)
