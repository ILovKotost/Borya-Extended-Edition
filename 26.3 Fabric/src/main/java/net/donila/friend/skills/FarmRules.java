package net.donila.friend.skills;

import java.util.List;

/** Shared immutable rules; also usable in offline tests without Minecraft. */
public final class FarmRules {
   public record Upgrade(String id, int level, String title, String icon, String description) {}
   private static final int[] TOTAL = {0, 30, 75, 135, 215, 320, 455, 625, 835, 1095};
   public static final int MAX_LEVEL = TOTAL.length;
   public static final int MAX_XP = TOTAL[TOTAL.length-1];
   public static final List<Upgrade> GARDEN = List.of(
      new Upgrade("hands",2,"Быстрые руки","wooden_hoe","Пауза между действиями 5 тиков вместо 6. Для работы отметь грядку палкой из меню R, назначь сундук и отключи следование."),
      new Upgrade("shift",3,"Длинная смена","iron_hoe","До 24 действий за один заход вместо 16."),
      new Upgrade("seeds",4,"Запас семян","wheat_seeds","Оставляет в мешке до 16 семян каждого вида из собранного урожая."),
      new Upgrade("fertilize",5,"Удобрение","bone_meal","Использует костную муку из мешка на растущих культурах. Без дополнительного опыта за удобрение."),
      new Upgrade("watch",6,"Зоркий садовод","clock","Проверяет грядки раз в секунду вместо двух."),
      new Upgrade("retry",7,"Терпение","compass","Повторяет попытку добраться до недоступной клетки через 5 секунд вместо 10."),
      new Upgrade("expert",8,"Ловкость","diamond_hoe","Пауза между действиями сокращается до 3 тиков."),
      new Upgrade("large",9,"Большая смена","wheat","До 40 действий за заход. Отдых при усталости сохраняется."),
      new Upgrade("master",10,"Мастер сада","netherite_hoe","До 48 действий за заход и пауза 2 тика. Проверяет грядки каждые полсекунды."));
   public static final List<Upgrade> HERD = List.of(
      new Upgrade("quick",2,"Привычка к уходу","wheat","Пауза между задачами 6 секунд вместо 8. Отметь загон командами /borya pen start и /borya pen end. Положи корм в мешок."),
      new Upgrade("wool",3,"Сбор шерсти","white_wool","Подбирает выпавшую шерсть в своём загоне и складывает в сундук или мешок."),
      new Upgrade("watch",4,"Внимательный пастух","clock","Ищет работу и продукты раз в секунду вместо двух."),
      new Upgrade("milk",5,"Опытный дояр","milk_bucket","Пауза между дойками 90 секунд вместо 120."),
      new Upgrade("reach",6,"Сбор продуктов","egg","Радиус подбора продуктов 2,5 блока вместо 2."),
      new Upgrade("expert",7,"Быстрый уход","shears","Пауза между задачами 4 секунды."),
      new Upgrade("patient",8,"Упорный пастух","lead","Дольше ищет путь к животному: до 15 секунд вместо 10."),
      new Upgrade("dairy",9,"Молочное хозяйство","bucket","Пауза между дойками 60 секунд."),
      new Upgrade("master",10,"Мастер фермы","golden_carrot","Проверка работы каждые полсекунды и пауза между задачами 2 секунды."));
   public static boolean valid(String branch) { return "garden".equals(branch)||"herd".equals(branch); }
   public static List<Upgrade> upgrades(String branch) { return "garden".equals(branch)?GARDEN:"herd".equals(branch)?HERD:List.of(); }
   public static int clampXp(int xp) { return Math.max(0,Math.min(MAX_XP,xp)); }
   public static int level(int xp) { int i=0; while(i+1<TOTAL.length&&xp>=TOTAL[i+1]) i++; return i+1; }
   public static int progress(int xp) { return clampXp(xp)-TOTAL[level(xp)-1]; }
   public static int needed(int xp) { int level=level(xp); return level==MAX_LEVEL?0:TOTAL[level]-TOTAL[level-1]; }
   public static int add(int xp,int amount) { return (int)Math.min(MAX_XP,(long)clampXp(xp)+Math.max(0,amount)); }
   public static int points(int xp,int bought) { return Math.max(0,level(xp)-1-Math.max(0,bought)); }
   public static boolean canBuy(String branch,String id,int xp,int bought,boolean open,boolean owned) {
      return open&&!owned&&points(xp,bought)>0&&upgrades(branch).stream().anyMatch(u->u.id().equals(id)&&level(xp)>=u.level());
   }
   private FarmRules() {}
}
