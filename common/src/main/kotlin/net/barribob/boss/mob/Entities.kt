package net.barribob.boss.mob

import net.minecraft.resources.ResourceKey
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.barribob.boss.projectile.SporeBallProjectile
import net.barribob.boss.projectile.PetalBladeProjectile
import me.shedaniel.autoconfig.AutoConfig
import net.barribob.boss.Mod
import net.barribob.boss.config.ModConfig
import net.barribob.boss.item.ChargedEnderPearlEntity
import net.barribob.boss.item.SoulStarEntity
import net.barribob.boss.mob.mobs.gauntlet.*
import net.barribob.boss.mob.mobs.lich.*
import net.barribob.boss.mob.mobs.obsidilith.ObsidilithEntity
import net.barribob.boss.mob.mobs.void_blossom.*
import net.barribob.boss.projectile.*
import net.barribob.boss.projectile.comet.CometCodeAnimations
import net.barribob.boss.projectile.comet.CometProjectile
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.monster.Monster
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Registry
import net.minecraft.world.level.Level
import net.minecraft.server.level.ServerLevel

object Entities {
    private val mobConfig get() = AutoConfig.getConfigHolder(ModConfig::class.java).config

    lateinit var LICH: EntityType<LichEntity>
    lateinit var MAGIC_MISSILE: EntityType<MagicMissileProjectile>
    lateinit var COMET: EntityType<CometProjectile>
    lateinit var SOUL_STAR: EntityType<SoulStarEntity>
    lateinit var CHARGED_ENDER_PEARL: EntityType<ChargedEnderPearlEntity>
    lateinit var OBSIDILITH: EntityType<ObsidilithEntity>
    lateinit var GAUNTLET: EntityType<GauntletEntity>
    lateinit var VOID_BLOSSOM: EntityType<VoidBlossomEntity>
    lateinit var SPORE_BALL: EntityType<SporeBallProjectile>
    lateinit var PETAL_BLADE: EntityType<PetalBladeProjectile>


    val killCounter by lazy { LichKillCounter(mobConfig.lichConfig.summonMechanic) }

    private fun <T : Entity> register(name: String, builder: EntityType.Builder<T>): EntityType<T> {
        val key = ResourceKey.create(Registries.ENTITY_TYPE, Mod.identifier(name))
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key))
    }

    private fun <T : Entity> misc(name: String, factory: EntityType.EntityFactory<T>): EntityType<T> =
        register(name, EntityType.Builder.of(factory, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10))

    private fun <T : Entity> registerConfiguredMob(
        name: String,
        factory: EntityType.EntityFactory<T>,
        augment: (EntityType.Builder<T>) -> EntityType.Builder<T>,
    ): EntityType<T> = register(name, augment(EntityType.Builder.of(factory, MobCategory.MONSTER)))

    fun init() {
        LICH = registerConfiguredMob("lich", { type, world -> LichEntity(type, world, mobConfig.lichConfig) })
        { it.sized(1.8f, 3.0f).updateInterval(1).clientTrackingRange(10) }
        MAGIC_MISSILE = misc("blue_fireball", ::MagicMissileProjectile)
        COMET = misc("comet", ::CometProjectile)
        SOUL_STAR = misc("soul_star", ::SoulStarEntity)
        CHARGED_ENDER_PEARL = misc("charged_ender_pearl", ::ChargedEnderPearlEntity)
        OBSIDILITH = registerConfiguredMob("obsidilith", { type, world -> ObsidilithEntity(type, world, mobConfig.obsidilithConfig) })
        { it.fireImmune().sized(2.0f, 4.4f).clientTrackingRange(10) }
        GAUNTLET = registerConfiguredMob("gauntlet", { type, world -> GauntletEntity(type, world, mobConfig.gauntletConfig) })
        { it.fireImmune().sized(5.0f, 4.0f).eyeHeight(4.0f * 0.4f).clientTrackingRange(10) }
        VOID_BLOSSOM = registerConfiguredMob("void_blossom", { type, world -> VoidBlossomEntity(type, world, mobConfig.voidBlossomConfig) })
        { it.fireImmune().sized(8.0f, 10.0f).clientTrackingRange(3) }
        SPORE_BALL = misc("spore_ball", ::SporeBallProjectile)
        PETAL_BLADE = misc("petal_blade", ::PetalBladeProjectile)
    }

    /** Built on demand: NeoForge registers its own attributes after our entity types. */
    fun createAttributes(): Map<EntityType<out LivingEntity>, AttributeSupplier> {
        val out = LinkedHashMap<EntityType<out LivingEntity>, AttributeSupplier>()
        out[LICH] = Monster.createMonsterAttributes()
            .add(Attributes.FLYING_SPEED, 5.0)
            .add(Attributes.MAX_HEALTH, mobConfig.lichConfig.health)
            .add(Attributes.FOLLOW_RANGE, 64.0)
            .add(Attributes.ATTACK_DAMAGE, mobConfig.lichConfig.missile.damage)
            .build()

        out[OBSIDILITH] = Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, mobConfig.obsidilithConfig.health)
            .add(Attributes.FOLLOW_RANGE, 32.0)
            .add(Attributes.ATTACK_DAMAGE, mobConfig.obsidilithConfig.attack)
            .add(Attributes.KNOCKBACK_RESISTANCE, 10.0)
            .add(Attributes.ARMOR, mobConfig.obsidilithConfig.armor)
            .build()

        out[GAUNTLET] = Monster.createMonsterAttributes()
            .add(Attributes.FLYING_SPEED, 4.0)
            .add(Attributes.FOLLOW_RANGE, 48.0)
            .add(Attributes.MAX_HEALTH, mobConfig.gauntletConfig.health)
            .add(Attributes.KNOCKBACK_RESISTANCE, 10.0)
            .add(Attributes.ATTACK_DAMAGE, mobConfig.gauntletConfig.attack)
            .add(Attributes.ARMOR, mobConfig.gauntletConfig.armor)
            .build()

        out[VOID_BLOSSOM] = Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, mobConfig.voidBlossomConfig.health)
            .add(Attributes.FOLLOW_RANGE, 32.0)
            .add(Attributes.ATTACK_DAMAGE, mobConfig.voidBlossomConfig.attack)
            .add(Attributes.KNOCKBACK_RESISTANCE, 10.0)
            .add(Attributes.ARMOR, mobConfig.voidBlossomConfig.armor)
            .build()
        return out
    }

    /** Called by LivingEntityDeathMixin after any entity dies to another entity. */
    @JvmStatic
    fun onEntityKilled(level: ServerLevel, killer: Entity, killed: LivingEntity) {
        if (mobConfig.lichConfig.summonMechanic.isEnabled) killCounter.afterKilledOtherEntity(level, killer, killed)
    }
}
