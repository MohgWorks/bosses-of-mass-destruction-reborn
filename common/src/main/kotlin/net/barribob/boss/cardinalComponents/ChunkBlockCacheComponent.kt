package net.barribob.boss.cardinalComponents

import net.minecraft.world.level.block.Block
import net.minecraft.core.BlockPos
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level

class ChunkBlockCacheComponent(val world: Level) {
    private val map = hashMapOf<ChunkPos, HashMap<Block, MutableSet<BlockPos>>>()

    fun addToChunk(chunkPos: ChunkPos, block: Block, pos: BlockPos) {
        val chunk = map[chunkPos] ?: hashMapOf()
        val blocks = chunk[block] ?: mutableSetOf()
        blocks.add(pos)
        chunk[block] = blocks
        map[chunkPos] = chunk
    }

    fun getBlocksFromChunk(chunkPos: ChunkPos, block: Block): List<BlockPos> = map[chunkPos]?.get(block)?.toList() ?: listOf()

    fun removeFromChunk(chunkPos: ChunkPos, block: Block, pos: BlockPos) {
        map[chunkPos]?.get(block)?.remove(pos)
    }


}