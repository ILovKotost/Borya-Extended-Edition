package net.donila.friend.client.okno;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.donila.friend.mixin.FallingBlockAccess;
import net.donila.friend.mixin.HangingAccess;
import net.donila.friend.mixin.ItemAgeAccess;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.donila.friend.okno.ОкноБориСущества;
import net.donila.friend.okno.ОкноБориФигура;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;

@Environment(EnvType.CLIENT)
public final class СуществаВОкне {
   private static final Int2ObjectOpenHashMap<net.minecraft.world.entity.Entity> КОПИИ = new Int2ObjectOpenHashMap();
   private static List<ОкноБориСущества.Существо> последние = List.of();
   private static final ArrayDeque<ОкноБориСущества> ЖДУТ = new ArrayDeque<>();

   private СуществаВОкне() {
   }

   static void принять(ОкноБориСущества пакет) {
      ЖДУТ.add(пакет);

      while (ЖДУТ.size() > 3) {
         ЖДУТ.poll();
      }
   }

   static void тик() {
      ОкноБориСущества пакет = ЖДУТ.poll();
      if (пакет != null) {
         применитьПакет(пакет);
      }
   }

   private static void применитьПакет(ОкноБориСущества пакет) {
      net.minecraft.client.Minecraft игра = net.minecraft.client.Minecraft.getInstance();
      if (игра.level != null && игра.gui.screen() instanceof ОкноБориScreen) {
         IntOpenHashSet есть = new IntOpenHashSet();

         for (ОкноБориСущества.Существо с : пакет.кто()) {
            есть.add(с.номер());
            net.minecraft.world.entity.Entity копия = (net.minecraft.world.entity.Entity)КОПИИ.get(с.номер());
            boolean новая = копия == null
               || копия.level() != игра.level
               || !net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(копия.getType()).equals(с.вид());
            if (новая) {
               копия = сделать(с, игра.level);
               if (копия == null) {
                  КОПИИ.remove(с.номер());
                  continue;
               }

               КОПИИ.put(с.номер(), копия);
            }

            применить(копия, с, новая);
         }

         КОПИИ.keySet().retainAll(есть);
         последние = пакет.кто();
      }
   }

   private static net.minecraft.world.entity.Entity сделать(ОкноБориСущества.Существо с, net.minecraft.client.multiplayer.ClientLevel мир) {
      if (с.профиль() != null) {
         return new net.minecraft.client.player.RemotePlayer(мир, с.профиль());
      } else {
         net.minecraft.world.entity.EntityType<?> вид = (net.minecraft.world.entity.EntityType<?>)net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(с.вид());

         try {
            net.minecraft.world.entity.Entity копия = вид.create(мир, net.minecraft.world.entity.EntitySpawnReason.LOAD);
            if (копия != null) net.donila.friend.client.PreviewEntityIds.assign(копия);
            if (копия instanceof net.minecraft.world.entity.item.FallingBlockEntity) {
               ((FallingBlockAccess)копия).mcfriend$блок(net.minecraft.world.level.block.Block.stateById(с.особое()));
            } else if (копия instanceof net.minecraft.world.entity.decoration.HangingEntity) {
               ((HangingAccess)копия).mcfriend$сторона(net.minecraft.core.Direction.from3DDataValue(с.особое()));
            } else if (копия instanceof net.minecraft.world.entity.ExperienceOrb) {
               копия = new net.minecraft.world.entity.ExperienceOrb(мир, 0, 0, 0, с.особое());
            }

            return копия;
         } catch (RuntimeException var4) {
            return null;
         }
      }
   }

   private static void применить(net.minecraft.world.entity.Entity копия, ОкноБориСущества.Существо с, boolean новая) {
      if (копия instanceof net.minecraft.world.entity.LivingEntity живое) {
         for (int i = 0; i < ОкноБориФигура.МЕСТА.size() && i < с.вещи().size(); i++) {
            net.minecraft.world.entity.EquipmentSlot место = ОкноБориФигура.МЕСТА.get(i);
            net.minecraft.world.item.ItemStack пришла = с.вещи().get(i);
            if (!net.minecraft.world.item.ItemStack.matches(живое.getItemBySlot(место), пришла)) {
               живое.setItemSlot(место, пришла.copy());
            }
         }
      }

      net.minecraft.network.syncher.SynchedEntityData.DataItem<?>[] мои = ((SynchedEntityDataAccess)копия.getEntityData()).mcfriend$все();
      List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> новые = new ArrayList<>();

      for (net.minecraft.network.syncher.SynchedEntityData.DataValue<?> ч : с.числа()) {
         net.minecraft.network.syncher.SynchedEntityData.DataItem<?> моё = ч.id() >= 0 && ч.id() < мои.length ? мои[ч.id()] : null;
         if (моё != null && моё.getAccessor().serializer() == ч.serializer() && !равны(моё.getValue(), ч.value())) {
            новые.add(ч);
         }
      }

      if (!новые.isEmpty()) {
         копия.getEntityData().assignValues(новые);
      }

      копия.xo = новая ? с.x() : копия.getX();
      копия.yo = новая ? с.y() : копия.getY();
      копия.zo = новая ? с.z() : копия.getZ();
      копия.yRotO = новая ? с.поворот() : копия.getYRot();
      копия.xRotO = новая ? с.наклон() : копия.getXRot();
      копия.setPos(с.x(), с.y(), с.z());
      копия.setYRot(с.поворот());
      копия.setXRot(с.наклон());
      копия.tickCount = с.тик();
      if (копия instanceof net.minecraft.world.entity.item.ItemEntity предмет) {
         ((ItemAgeAccess)предмет).mcfriend$возраст(с.тик());
      }

      if (копия instanceof net.minecraft.world.entity.LivingEntity живое) {
         живое.yBodyRotO = новая ? с.тело() : живое.yBodyRot;
         живое.yHeadRotO = новая ? с.голова() : живое.yHeadRot;
         живое.yBodyRot = с.тело();
         живое.yHeadRot = с.голова();
         живое.calculateEntityAnimation(false);
         WindowSwingSamples.apply(живое, с.замах(), с.правой(), новая);
         живое.hurtTime = с.боль();
         живое.deathTime = с.смерть();
      }
   }

   private static boolean равны(Object было, Object пришло) {
      return было instanceof net.minecraft.world.item.ItemStack а && пришло instanceof net.minecraft.world.item.ItemStack б ? net.minecraft.world.item.ItemStack.matches(а, б) : Objects.equals(было, пришло);
   }

   static List<net.minecraft.world.entity.Entity> кого() {
      net.minecraft.client.Minecraft игра = net.minecraft.client.Minecraft.getInstance();
      List<net.minecraft.world.entity.Entity> кого = new ArrayList<>();
      if (игра.level == null) {
         return кого;
      } else {
         for (ОкноБориСущества.Существо с : последние) {
            net.minecraft.world.entity.Entity само = игра.level.getEntity(с.номер());
            if (само != null && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(само.getType()).equals(с.вид())) {
               кого.add(само);
            } else if (КОПИИ.get(с.номер()) != null) {
               кого.add((net.minecraft.world.entity.Entity)КОПИИ.get(с.номер()));
            }
         }

         return кого;
      }
   }

   static void очистить() {
      ЖДУТ.clear();
      ОкноБориScreen.забытьКуклу();
      КОПИИ.clear();
      последние = List.of();
   }
}
