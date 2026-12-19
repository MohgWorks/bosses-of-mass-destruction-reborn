package net.barribob.boss

import me.shedaniel.autoconfig.AutoConfig
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer
import net.barribob.boss.block.ModBlocks
import net.barribob.boss.config.ModConfig
import net.barribob.boss.item.ModItems
import net.barribob.boss.loot.ModLoot
import net.barribob.boss.mob.Entities
import net.barribob.boss.particle.Particles
import net.barribob.boss.sound.ModSounds
import net.barribob.boss.utils.ModStructures
import net.barribob.boss.utils.NetworkUtils
import net.barribob.boss.utils.Vec3dNetworkHandler
import net.barribob.maelstrom.general.io.ConsoleLogger
import net.minecraft.resources.Identifier
import org.apache.logging.log4j.LogManager

object Mod {
    const val MODID = "bosses_of_mass_destruction"

    val LOGGER = ConsoleLogger(LogManager.getLogger())

    val structures: ModStructures = ModStructures()
    val sounds: ModSounds = ModSounds()
    val items: ModItems = ModItems()
    val loot: ModLoot = ModLoot()

    val networkUtils = NetworkUtils()
    val vec3dNetwork = Vec3dNetworkHandler()

    fun identifier(path: String): Identifier = Identifier.fromNamespaceAndPath(MODID, path)

    private var configRegistered = false

    /** Loads the config. Safe to call more than once. */
    fun initConfig() {
        if (configRegistered) return
        configRegistered = true
        AutoConfig.register(ModConfig::class.java, ::JanksonConfigSerializer)
        AutoConfig.getConfigHolder(ModConfig::class.java).config.postInit()
        AutoConfig.getConfigHolder(ModConfig::class.java).save()
    }

    /** Registers everything into the vanilla registries. Each loader calls this once while they are open. */
    @JvmStatic
    fun init() {
        initConfig()
        Mod.sounds.init()
        Particles.init()
        ModBlocks.init()
        Entities.init()
        Mod.items.init()
        Mod.structures.init()
    }
}
