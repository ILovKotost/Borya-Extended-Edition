package net.donila.friend.client.okno;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.okno.ОкноБориСостояние;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Util;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.SectionPos;
import net.minecraft.client.Camera;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.RandomSource;
import com.mojang.blaze3d.pipeline.TextureTarget;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.core.BlockPos.MutableBlockPos;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public final class КамераБори {
   static final float ВПОЛОБОРОТА = 40.0F;
   static final float НАКЛОН = 15.0F;
   static final float НАКЛОН_МИН = -10.0F;
   static final float НАКЛОН_МАКС = 80.0F;
   static final float ДАЛЬ = 4.2F;
   static final float ОБЗОР = 50.0F;
   static final float ТУМАН_ОТ = 22.0F;
   static final float ТУМАН_ДО = 30.0F;
   static final float ВЫРЕЗ = 1.25F;
   static final float ВЫРЕЗ_НЕ_ДОХОДЯ = 0.45F;
   static final float ВЫРЕЗ_ВЫШЕ_НОГ = 1.05F;
   static final float[] ЗЕМЛЯ = new float[]{0.07F, 0.06F, 0.055F};
   static final float ПОДСВЕТКА = 0.25F;
   static final int СВЕТ_БОРИ = 11;
   static final int СВЕТ_ВЕЩЕЙ = 9;
   static final int СВЕТ_СУЩЕСТВ = 9;
   private static final net.minecraft.resources.Identifier ДОЖДЬ = net.minecraft.resources.Identifier.withDefaultNamespace("textures/environment/rain.png");
   private static final net.minecraft.resources.Identifier СНЕГ = net.minecraft.resources.Identifier.withDefaultNamespace("textures/environment/snow.png");
   static final int ОСАДКИ_ВОКРУГ = 10;
   private static final float[] СТРУЙКА_X = new float[1024];
   private static final float[] СТРУЙКА_Z = new float[1024];
   static final long СТРОИТЬ_НС = 5000000L;
   static final float МЫШЬ_ВБОК = 240.0F;
   static final float МЫШЬ_ВВЕРХ = 120.0F;
   private static final float ГРАД = (float) (Math.PI / 180.0);
   private static final Long2ObjectOpenHashMap<КамераБори.Сетка> СЕТКИ;
   private static com.mojang.blaze3d.vertex.ByteBufferBuilder[] буферы;
   private static com.mojang.blaze3d.pipeline.TextureTarget картинка;
   private static com.mojang.blaze3d.pipeline.TextureTarget маска;
   private static CameraTerrain.Lighting terrainLighting;
   private static float база;
   private static float тянутоВбок;
   private static float тянутоВверх;
   private static boolean тянут;
   private static long было;
   private static net.minecraft.world.phys.Vec3 smoothPosition;
   private static int smoothEntity = -1;
   private static float небо;
   private static float водаТиков;
   private static float водаОт;
   private static float водаДо;
   static final float ВОДА_ОТ = -8.0F;
   static final float ВОДА_ДО = 96.0F;
   private static final КамераБори.КамераЧастиц КАМЕРА_ЧАСТИЦ;

   private КамераБори() {
   }

   static boolean можно() {
      return net.minecraft.client.Minecraft.getInstance().level != null;
   }

   static void взять() {
      тянут = true;
   }

   static void тянуть(double поШирине, double поВысоте) {
      тянутоВбок += (float)(поШирине * 240.0);
      тянутоВверх = net.minecraft.util.Mth.clamp(тянутоВверх + (float)(поВысоте * 120.0), -25.0F, 65.0F);
   }

   static void отпустить() {
      тянут = false;
   }

   static void закрыть() {
      ObjectIterator var0 = СЕТКИ.values().iterator();

      while (var0.hasNext()) {
         КамераБори.Сетка с = (КамераБори.Сетка)var0.next();
         освободить(с);
      }

      СЕТКИ.clear();
      МирКопия.ОН.убранные.clear();
      if (буферы != null) {
         for (com.mojang.blaze3d.vertex.ByteBufferBuilder б : буферы) {
            б.close();
         }

         буферы = null;
      }

      if (картинка != null) {
         картинка.destroyBuffers();
         картинка = null;
      }

      if (маска != null) {
         маска.destroyBuffers();
         маска = null;
      }

      база = Float.NaN;
      небо = Float.NaN;
      водаТиков = 0.0F;
      водаДо = 0.0F;
      водаОт = 0.0F;
      тянутоВбок = 0.0F;
      тянутоВверх = 0.0F;
      тянут = false;
      было = 0L;
      smoothPosition = null;
      smoothEntity = -1;
   }

   private static void освободить(КамераБори.Сетка с) {
      for (CameraMesh vb : с.слои()) {
         if (vb != null) {
            vb.close();
         }
      }
   }

   static void рисовать(net.minecraft.client.gui.GuiGraphicsExtractor g, net.minecraft.world.entity.LivingEntity кого, int x1, int y1, int x2, int y2, float доля) {
      net.minecraft.client.Minecraft игра = net.minecraft.client.Minecraft.getInstance();
      int w = x2 - x1;
      int h = y2 - y1;
      if (w > 0 && h > 0 && можно()) {
         g.nextStratum();
         long сейчас = net.minecraft.util.Util.getMillis();
         float dt = было == 0L ? 0.0F : Math.min(0.1F, (float)(сейчас - было) / 1000.0F);
         было = сейчас;
         net.minecraft.world.phys.Vec3 он = кого.getPosition(доля);
         float цель = net.minecraft.util.Mth.rotLerp(доля, кого.yBodyRotO, кого.yBodyRot) + 180.0F - 40.0F;
         база = Float.isNaN(база) ? цель : база + net.minecraft.util.Mth.wrapDegrees(цель - база) * (1.0F - (float)Math.exp(-dt / 0.5F));
         if (!тянут) {
            float тает = (float)Math.exp(-dt / 0.25F);
            тянутоВбок *= тает;
            тянутоВверх *= тает;
         }

         float поворот = база + тянутоВбок;
         float наклон = net.minecraft.util.Mth.clamp(15.0F + тянутоВверх, -10.0F, 80.0F);
         if (smoothPosition == null || smoothEntity != кого.getId() || smoothPosition.distanceTo(он) > 8.0 || dt <= 0.0f) {
            smoothPosition = он;
            smoothEntity = кого.getId();
         } else {
            smoothPosition = smoothPosition.lerp(он, 1.0 - Math.exp(-dt / 0.085));
         }
         net.minecraft.world.phys.Vec3 середина = smoothPosition.add(0.0, кого.getBbHeight() * 0.55F, 0.0);
         net.minecraft.world.phys.Vec3 камера = середина.subtract(net.minecraft.world.phys.Vec3.directionFromRotation(наклон, поворот).scale(4.2F));
         строить(камера);
         ОкноБориСостояние с = ОкноБориScreen.состояние;
         float солнце = с == null ? 0.0F : с.солнце();
         float дождь = с == null ? 0.0F : с.дождь();
         float гроза = с == null ? 0.0F : с.гроза();
         МирКопия мир = МирКопия.ОН;
         int надГоловой = мир.getBrightness(net.minecraft.world.level.LightLayer.SKY, net.minecraft.core.BlockPos.containing(он.x, он.y + кого.getEyeHeight(), он.z));
         небо = Float.isNaN(небо) ? надГоловой : небо + (надГоловой - небо) * (1.0F - (float)Math.exp(-dt / 0.6F));
         float[] вода = вода(мир, камера, dt);
         float[] фон = вода != null ? вода : фон(мир, он, солнце, дождь, гроза, небо / 15.0F);
         if (картинка == null) {
            картинка = new com.mojang.blaze3d.pipeline.TextureTarget("Borya camera", w, h, com.mojang.renderpearl.api.GpuFormat.RGBA8_UNORM, com.mojang.renderpearl.api.GpuFormat.D32_FLOAT);
            маска = new com.mojang.blaze3d.pipeline.TextureTarget("Borya camera cut mask", w, h, com.mojang.renderpearl.api.GpuFormat.RGBA8_UNORM, null);
         } else if (картинка.width != w || картинка.height != h) {
            картинка.resize(w, h);
            маска.resize(w, h);
         }

         RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(
            картинка.getColorTexture(), new org.joml.Vector4f(фон[0], фон[1], фон[2], 1),
            картинка.getDepthTexture(), 1);
         Matrix4f проекция = new Matrix4f().perspective(0.87266463F, (float)w / h, 0.05F, 128.0F);
         Matrix4f вид = new Matrix4f().rotateX(наклон * (float) (Math.PI / 180.0)).rotateY((поворот + 180.0F) * (float) (Math.PI / 180.0));
         мир(игра, проекция, вид, камера, середина, он, фон, солнце, дождь, гроза, w, h);
         вещиИБоря(игра, кого, проекция, вид, камера, середина, он, доля, поворот, наклон, фон);
         прозрачное(игра, проекция, вид, камера);
         частицы(игра, проекция, вид, камера, поворот, наклон, доля, фон);
         вставить(g, игра, x1, y1, x2, y2);
      }
   }

   private static float[] фон(МирКопия мир, net.minecraft.world.phys.Vec3 он, float солнце, float дождь, float гроза, float открыто) {
      var цвет = net.minecraft.client.Minecraft.getInstance().level.environmentAttributes()
         .getValue(net.minecraft.world.attribute.EnvironmentAttributes.SKY_COLOR, он, null);
      float яр = 0.18F + 0.82F * net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.cos(солнце * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
      float r = цвет.x() * яр;
      float g = цвет.y() * яр;
      float b = цвет.z() * яр;
      if (дождь > 0.0F) {
         float серый = (r * 0.3F + g * 0.59F + b * 0.11F) * 0.6F;
         float k = 1.0F - дождь * 0.75F;
         r = r * k + серый * (1.0F - k);
         g = g * k + серый * (1.0F - k);
         b = b * k + серый * (1.0F - k);
      }

      if (гроза > 0.0F) {
         float серый = (r * 0.3F + g * 0.59F + b * 0.11F) * 0.2F;
         float k = 1.0F - гроза * 0.75F;
         r = r * k + серый * (1.0F - k);
         g = g * k + серый * (1.0F - k);
         b = b * k + серый * (1.0F - k);
      }

      float пещера = 0.035F;
      return new float[]{
         net.minecraft.util.Mth.lerp(открыто, пещера, r), net.minecraft.util.Mth.lerp(открыто, пещера, g), net.minecraft.util.Mth.lerp(открыто, пещера * 1.25F, b)
      };
   }

   private static float[] вода(МирКопия мир, net.minecraft.world.phys.Vec3 камера, float dt) {
      net.minecraft.core.BlockPos где = net.minecraft.core.BlockPos.containing(камера);
      net.minecraft.world.level.material.FluidState в = мир.getFluidState(где);
      boolean вВоде = в.is(net.minecraft.tags.FluidTags.WATER) && камера.y < где.getY() + в.getHeight(мир, где);
      float тиков = dt * 20.0F;
      водаТиков = вВоде ? Math.min(600.0F, водаТиков + тиков) : Math.max(0.0F, водаТиков - 10.0F * тиков);
      if (!вВоде) {
         водаДо = 0.0F;
         водаОт = 0.0F;
         return null;
      } else {
         float зрение = водаТиков >= 600.0F
            ? 1.0F
            : net.minecraft.util.Mth.clamp(водаТиков / 100.0F, 0.0F, 1.0F) * 0.6F
               + (водаТиков < 100.0F ? 0.0F : net.minecraft.util.Mth.clamp((водаТиков - 100.0F) / 500.0F, 0.0F, 1.0F)) * 0.39999998F;
         водаОт = -8.0F;
         водаДо = 96.0F * Math.max(0.25F, зрение);
         net.minecraft.world.level.biome.Biome место = мир.место(где.getX(), где.getY(), где.getZ());
         int цвет = место != null ? место.getWaterColor() : 329011;
         float r = (цвет >> 16 & 0xFF) / 255.0F;
         float g = (цвет >> 8 & 0xFF) / 255.0F;
         float b = (цвет & 0xFF) / 255.0F;
         if (r > 0.0F && g > 0.0F && b > 0.0F) {
            float w = Math.min(1.0F / r, Math.min(1.0F / g, 1.0F / b));
            r = r * (1.0F - зрение) + r * w * зрение;
            g = g * (1.0F - зрение) + g * w * зрение;
            b = b * (1.0F - зрение) + b * w * зрение;
         }

         return new float[]{r, g, b};
      }
   }

   private static float водаДоля(double отКамеры) {
      return водаДо > водаОт ? (float)зажать((отКамеры - водаОт) / (водаДо - водаОт), 0.0, 1.0) : 0.0F;
   }

   private static void строить(net.minecraft.world.phys.Vec3 камера) {
      МирКопия мир = МирКопия.ОН;

      for (long где : мир.убранные.toLongArray()) {
         КамераБори.Сетка с = (КамераБори.Сетка)СЕТКИ.remove(где);
         if (с != null) {
            освободить(с);
         }
      }

      мир.убранные.clear();
      long начало = System.nanoTime();

      while (!мир.грязные.isEmpty() && System.nanoTime() - начало < 5000000L) {
         long гдеx = ближний(мир.грязные, камера);
         мир.грязные.remove(гдеx);
         КамераБори.Сетка старая = (КамераБори.Сетка)СЕТКИ.remove(гдеx);
         if (старая != null) {
            освободить(старая);
         }

         КамераБори.Сетка новая = построить(мир, гдеx, камера);
         if (новая != null) {
            СЕТКИ.put(гдеx, новая);
         }
      }
   }

   private static long ближний(LongOpenHashSet какие, net.minecraft.world.phys.Vec3 камера) {
      long лучший = 0L;
      double ближе = Double.MAX_VALUE;
      LongIterator it = какие.iterator();

      while (it.hasNext()) {
         long где = it.nextLong();
         double dx = net.minecraft.core.SectionPos.sectionToBlockCoord(net.minecraft.core.SectionPos.x(где)) + 8 - камера.x;
         double dy = net.minecraft.core.SectionPos.sectionToBlockCoord(net.minecraft.core.SectionPos.y(где)) + 8 - камера.y;
         double dz = net.minecraft.core.SectionPos.sectionToBlockCoord(net.minecraft.core.SectionPos.z(где)) + 8 - камера.z;
         double d = dx * dx + dy * dy + dz * dz;
         if (d < ближе) {
            ближе = d;
            лучший = где;
         }
      }

      return лучший;
   }

   private static КамераБори.Сетка построить(МирКопия мир, long где, net.minecraft.world.phys.Vec3 камера) {
      net.minecraft.world.level.chunk.LevelChunkSection секция = мир.секция(где);
      if (секция != null && !секция.hasOnlyAir()) {
         net.minecraft.client.Minecraft игра = net.minecraft.client.Minecraft.getInstance();
         var models = игра.getModelManager();
         var блоки = new net.minecraft.client.renderer.block.ModelBlockRenderer(true, false, игра.getBlockColors());
         var жидкости = new net.minecraft.client.renderer.block.FluidRenderer(models.getFluidStateModelSet());
         List<net.minecraft.client.renderer.chunk.ChunkSectionLayer> слои = List.of(net.minecraft.client.renderer.chunk.ChunkSectionLayer.values());
         if (буферы == null) {
            буферы = new com.mojang.blaze3d.vertex.ByteBufferBuilder[слои.size()];

            for (int i = 0; i < слои.size(); i++) {
               буферы[i] = new com.mojang.blaze3d.vertex.ByteBufferBuilder(слои.get(i).bufferSize());
            }
         }

         com.mojang.blaze3d.vertex.BufferBuilder[] строят = new com.mojang.blaze3d.vertex.BufferBuilder[слои.size()];
         com.mojang.blaze3d.vertex.PoseStack поза = new com.mojang.blaze3d.vertex.PoseStack();
         net.minecraft.util.RandomSource случай = net.minecraft.util.RandomSource.create();
         int ox = net.minecraft.core.SectionPos.sectionToBlockCoord(net.minecraft.core.SectionPos.x(где));
         int oy = net.minecraft.core.SectionPos.sectionToBlockCoord(net.minecraft.core.SectionPos.y(где));
         int oz = net.minecraft.core.SectionPos.sectionToBlockCoord(net.minecraft.core.SectionPos.z(где));
         net.minecraft.core.BlockPos.MutableBlockPos p = new net.minecraft.core.BlockPos.MutableBlockPos();
         List<net.minecraft.world.level.block.entity.BlockEntity> вещи = new ArrayList<>();


         try {
            for (int y = 0; y < 16; y++) {
               for (int z = 0; z < 16; z++) {
                  for (int x = 0; x < 16; x++) {
                     net.minecraft.world.level.block.state.BlockState блок = секция.getBlockState(x, y, z);
                     if (!блок.isAir()) {
                        p.set(ox + x, oy + y, oz + z);
                        net.minecraft.world.level.material.FluidState вода = блок.getFluidState();
                        if (!вода.isEmpty()) {
                           жидкости.tesselate(мир, p, layer -> строитель(строят, слой(слои, layer)), блок, вода);
                        }

                        net.minecraft.world.level.block.RenderShape форма = блок.getRenderShape();
                        if (форма == net.minecraft.world.level.block.RenderShape.MODEL) {
                           var model = models.getBlockStateModelSet().get(блок);
                           блоки.tesselateBlock((qx, qy, qz, quad, instance) -> {
                              var layer = quad.materialInfo().layer();
                              строитель(строят, слой(слои, layer)).putBlockBakedQuad(qx, qy, qz, quad, instance);
                           }, x, y, z, мир, p, блок, model, блок.getSeed(p));
                        } else if (блок.getBlock() instanceof net.minecraft.world.level.block.EntityBlock сущ) {
                           net.minecraft.world.level.block.entity.BlockEntity вещь = сущ.newBlockEntity(p.immutable(), блок);
                           if (вещь != null) {
                              вещь.setLevel(игра.level);
                              вещи.add(вещь);
                           }
                        }
                     }
                  }
               }
            }
         } finally {

         }

         CameraMesh[] var28 = new CameraMesh[слои.size()];

         for (int var29 = 0; var29 < слои.size(); var29++) {
            com.mojang.blaze3d.vertex.MeshData сетка = строят[var29] == null ? null : строят[var29].build();
            if (сетка != null) {
               if (слои.get(var29) == net.minecraft.client.renderer.chunk.ChunkSectionLayer.TRANSLUCENT) {
                  сетка.sortQuads(
                     буферы[var29], com.mojang.blaze3d.vertex.VertexSorting.byDistance((float)(камера.x - ox), (float)(камера.y - oy), (float)(камера.z - oz))
                  );
               }

               var28[var29] = new CameraMesh(сетка);
            }
         }


         for (com.mojang.blaze3d.vertex.ByteBufferBuilder б : буферы) {
            б.clear();
         }

         return new КамераБори.Сетка(var28, вещи);
      } else {
         return null;
      }
   }

   private static com.mojang.blaze3d.vertex.BufferBuilder строитель(com.mojang.blaze3d.vertex.BufferBuilder[] строят, int i) {
      if (строят[i] == null) {
         строят[i] = new com.mojang.blaze3d.vertex.BufferBuilder(буферы[i], com.mojang.renderpearl.api.pipeline.PrimitiveTopology.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK);
      }

      return строят[i];
   }

   private static int слой(List<net.minecraft.client.renderer.chunk.ChunkSectionLayer> слои, net.minecraft.client.renderer.chunk.ChunkSectionLayer какой) {
      int i = слои.indexOf(какой);
      return i < 0 ? 0 : i;
   }

   private static void мир(
      net.minecraft.client.Minecraft игра,
      Matrix4f проекция,
      Matrix4f вид,
      net.minecraft.world.phys.Vec3 камера,
      net.minecraft.world.phys.Vec3 середина,
      net.minecraft.world.phys.Vec3 он,
      float[] фон,
      float солнце,
      float дождь,
      float гроза,
      int w,
      int h
   ) {
      float daylight = Math.clamp(net.minecraft.util.Mth.cos(солнце * (float)(Math.PI * 2)) * 2 + .2F, 0, 1);
      daylight *= (1 - дождь * 5 / 16) * (1 - гроза * 5 / 16);
      float darkness = daylight * .8F + .2F;
      net.minecraft.world.phys.Vec3 cut = середина.subtract(камера);
      terrainLighting = new CameraTerrain.Lighting(darkness * .95F + .05F, net.minecraft.util.Mth.lerp(.35F, darkness, 1),
         new org.joml.Vector3f((float)cut.x, (float)cut.y, (float)cut.z),
         1 - .45F / (float)cut.length(), (float)(он.y - камера.y) + 1.05F,
         new org.joml.Vector3f((float)(он.x - камера.x), (float)(середина.y - камера.y),
            (float)(он.z - камера.z)), фон, водаОт, водаДо);
      RenderSystem.getDevice().createCommandEncoder().clearColorTexture(маска.getColorTexture(), new org.joml.Vector4f());
      for (var layer : net.minecraft.client.renderer.chunk.ChunkSectionLayer.values()) {
         if (!layer.translucent()) нарисовать(игра, layer, 1, проекция, вид, камера);
      }
      нарисовать(игра, net.minecraft.client.renderer.chunk.ChunkSectionLayer.SOLID, 2, проекция, вид, камера);
      for (var layer : net.minecraft.client.renderer.chunk.ChunkSectionLayer.values()) {
         if (!layer.translucent()) нарисовать(игра, layer, 0, проекция, вид, камера);
      }
   }

   private static void частицы(net.minecraft.client.Minecraft игра, Matrix4f проекция, Matrix4f вид, net.minecraft.world.phys.Vec3 камера, float поворот, float наклон, float доля, float[] фон) {
      if (игра.level == null) return;
      КАМЕРА_ЧАСТИЦ.поставить(камера, поворот, наклон);
      var state = cameraState(камера, камера, КАМЕРА_ЧАСТИЦ.rotation());
      var batch = new net.minecraft.client.renderer.state.level.ParticlesRenderState();
      var frustum = new net.minecraft.client.renderer.culling.Frustum(вид, проекция);
      frustum.prepare(камера.x, камера.y, камера.z);
      var renderer = игра.gameRenderer.featureRenderDispatcher();
      var queue = new net.minecraft.client.renderer.SubmitNodeStorage();
      try {
         игра.particleEngine.extract(batch, frustum, КАМЕРА_ЧАСТИЦ, доля);
         CameraRenderScope.render(картинка, проекция, вид, фон,
            водаДо > водаОт ? водаОт : 26.2F, водаДо > водаОт ? Math.min(водаДо, 34.2F) : 34.2F, () -> {
               batch.submit(queue, state);
               CameraRenderScope.submit(картинка, renderer, queue);
            });
      } finally {
         queue.getSubmitsPerOrder().clear();
         batch.reset();
      }
   }

   private static void прозрачное(net.minecraft.client.Minecraft игра, Matrix4f проекция, Matrix4f вид, net.minecraft.world.phys.Vec3 камера) {
      for (var layer : net.minecraft.client.renderer.chunk.ChunkSectionLayer.values()) {
         if (layer.translucent()) нарисовать(игра, layer, 0, проекция, вид, камера);
      }
   }

   private static void нарисовать(net.minecraft.client.Minecraft game, net.minecraft.client.renderer.chunk.ChunkSectionLayer layer, int mode,
                                  Matrix4f projection, Matrix4f view, net.minecraft.world.phys.Vec3 camera) {
      var sections = new ArrayList<CameraTerrain.Section>();
      for (var entry : СЕТКИ.long2ObjectEntrySet()) {
         CameraMesh mesh = entry.getValue().слои()[layer.ordinal()];
         if (mesh == null) continue;
         long key = entry.getLongKey();
         sections.add(new CameraTerrain.Section(mesh,
            (float)(net.minecraft.core.SectionPos.sectionToBlockCoord(net.minecraft.core.SectionPos.x(key)) - camera.x),
            (float)(net.minecraft.core.SectionPos.sectionToBlockCoord(net.minecraft.core.SectionPos.y(key)) - camera.y),
            (float)(net.minecraft.core.SectionPos.sectionToBlockCoord(net.minecraft.core.SectionPos.z(key)) - camera.z)));
      }
      if (layer.translucent()) {
         sections.sort(java.util.Comparator.comparingDouble(s -> -(s.x() * s.x() + s.y() * s.y() + s.z() * s.z())));
      }
      float alphaCut = layer == net.minecraft.client.renderer.chunk.ChunkSectionLayer.CUTOUT ? .1F : 0;
      CameraTerrain.draw(mode == 1 ? маска : картинка, маска, game.getTextureManager().getTexture(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS),
         new Matrix4f(projection).mul(view), terrainLighting, sections, mode, alphaCut, layer.translucent());
   }

   private static float дымка(net.minecraft.world.phys.Vec3 т, net.minecraft.world.phys.Vec3 камера, net.minecraft.world.phys.Vec3 он, net.minecraft.world.phys.Vec3 середина) {
      double dx = т.x - (он.x - камера.x);
      double dy = т.y - (середина.y - камера.y);
      double dz = т.z - (он.z - камера.z);
      double d = Math.max(Math.sqrt(dx * dx + dz * dz), Math.abs(dy));
      double q = зажать((d - 22.0) / 8.0, 0.0, 1.0);
      return Math.max((float)(q * q * (3.0 - 2.0 * q)), водаДоля(т.length()));
   }

   private static double зажать(double x, double a, double b) {
      return Math.max(a, Math.min(b, x));
   }

   private static void вещиИБоря(
      net.minecraft.client.Minecraft игра,
      net.minecraft.world.entity.LivingEntity кого,
      Matrix4f проекция,
      Matrix4f вид,
      net.minecraft.world.phys.Vec3 камера,
      net.minecraft.world.phys.Vec3 середина,
      net.minecraft.world.phys.Vec3 он,
      float доля,
      float поворот,
      float наклон,
      float[] фон
   ) {
      var renderer = игра.gameRenderer.featureRenderDispatcher();
      var queue = new net.minecraft.client.renderer.SubmitNodeStorage();
      var dispatcher = игра.getEntityRenderDispatcher();
      var blocks = игра.getBlockEntityRenderDispatcher();
      var pose = new com.mojang.blaze3d.vertex.PoseStack();
      var world = МирКопия.ОН;
      var cut = середина.subtract(камера);
      float feet = (float)(он.y - камера.y);
      var orientation = new Quaternionf().rotationYXZ((float)Math.PI - поворот * ГРАД, -наклон * ГРАД, 0);
      var cameraState = cameraState(камера, он, orientation);
      try {
         CameraRenderScope.render(картинка, проекция, вид, фон, водаДо > водаОт ? водаОт : 22,
            водаДо > водаОт ? водаДо : 30, () -> {
               for (var section : СЕТКИ.values()) {
                  for (net.minecraft.world.level.block.entity.BlockEntity block : section.вещи()) {
                     net.minecraft.core.BlockPos p = block.getBlockPos();
                     var at = net.minecraft.world.phys.Vec3.atCenterOf(p).subtract(камера);
                     if (дымка(at, камера, он, середина) >= .999F || вырезано(at, cut, feet)) continue;
                     var state = blocks.tryExtractRenderState(block, доля, null, false);
                     if (state == null) continue;
                     state.lightCoords = свет(world, p, 9);
                     pose.pushPose();
                     try {
                        pose.translate(p.getX() - камера.x, p.getY() - камера.y,
                           p.getZ() - камера.z);
                        blocks.submit(state, pose, queue, cameraState);
                     } finally {
                        pose.popPose();
                     }
                  }
               }
               for (net.minecraft.world.entity.Entity entity : СуществаВОкне.кого()) {
                  net.minecraft.world.phys.Vec3 pos = entity.getPosition(доля);
                  var at = pos.add(0, entity.getBbHeight() * .5, 0).subtract(камера);
                  var feetPos = net.minecraft.core.BlockPos.containing(pos.x, pos.y + .1, pos.z);
                  if (дымка(at, камера, он, середина) >= .999F || вырезано(at, cut, feet)) continue;
                  if (world.есть(feetPos) && world.getBlockState(feetPos).isSolidRender()) continue;
                  var lightPos = net.minecraft.core.BlockPos.containing(pos.x, pos.y + entity.getEyeHeight(), pos.z);
                  submitEntity(dispatcher, queue, cameraState, pose, entity, pos, камера, доля, свет(world, lightPos, 9));
               }
               var lightPos = net.minecraft.core.BlockPos.containing(он.x, он.y + кого.getEyeHeight(), он.z);
               submitEntity(dispatcher, queue, cameraState, pose, кого, он, камера, доля, свет(world, lightPos, 11));
               CameraRenderScope.submit(картинка, renderer, queue);
            });
      } finally {
         queue.getSubmitsPerOrder().clear();
      }
      осадки(игра, world, камера, доля, new Matrix4f(проекция).mul(вид));
   }

   private static net.minecraft.client.renderer.state.level.CameraRenderState cameraState(net.minecraft.world.phys.Vec3 camera, net.minecraft.world.phys.Vec3 focus, Quaternionf orientation) {
      var state = new net.minecraft.client.renderer.state.level.CameraRenderState();
      state.blockPos = net.minecraft.core.BlockPos.containing(camera);
      state.pos = camera;
      state.initialized = true;
      state.orientation = new Quaternionf(orientation);
      return state;
   }

   private static void submitEntity(net.minecraft.client.renderer.entity.EntityRenderDispatcher dispatcher, net.minecraft.client.renderer.SubmitNodeStorage queue,
                                    net.minecraft.client.renderer.state.level.CameraRenderState cameraState, com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.world.entity.Entity entity,
                                    net.minecraft.world.phys.Vec3 position, net.minecraft.world.phys.Vec3 camera, float tickDelta, int light) {
      var state = dispatcher.extractEntity(entity, tickDelta);
      state.lightCoords = light;
      state.outlineColor = 0;
      state.shadowPieces.clear();
      dispatcher.submit(state, cameraState, position.x - camera.x,
         position.y - camera.y, position.z - camera.z, pose, queue);
   }

   private static void осадки(net.minecraft.client.Minecraft игра, МирКопия мир, net.minecraft.world.phys.Vec3 камера, float доля, Matrix4f viewProjection) {
      ОкноБориСостояние с = ОкноБориScreen.состояние;
      float сила = с == null ? 0.0F : с.дождь();
      if (!(сила <= 0.0F)) {
         int i = net.minecraft.util.Mth.floor(камера.x);
         int j = net.minecraft.util.Mth.floor(камера.y);
         int k = net.minecraft.util.Mth.floor(камера.z);
         int l = 10;
         long тики = net.minecraft.util.Util.getMillis() / 50L;
         float g = (float)тики + доля;
         try (com.mojang.blaze3d.vertex.ByteBufferBuilder rainBuffer = new com.mojang.blaze3d.vertex.ByteBufferBuilder(4096);
              com.mojang.blaze3d.vertex.ByteBufferBuilder snowBuffer = new com.mojang.blaze3d.vertex.ByteBufferBuilder(4096)) {
         com.mojang.blaze3d.vertex.BufferBuilder rain = null;
         com.mojang.blaze3d.vertex.BufferBuilder snow = null;
         net.minecraft.core.BlockPos.MutableBlockPos p = new net.minecraft.core.BlockPos.MutableBlockPos();

         for (int n = k - l; n <= k + l; n++) {
            for (int o = i - l; o <= i + l; o++) {
               net.minecraft.world.level.biome.Biome место = мир.место(o, j, n);
               int q = мир.верх(o, n);
               if (место != null && место.hasPrecipitation() && q != Integer.MIN_VALUE) {
                  int по = (n - k + 16) * 32 + o - i + 16;
                  double d = СТРУЙКА_X[по] * 0.5;
                  double e = СТРУЙКА_Z[по] * 0.5;
                  int r = Math.max(j - l, q);
                  int s = Math.max(j + l, q);
                  int t = Math.max(q, j);
                  if (r != s) {
                     net.minecraft.util.RandomSource случай = net.minecraft.util.RandomSource.create(o * o * 3121 + o * 45238971 ^ n * n * 418711 + n * 13761);
                     p.set(o, r, n);
                     net.minecraft.world.level.biome.Biome.Precipitation что = место.getPrecipitationAt(p, 63);
                     float x1 = (float)(o - камера.x - d + 0.5);
                     float z1 = (float)(n - камера.z - e + 0.5);
                     float x2 = (float)(o - камера.x + d + 0.5);
                     float z2 = (float)(n - камера.z + e + 0.5);
                     float верх = (float)(s - камера.y);
                     float низ = (float)(r - камера.y);
                     double dx = o + 0.5 - камера.x;
                     double dz = n + 0.5 - камера.z;
                     float даль = (float)Math.sqrt(dx * dx + dz * dz) / l;
                     p.set(o, t, n);
                     int свет = net.minecraft.util.LightCoordsUtil.getLightCoords(мир, p);
                     if (что == net.minecraft.world.level.biome.Biome.Precipitation.RAIN) {
                        if (rain == null) rain = new com.mojang.blaze3d.vertex.BufferBuilder(rainBuffer, com.mojang.renderpearl.api.pipeline.PrimitiveTopology.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK);
                        com.mojang.blaze3d.vertex.BufferBuilder б = rain;

                        int u = (int)(тики & 131071L);
                        int v = o * o * 3121 + o * 45238971 + n * n * 418711 + n * 13761 & 0xFF;
                        float h = 3.0F + случай.nextFloat();
                        float сдвиг = -(u + v + доля) / 32.0F * h % 32.0F;
                        float а = ((1.0F - даль * даль) * 0.5F + 0.5F) * сила;
                        б.addVertex(x1, верх, z1).setUv(0.0F, r * 0.25F + сдвиг).setColor(1.0F, 1.0F, 1.0F, а).setLight(свет).setNormal(0, 1, 0);
                        б.addVertex(x2, верх, z2).setUv(1.0F, r * 0.25F + сдвиг).setColor(1.0F, 1.0F, 1.0F, а).setLight(свет).setNormal(0, 1, 0);
                        б.addVertex(x2, низ, z2).setUv(1.0F, s * 0.25F + сдвиг).setColor(1.0F, 1.0F, 1.0F, а).setLight(свет).setNormal(0, 1, 0);
                        б.addVertex(x1, низ, z1).setUv(0.0F, s * 0.25F + сдвиг).setColor(1.0F, 1.0F, 1.0F, а).setLight(свет).setNormal(0, 1, 0);
                     } else if (что == net.minecraft.world.level.biome.Biome.Precipitation.SNOW) {
                        if (snow == null) snow = new com.mojang.blaze3d.vertex.BufferBuilder(snowBuffer, com.mojang.renderpearl.api.pipeline.PrimitiveTopology.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK);
                        com.mojang.blaze3d.vertex.BufferBuilder б = snow;

                        float падает = -((float)(тики & 511L) + доля) / 512.0F;
                        float вбок = (float)(случай.nextDouble() + g * 0.01 * (float)случай.nextGaussian());
                        float вниз = (float)(случай.nextDouble() + g * (float)случай.nextGaussian() * 0.001);
                        float а = ((1.0F - даль * даль) * 0.3F + 0.5F) * сила;
                        int небо = ((свет >> 16 & 65535) * 3 + 240) / 4;
                        int факел = ((свет & 65535) * 3 + 240) / 4;
                        б.addVertex(x1, верх, z1)
                           .setUv(0.0F + вбок, r * 0.25F + падает + вниз)
                           .setColor(1.0F, 1.0F, 1.0F, а)
                           .setUv2(факел, небо).setNormal(0, 1, 0);
                        б.addVertex(x2, верх, z2)
                           .setUv(1.0F + вбок, r * 0.25F + падает + вниз)
                           .setColor(1.0F, 1.0F, 1.0F, а)
                           .setUv2(факел, небо).setNormal(0, 1, 0);
                        б.addVertex(x2, низ, z2)
                           .setUv(1.0F + вбок, s * 0.25F + падает + вниз)
                           .setColor(1.0F, 1.0F, 1.0F, а)
                           .setUv2(факел, небо).setNormal(0, 1, 0);
                        б.addVertex(x1, низ, z1)
                           .setUv(0.0F + вбок, s * 0.25F + падает + вниз)
                           .setColor(1.0F, 1.0F, 1.0F, а)
                           .setUv2(факел, небо).setNormal(0, 1, 0);
                     }
                  }
               }
            }
         }

         if (rain != null) drawWeather(игра, rain, ДОЖДЬ, viewProjection);
         if (snow != null) drawWeather(игра, snow, СНЕГ, viewProjection);

      }
      }
   }

   private static void drawWeather(net.minecraft.client.Minecraft game, com.mojang.blaze3d.vertex.BufferBuilder builder, net.minecraft.resources.Identifier texture, Matrix4f viewProjection) {
      try (var mesh = new CameraMesh(builder.buildOrThrow())) {
         CameraTerrain.weather(картинка, game.getTextureManager().getTexture(texture), viewProjection, terrainLighting, mesh);
      }
   }

   private static int свет(МирКопия мир, net.minecraft.core.BlockPos p, int неТемнее) {
      return net.minecraft.util.LightCoordsUtil.pack(Math.max(мир.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, p), неТемнее), мир.getBrightness(net.minecraft.world.level.LightLayer.SKY, p));
   }

   private static boolean вырезано(net.minecraft.world.phys.Vec3 т, net.minecraft.world.phys.Vec3 к, float ноги) {
      double l2 = к.lengthSqr();
      if (!(l2 < 1.0E-4) && !(т.y <= ноги + 1.05F)) {
         double t = т.dot(к) / l2;
         return t > 0.0 && t < 1.0 - 0.45F / Math.sqrt(l2) && т.distanceTo(к.scale(t)) < 1.25;
      } else {
         return false;
      }
   }

   private static void вставить(net.minecraft.client.gui.GuiGraphicsExtractor g, net.minecraft.client.Minecraft игра, int x1, int y1, int x2, int y2) {
      float scale = (float)игра.getWindow().getGuiScale();
      var matrices = g.pose();
      matrices.pushMatrix();
      try {
         matrices.translate(x1 / scale, y1 / scale);
         matrices.scale((x2 - x1) / scale, (y2 - y1) / scale);
         var sampler = RenderSystem.getSamplerCache().getClampToEdge(com.mojang.renderpearl.api.textures.FilterMode.LINEAR);
         ((net.donila.friend.client.mixin.GuiTextureInvoker)g).submitTextureView(
            net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, картинка.getColorTextureView(), sampler, 0, 0, 1, 1, 0, 1, 1, 0, -1);
      } finally {
         matrices.popMatrix();
      }
   }

   static {
      for (int i = 0; i < 32; i++) {
         for (int j = 0; j < 32; j++) {
            float f = j - 16;
            float g = i - 16;
            float h = net.minecraft.util.Mth.sqrt(f * f + g * g);
            СТРУЙКА_X[i << 5 | j] = -g / h;
            СТРУЙКА_Z[i << 5 | j] = f / h;
         }
      }

      СЕТКИ = new Long2ObjectOpenHashMap();
      база = Float.NaN;
      небо = Float.NaN;
      КАМЕРА_ЧАСТИЦ = new КамераБори.КамераЧастиц();
   }

   @Environment(EnvType.CLIENT)
   private static final class КамераЧастиц extends net.minecraft.client.Camera {
      void поставить(net.minecraft.world.phys.Vec3 где, float поворот, float наклон) {
         this.setPosition(где);
         this.setRotation(поворот, наклон);
      }
   }

   @Environment(EnvType.CLIENT)
   private record Сетка(CameraMesh[] слои, List<net.minecraft.world.level.block.entity.BlockEntity> вещи) {
   }
}
