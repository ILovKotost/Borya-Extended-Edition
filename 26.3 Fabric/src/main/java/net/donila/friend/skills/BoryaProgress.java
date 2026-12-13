package net.donila.friend.skills;

import net.minecraft.server.level.ServerLevel;

public final class BoryaProgress {
   static final long ШАГ = 6000L;
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   private static final String[] ЗА_ОЧКО = new String[]{"и1", "и2", "и3", "и4", "и5", "бой", "шахта", "добыча", "мешок", "сад", "ферма", "рыболов", "дыхание", "передышка", "закалка", "карманы", "сборщик"};

   private BoryaProgress() {
   }

   static long нужно(int очков) {
      return 6000L * очков * (очков + 1) / 2L;
   }

   public static void боряЕсть(net.minecraft.server.level.ServerLevel мир) {
      WorldSkills п = WorldSkills.get();
      if (!СТЕНД && п.прожито < 0L) {
         п.прожито = 0L;
         п.часыБыли = мир.getGameTime();
         п.изменено();
      }
   }

   public static void tickPersonal(net.minecraft.server.level.ServerLevel world) {
      боряЕсть(world);
      тик(world);
   }

   static void тик(net.minecraft.server.level.ServerLevel мир) {
      WorldSkills п = WorldSkills.get();
      if (п.прожито >= 0L) {
         long часы = мир.getGameTime();
         long прошло = часы - п.часыБыли;
         п.часыБыли = часы;
         if (прошло > 0L && прошло <= 20L) {
            п.прожито += прошло;
            п.изменено();
         }
      }
   }

   public static void часыСдвинули(net.minecraft.server.level.ServerLevel мир) {
      WorldSkills п = WorldSkills.get();
      if (п.прожито >= 0L) {
         п.часыБыли = мир.getGameTime();
         п.изменено();
      }
   }

   public static void опыт(net.minecraft.server.level.ServerLevel мир, int ticks) {
      боряЕсть(мир);
      var progress = WorldSkills.get();
      if (progress.прожито >= 0) {
         progress.прожито += ticks;
         progress.изменено();
      }
   }

   public static int заработано() {
      long прожито = WorldSkills.get().прожито;
      int очков = 0;

      while (прожито >= нужно(очков + 1)) {
         очков++;
      }

      return очков;
   }

   public static float доля() {
      long прожито = WorldSkills.get().прожито;
      if (прожито <= 0L) {
         return 0.0F;
      } else {
         long было = нужно(заработано());
         return (float)(прожито - было) / (float)(нужно(заработано() + 1) - было);
      }
   }

   public static int очки() {
      return Math.max(0, заработано() - WorldSkills.get().очкиБориВзято);
   }

   public static boolean естьЧтоВзять() {
      for (String id : ЗА_ОЧКО) {
         if (доступен(id)) {
            return true;
         }
      }

      return false;
   }

   public static boolean естьНаЧтоПотратить() {
      return очки() > 0 && естьЧтоВзять();
   }

   public static String предыдущийНавык(String id) {
      return switch (id) {
         case "передышка" -> "дыхание";
         case "закалка" -> "передышка";
         case "карманы" -> "мешок";
         case "сборщик" -> "карманы";
         default -> "";
      };
   }

   public static boolean доступен(String id) {
      String previous = предыдущийНавык(id);
      if (!previous.isEmpty() && !OpenSkills.открыт("borya", previous)) return false;
      if (OpenSkills.открыт("borya", id)) {
         return false;
      } else if (id.length() == 2 && id.charAt(0) == 1080 && Character.isDigit(id.charAt(1))) {
         int ст = id.charAt(1) - '0';
         return ст == 1 || OpenSkills.открыт("borya", "и" + (ст - 1));
      } else {
         return true;
      }
   }

   public static synchronized boolean взять(String id) {
      if (очки() > 0 && доступен(id)) {
         WorldSkills п = WorldSkills.get();
         п.очкиБориВзято++;
         OpenSkills.открыть("borya", id);
         п.изменено();
         return true;
      } else {
         return false;
      }
   }

   public static synchronized int новоеОчко() {
      WorldSkills п = WorldSkills.get();
      int заработано = заработано();
      if (заработано <= п.очкиБориПоказано) {
         return 0;
      } else {
         п.очкиБориПоказано = заработано;
         п.изменено();
         return заработано;
      }
   }
}
