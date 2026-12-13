package net.donila.friend.talk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.Identifier;

public final class Met {
   private final Map<net.minecraft.resources.Identifier, Integer> сколько = new LinkedHashMap<>();
   private final Set<String> сказаноРаз = new HashSet<>();
   private final Map<net.minecraft.resources.Identifier, Set<String>> колода = new LinkedHashMap<>();
   private final Map<net.minecraft.resources.Identifier, String> прошлая = new LinkedHashMap<>();
   private boolean молчит;

   public Set<String> колода(net.minecraft.resources.Identifier вид) {
      return this.колода.computeIfAbsent(вид, любой -> new HashSet<>());
   }

   public String прошлая(net.minecraft.resources.Identifier вид) {
      return this.прошлая.get(вид);
   }

   public void молчит(boolean да) {
      this.молчит = да;
   }

   public void прошлая(net.minecraft.resources.Identifier вид, String текст) {
      if (!this.молчит) {
         this.прошлая.put(вид, текст);
      }
   }

   public int встреч(net.minecraft.resources.Identifier вид) {
      return this.сколько.getOrDefault(вид, 0);
   }

   public void встретил(net.minecraft.resources.Identifier вид) {
      if (!this.молчит) {
         this.сколько.merge(вид, 1, Integer::sum);
      }
   }

   public boolean сказанаРаз(net.minecraft.resources.Identifier вид, String текст) {
      return this.сказаноРаз.contains(ключ(вид, текст));
   }

   public void сказалРаз(net.minecraft.resources.Identifier вид, String текст) {
      if (!this.молчит) {
         this.сказаноРаз.add(ключ(вид, текст));
      }
   }

   public void забыть(net.minecraft.resources.Identifier вид) {
      this.сколько.remove(вид);
      this.сказаноРаз.removeIf(к -> к.startsWith(вид + "|"));
      this.колода.remove(вид);
      this.прошлая.remove(вид);
   }

   public Map<net.minecraft.resources.Identifier, Integer> снимок() {
      return new LinkedHashMap<>(this.сколько);
   }

   private static String ключ(net.minecraft.resources.Identifier вид, String текст) {
      return вид + "|" + текст;
   }

   public void save(net.minecraft.nbt.CompoundTag tag) {
      net.minecraft.nbt.CompoundTag встречи = new net.minecraft.nbt.CompoundTag();

      for (Entry<net.minecraft.resources.Identifier, Integer> одна : this.сколько.entrySet()) {
         встречи.putInt(одна.getKey().toString(), одна.getValue());
      }

      net.minecraft.nbt.ListTag раз = new net.minecraft.nbt.ListTag();

      for (String к : this.сказаноРаз) {
         раз.add(net.minecraft.nbt.StringTag.valueOf(к));
      }

      net.minecraft.nbt.CompoundTag колоды = new net.minecraft.nbt.CompoundTag();

      for (Entry<net.minecraft.resources.Identifier, Set<String>> одна : this.колода.entrySet()) {
         net.minecraft.nbt.ListTag сказано = new net.minecraft.nbt.ListTag();

         for (String текст : одна.getValue()) {
            сказано.add(net.minecraft.nbt.StringTag.valueOf(текст));
         }

         колоды.put(одна.getKey().toString(), сказано);
      }

      net.minecraft.nbt.CompoundTag последние = new net.minecraft.nbt.CompoundTag();

      for (Entry<net.minecraft.resources.Identifier, String> одна : this.прошлая.entrySet()) {
         последние.putString(одна.getKey().toString(), одна.getValue());
      }

      net.minecraft.nbt.CompoundTag всё = new net.minecraft.nbt.CompoundTag();
      всё.put("сколько", встречи);
      всё.put("один раз", раз);
      всё.put("колода", колоды);
      всё.put("прошлая", последние);
      tag.put("Встречи", всё);
   }

   public void load(net.minecraft.nbt.CompoundTag tag) {
      this.сколько.clear();
      this.сказаноРаз.clear();
      this.колода.clear();
      this.прошлая.clear();
      if (tag.contains("Встречи")) {
         net.minecraft.nbt.CompoundTag всё = tag.getCompoundOrEmpty("Встречи");
         net.minecraft.nbt.CompoundTag встречи = всё.getCompoundOrEmpty("сколько");

         for (String вид : встречи.keySet()) {
            net.minecraft.resources.Identifier кто = net.minecraft.resources.Identifier.tryParse(вид);
            if (кто != null) {
               this.сколько.put(кто, встречи.getInt(вид).orElse(0));
            }
         }

         net.minecraft.nbt.ListTag раз = всё.getListOrEmpty("один раз");

         for (int i = 0; i < раз.size(); i++) {
            this.сказаноРаз.add(раз.getString(i).orElse(""));
         }

         net.minecraft.nbt.CompoundTag колоды = всё.getCompoundOrEmpty("колода");

         for (String видx : колоды.keySet()) {
            net.minecraft.resources.Identifier кто = net.minecraft.resources.Identifier.tryParse(видx);
            if (кто != null) {
               net.minecraft.nbt.ListTag сказано = колоды.getListOrEmpty(видx);

               for (int i = 0; i < сказано.size(); i++) {
                  this.колода(кто).add(сказано.getString(i).orElse(""));
               }
            }
         }

         net.minecraft.nbt.CompoundTag последние = всё.getCompoundOrEmpty("прошлая");

         for (String видxx : последние.keySet()) {
            net.minecraft.resources.Identifier кто = net.minecraft.resources.Identifier.tryParse(видxx);
            if (кто != null) {
               this.прошлая.put(кто, последние.getString(видxx).orElse(""));
            }
         }
      }
   }
}
