package net.barribob.boss.block

import net.barribob.boss.Mod
import net.barribob.boss.utils.ModUtils
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.sounds.BlockSoundSets
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.material.MapColor

object ModBlocks {
    private fun key(name: String): ResourceKey<Block> = ResourceKey.create(Registries.BLOCK, Mod.identifier(name))
    private fun props(name: String) = BlockBehaviour.Properties.of().setId(key(name))
    private fun copy(name: String, block: Block) = BlockBehaviour.Properties.ofFullCopy(block).setId(key(name))

    val obsidilithRune = ObsidilithRuneBlock(props("obsidilith_rune").mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(50.0F, 1200.0F))
    val voidBlossom = VoidBlossomBlock(props("void_blossom").mapColor(MapColor.COLOR_BLACK).instabreak().noCollision().lightLevel { 11 }.sound(BlockSoundSets.SPORE_BLOSSOM))
    val vineWall = VineWallBlock(props("vine_wall").mapColor(MapColor.COLOR_GREEN).sound(BlockSoundSets.WOOD).strength(2.0f, 6.0f))
    val obsidilithSummonBlock = ObsidilithSummonBlock(copy("obsidilith_end_frame", Blocks.END_PORTAL_FRAME))
    val gauntletBlackstone = GauntletBlackstoneBlock(props("gauntlet_blackstone").mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(50.0F, 1200.0F))
    val sealedBlackstone = Block(copy("sealed_blackstone", Blocks.BEDROCK))
    val chiseledStoneAltar = ChiseledStoneAltarBlock(
        copy("chiseled_stone_altar", Blocks.BEDROCK)
            .lightLevel { if (it.getValue(BlockStateProperties.LIT)) 11 else 0 })

    lateinit var mobWardEntityType: BlockEntityType<ChunkCacheBlockEntity>
    private val mobWardBlockEntityFactory = BlockEntityType.BlockEntitySupplier { pos, state ->
        ChunkCacheBlockEntity(mobWard, mobWardEntityType, pos, state)
    }
    val mobWard: MobWardBlock = MobWardBlock(mobWardBlockEntityFactory, props("mob_ward").mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops()
        .noOcclusion()
        .lightLevel { 15 }
        .strength(10.0F, 1200.0F))

    lateinit var monolithEntityType: BlockEntityType<ChunkCacheBlockEntity>
    private val monolithBlockEntityFactory = BlockEntityType.BlockEntitySupplier { pos, state ->
        ChunkCacheBlockEntity(monolithBlock, monolithEntityType, pos, state)
    }
    val monolithBlock: MonolithBlock = MonolithBlock(monolithBlockEntityFactory, props("monolith_block").mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops()
        .noOcclusion()
        .lightLevel { 4 }
        .strength(10.0F, 1200.0F))

    lateinit var levitationBlockEntityType: BlockEntityType<LevitationBlockEntity>
    private val levitationBlockEntityFactory = BlockEntityType.BlockEntitySupplier { pos, state ->
        LevitationBlockEntity(levitationBlock, levitationBlockEntityType, pos, state)
    }
    val levitationBlock: LevitationBlock = LevitationBlock(levitationBlockEntityFactory, props("levitation_block").mapColor(MapColor.COLOR_BLUE).requiresCorrectToolForDrops()
        .noOcclusion()
        .lightLevel { 4 }
        .strength(10.0F, 1200.0F))

    lateinit var voidBlossomSummonBlockEntityType: BlockEntityType<VoidBlossomSummonBlockEntity>
    private val voidBlossomSummonBlockEntityFactory = BlockEntityType.BlockEntitySupplier { pos, state ->
        VoidBlossomSummonBlockEntity(voidBlossomSummonBlockEntityType, pos, state)
    }
    val voidBlossomSummonBlock = VoidBlossomSummonBlock(voidBlossomSummonBlockEntityFactory, copy("void_blossom_block", Blocks.BEDROCK))

    lateinit var voidLilyBlockEntityType: BlockEntityType<VoidLilyBlockEntity>
    private val voidLilyBlockEntityFactory = BlockEntityType.BlockEntitySupplier { pos, state ->
        VoidLilyBlockEntity(voidLilyBlockEntityType, pos, state)
    }
    val voidLilyBlock = VoidLilyBlock(voidLilyBlockEntityFactory,
        props("void_lily").noCollision().randomTicks().instabreak()
            .sound(BlockSoundSets.GRASS).lightLevel { 8 })

    fun init() {
        registerBlockAndItem(Mod.identifier("obsidilith_rune"), obsidilithRune)
        registerBlockAndItem(Mod.identifier("obsidilith_end_frame"), obsidilithSummonBlock)
        registerBlockAndItem(Mod.identifier("gauntlet_blackstone"), gauntletBlackstone)
        registerBlockAndItem(Mod.identifier("sealed_blackstone"), sealedBlackstone)
        registerBlockAndItem(Mod.identifier("chiseled_stone_altar"), chiseledStoneAltar)
        registerBlockAndItem(Mod.identifier("void_blossom"), voidBlossom)
        registerBlockAndItem(Mod.identifier("vine_wall"), vineWall)

        val mobWardId = Mod.identifier("mob_ward")
        val monolithBlockId = Mod.identifier("monolith_block")
        val levitationBlockId = Mod.identifier("levitation_block")
        val voidBlossomBlockId = Mod.identifier("void_blossom_block")
        val voidLilyBlockId = Mod.identifier("void_lily")

        registerBlockAndItem(mobWardId, mobWard, true)
        registerBlockAndItem(monolithBlockId, monolithBlock, true)
        registerBlockAndItem(levitationBlockId, levitationBlock, true)
        registerBlockAndItem(voidBlossomBlockId, voidBlossomSummonBlock, false)
        registerBlockAndItem(voidLilyBlockId, voidLilyBlock, true)

        mobWardEntityType = registerBlockEntityType(mobWardId, mobWardBlockEntityFactory, mobWard)
        monolithEntityType = registerBlockEntityType(monolithBlockId, monolithBlockEntityFactory, monolithBlock)
        levitationBlockEntityType = registerBlockEntityType(levitationBlockId, levitationBlockEntityFactory, levitationBlock)
        voidBlossomSummonBlockEntityType = registerBlockEntityType(voidBlossomBlockId, voidBlossomSummonBlockEntityFactory, voidBlossomSummonBlock)
        voidLilyBlockEntityType = registerBlockEntityType(voidLilyBlockId, voidLilyBlockEntityFactory, voidLilyBlock)
    }

    private fun <T : BlockEntity> registerBlockEntityType(identifier: Identifier, factory: BlockEntityType.BlockEntitySupplier<T>, block: Block): BlockEntityType<T> {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, identifier, BlockEntityType(factory, setOf(block)))
    }

    private fun registerBlockAndItem(identifier: Identifier, block: Block, addToItemGroup: Boolean = false) {
        Registry.register(BuiltInRegistries.BLOCK, identifier, block)
        val blockItem = net.barribob.boss.utils.TooltipBlockItem(block, Item.Properties().setId(ResourceKey.create(Registries.ITEM, identifier)).useBlockDescriptionPrefix())
        Registry.register(BuiltInRegistries.ITEM, identifier, blockItem)
        if (addToItemGroup) ModUtils.addItemToGroup(blockItem)
    }
}
