package net.barribob.boss.render

import net.barribob.maelstrom.static_utilities.MathUtils
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.resources.Identifier
import net.minecraft.util.Mth
import net.minecraft.world.BossEvent

class NodeBossBarRenderer(
    private val entityTypeKey: String,
    private val hpPercentages: List<Float>,
    private val noteTexture: Identifier,
    private val textureSize: Int,
) {
    /** Draws the bar with phase dividers. Returns true when this renderer handled the bar. Sourced from BossHealthOverlay.extractBar. */
    fun drawBar(graphics: GuiGraphicsExtractor, x: Int, y: Int, bossBar: BossEvent): Boolean {
        val barContent = bossBar.name?.contents ?: return false
        if (barContent !is TranslatableContents || barContent.key != entityTypeKey) return false
        val color = bossBar.color.name.lowercase()
        graphics.blitSprite(GuiPipeline.TEXTURED, Identifier.withDefaultNamespace("boss_bar/${color}_background"), 182, 5, 0, 0, x, y, 182, 5)
        val i = Mth.lerpDiscrete(bossBar.progress, 0, 182)
        if (i > 0) {
            graphics.blitSprite(GuiPipeline.TEXTURED, Identifier.withDefaultNamespace("boss_bar/${color}_progress"), 182, 5, 0, 0, x, y, i, 5)
        }
        renderBossNodes(bossBar, graphics, x, y)
        return true
    }

    private fun renderBossNodes(bossBar: BossEvent, graphics: GuiGraphicsExtractor, x: Int, y: Int) {
        val steppedPercentage = (192 * MathUtils.roundedStep(bossBar.progress, hpPercentages, true)).toInt() + 7
        graphics.blit(GuiPipeline.TEXTURED, noteTexture, x - 3, y - 1, 0f, 0f, steppedPercentage, 7, textureSize, textureSize)
        val steppedPercentageReverse = 192 - steppedPercentage
        graphics.blit(
            GuiPipeline.TEXTURED, noteTexture, x - 3 + steppedPercentage, y - 1,
            steppedPercentage.toFloat(), 7f, steppedPercentageReverse, 7, textureSize, textureSize,
        )
    }
}
