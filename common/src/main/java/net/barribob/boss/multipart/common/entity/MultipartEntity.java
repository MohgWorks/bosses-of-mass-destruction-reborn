package net.barribob.boss.multipart.common.entity;

import net.barribob.boss.multipart.common.util.CompoundOrientedBox;
import net.minecraft.world.phys.AABB;

public interface MultipartEntity {
    CompoundOrientedBox getCompoundBoundingBox(AABB bounds);
}
