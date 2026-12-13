package net.donila.friend.move;

import java.util.List;
import net.minecraft.core.BlockPos;

public record Move(net.minecraft.core.BlockPos from, net.minecraft.core.BlockPos to, double cost, Move.Kind kind, List<net.minecraft.core.BlockPos> breaks) {
   public Move(net.minecraft.core.BlockPos from, net.minecraft.core.BlockPos to, double cost, Move.Kind kind) {
      this(from, to, cost, kind, List.of());
   }

   public Move breaking(List<net.minecraft.core.BlockPos> cells) {
      return new Move(this.from, this.to, this.cost, this.kind, cells.isEmpty() ? List.of() : List.copyOf(cells));
   }

   public static enum Kind {
      WALK,
      DIAGONAL,
      ASCEND,
      DESCEND,
      JUMP,
      DROP,
      DIG,
      DOOR,
      SWIM,
      LADDER,
      BRIDGE,
      PILLAR,
      STEP_OUT,
      DRY_SHAFT;
   }
}
