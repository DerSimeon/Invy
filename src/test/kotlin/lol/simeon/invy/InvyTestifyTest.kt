package lol.simeon.invy

import lol.simeon.testify.junit.TestifyContext
import lol.simeon.testify.junit.TestifyServer
import lol.simeon.testify.junit.shouldBeConnected
import org.junit.jupiter.api.Test

@TestifyServer(
    version = "1.21.11",
    plugins = ["build/libs/Invy-1.0-SNAPSHOT-obf.jar"],
    helperPlugin = true,
    runOnce = true,
    maxRam = "2G",
)
class InvyTestifyTest {
    @Test
    fun `plugin starts and accepts a bot`(context: TestifyContext) {
        val bot = context.connectBot("InvySmoke")

        bot.shouldBeConnected()
        bot.disconnect("smoke test complete")
    }
}
