package net.barribob.maelstrom

import net.barribob.boss.Mod
import net.barribob.boss.platform.Platform
import net.barribob.maelstrom.general.io.ConsoleLogger
import net.barribob.maelstrom.general.io.ILogger
import org.apache.logging.log4j.LogManager

object MaelstromMod {
    internal const val MODID = Mod.MODID

    val LOGGER: ILogger = ConsoleLogger(LogManager.getLogger())

    val isDevelopmentEnvironment get() = Platform.isDevelopmentEnvironment
}
