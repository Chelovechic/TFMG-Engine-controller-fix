package com.fix_tfmgcontroller.api;

import net.minecraft.core.BlockPos;

public interface BoundControllerAccess {
    void fix_tfmgcontroller$setBoundControllerPos(BlockPos pos);

    BlockPos fix_tfmgcontroller$getBoundControllerPos();
}
