package net.donila.friend.client;

import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.donila.friend.client.GeometryBuffers;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.phys.HitResult.Type;

@Environment(EnvType.CLIENT)
public final class ВерстакПризрак {
   private static final int АЛЬФА = 120;
   private static boolean ждёт;
   private static boolean печка;

   private ВерстакПризрак() {
   }

   public static void показ(boolean on, boolean печь) {
      ждёт = on;
      печка = печь;
   }

   public static void forget() {
      ждёт = false;
   }

   public static void render(LevelRenderContext context) {
      if (ждёт) {
         net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
         net.minecraft.client.multiplayer.ClientLevel мир = net.minecraft.client.Minecraft.getInstance().level;
         net.donila.friend.client.QueuedGeometry буферы = new net.donila.friend.client.QueuedGeometry();
         try {
            if (мир != null
               && буферы != null
               && mc.player != null
               && mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult прицел
               && прицел.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
               net.minecraft.core.BlockPos клетка = мир.getBlockState(прицел.getBlockPos()).canBeReplaced()
                  ? прицел.getBlockPos()
                  : прицел.getBlockPos().relative(прицел.getDirection());
               net.minecraft.world.level.block.state.BlockState верстак = (печка ? net.minecraft.world.level.block.Blocks.FURNACE : net.minecraft.world.level.block.Blocks.CRAFTING_TABLE).defaultBlockState();
               net.minecraft.client.renderer.block.dispatch.BlockStateModel модель = mc.getModelManager().getBlockStateModelSet().get(верстак);
               net.minecraft.world.phys.Vec3 камера = context.levelState().cameraRenderState.pos;
               var кисть = new Прозрачно(буферы.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.translucentMovingBlock()), можно(мир, клетка));
               var renderer = new net.minecraft.client.renderer.block.ModelBlockRenderer(true, false, mc.getBlockColors());
               renderer.tesselateBlock(кисть::putBlockBakedQuad,
                  (float)(клетка.getX() - камера.x), (float)(клетка.getY() - камера.y), (float)(клетка.getZ() - камера.z),
                  мир, клетка, верстак, модель, верстак.getSeed(клетка));
            }
         } finally {
            буферы.submit(new com.mojang.blaze3d.vertex.PoseStack(), context.submitNodeCollector());
         }
      }
   }

   private static boolean можно(net.minecraft.client.multiplayer.ClientLevel мир, net.minecraft.core.BlockPos p) {
      net.minecraft.world.level.block.state.BlockState там = мир.getBlockState(p);
      return там.canBeReplaced()
            && там.getFluidState().isEmpty()
            && мир.getBlockState(p.below()).isFaceSturdy(мир, p.below(), net.minecraft.core.Direction.UP)
         ? мир.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(p), e -> e instanceof net.minecraft.world.entity.player.Player || e instanceof BoryaEntity).isEmpty()
         : false;
   }

   @Environment(EnvType.CLIENT)
   private record Прозрачно(com.mojang.blaze3d.vertex.VertexConsumer кисть, boolean можно) implements com.mojang.blaze3d.vertex.VertexConsumer {
      private int цвет(int a, int r, int g, int b) {
         int альфа = a * 120 / 255;
         return this.можно ? альфа << 24 | r << 16 | g << 8 | b : альфа << 24 | r << 16 | g * 2 / 5 << 8 | b * 2 / 5;
      }

      public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float x, float y, float z) {
         this.кисть.addVertex(x, y, z);
         return this;
      }

      public com.mojang.blaze3d.vertex.VertexConsumer setColor(int r, int g, int b, int a) {
         int ц = this.цвет(a, r, g, b);
         this.кисть.setColor(ц >> 16 & 0xFF, ц >> 8 & 0xFF, ц & 0xFF, ц >>> 24);
         return this;
      }

      public com.mojang.blaze3d.vertex.VertexConsumer setColor(int argb) {
         this.кисть.setColor(this.цвет(argb >>> 24, argb >> 16 & 255, argb >> 8 & 255, argb & 255));
         return this;
      }

      public com.mojang.blaze3d.vertex.VertexConsumer setLineWidth(float width) {
         this.кисть.setLineWidth(width);
         return this;
      }

      public com.mojang.blaze3d.vertex.VertexConsumer setUv(float u, float v) {
         this.кисть.setUv(u, v);
         return this;
      }

      public com.mojang.blaze3d.vertex.VertexConsumer setUv1(int u, int v) {
         this.кисть.setUv1(u, v);
         return this;
      }

      public com.mojang.blaze3d.vertex.VertexConsumer setUv2(int u, int v) {
         this.кисть.setUv2(u, v);
         return this;
      }

      public com.mojang.blaze3d.vertex.VertexConsumer setUv3(float u, float v) {
         this.кисть.setUv3(u, v);
         return this;
      }

      public com.mojang.blaze3d.vertex.VertexConsumer setNormal(float x, float y, float z) {
         this.кисть.setNormal(x, y, z);
         return this;
      }

      public void addVertex(float x, float y, float z, int цвет, float u, float v, int overlay, int light, float nx, float ny, float nz) {
         this.кисть.addVertex(x, y, z, this.цвет(цвет >>> 24, цвет >> 16 & 0xFF, цвет >> 8 & 0xFF, цвет & 0xFF), u, v, overlay, light, nx, ny, nz);
      }
   }
}
