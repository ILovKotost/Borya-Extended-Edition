package net.donila.friend.client;

import java.util.*;
import net.fabricmc.fabric.api.client.screen.v1.*;
public final class WardrobeGuide {
   private static final Map<net.minecraft.client.gui.screens.Screen, Long> OPEN = new WeakHashMap<>();
   private WardrobeGuide() {}

   public static boolean covers(net.minecraft.client.gui.screens.Screen screen) {
      return net.minecraft.util.Util.getMillis() < OPEN.getOrDefault(screen, 0L);
   }

   public static boolean applies(net.minecraft.client.gui.screens.Screen screen) {
      if (screen == null) return false;
      String name = screen.getClass().getName();
      return name.startsWith("ru.tixyyy.boryaskineditor.") || name.startsWith(BoryaOptions.class.getName() + "$") || name.startsWith(DialogueScreen.class.getName()+"$");
   }

   public static void register() {
      ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
         if (!applies(screen)) return;
         final class State {
            net.minecraft.client.gui.components.AbstractWidget last;
            long clicked;
            long shown = -1;
            String label = "";
         }
         var state = new State();
         ScreenMouseEvents.allowMouseClick(screen).register((s, event) -> {
            double x = event.x();
            double y = event.y();
            int mouse = net.donila.friend.client.BoryaMouseButtons.screenButton(event);
            long now = net.minecraft.util.Util.getMillis();
            if (covers(s)) {
               state.shown = -1;
               OPEN.remove(s);
               if(mouse == 0) return true;
               return false;
            }
            if (mouse == 1) {
               var buttons = Screens.getWidgets(s);
               for (int i = buttons.size()-1; i >= 0; --i) {
                  var widget = buttons.get(i);
                  if (!widget.visible
                     || x < widget.getX() || x >= widget.getX()+widget.getWidth()
                     || y < widget.getY() || y >= widget.getY()+widget.getHeight()) continue;
                  if (state.last == widget && now - state.clicked <= 440) {
                     state.label = widget.getMessage().getString();
                     state.shown = now;
                     OPEN.put(s, now + 4100);
                     state.last = null;
                  } else {
                     state.last = widget;
                     state.clicked = now;
                  }
                  return false;
               }
            }
            state.last = null;
            return true;
         });
         ScreenEvents.afterExtract(screen).register((s, g, mx, my, delta) -> {
            if (state.shown < 0) return;
            long age = net.minecraft.util.Util.getMillis() - state.shown;
            if (age >= 4100) return;
            float t = BoryaOptions.motion() ? Math.min(1, Math.min(age/230f, (4100-age)/240f)) : 1;
            int widthNow = client.getWindow().getGuiScaledWidth();
            int wall = widthNow - 8;
            int x = Math.max(5, wall - 232), y = 8 - Math.round((1-t)*(1-t)*54);
            var font = client.font;

            g.nextStratum();
            String full = explain(state.label);
            int visible = GuideSpeech.visible(full, age, BoryaOptions.motion());
            if (visible > 0 && visible < full.length() && Character.isHighSurrogate(full.charAt(visible-1))) visible--;
            String typed = full.substring(0, Math.max(0, visible));
            int textWidth = wall - x - 59;
            var text = font.split(net.minecraft.network.chat.Component.literal(typed), Math.max(48,textWidth));
            var finalLines=font.split(net.minecraft.network.chat.Component.literal(full),Math.max(48,textWidth));
            int bottom = y + Math.max(54, 28 + Math.max(1,finalLines.size())*11);
            BoryaUi.panel(g,x,y,wall,bottom,0xff161412,0xffd9ac52);
            g.text(font,net.minecraft.network.chat.Component.literal(font.plainSubstrByWidth(state.label, Math.max(48,textWidth))),x+8,y+7,0xffffdb81);
            int row = y+22;
            for (var line : text) {
               g.text(font,line,x+8,row,0xfffaf1df,true);
               row += 11;
            }
            char letter=GuideSpeech.letter(full, age, BoryaOptions.motion());
            BoryaUi.portraitGuide(g, wall-39, y+15, 26, age, letter, Math.clamp((mx-wall+26)/50.0,-1.0,1.0));

         });
      });
   }

   private static String explain(String label) {
      String l = label.toLowerCase(Locale.ROOT);
      if(l.contains("настройки чата"))return "Здесь выбираешь, где я отвечаю на твои вопросы. Пиши мне в обычный чат T.";
      if(l.contains("думает"))return "Если включишь, я покажу «Думаю» с бегущими точками в выбранном месте. По умолчанию выключено.";
      if(l.contains("звуки:"))return "Включает звук именно моих ответов на твои вопросы.";
      if(l.contains("название модели"))return "Укажи точный идентификатор модели, который принимает провайдер.";
      if(l.contains("api-ключ"))return "Ключ доступа к провайдеру. Не передавай его другим игрокам.";
      if(l.equals("выбрать"))return "Активирует установленную модель. После этого можешь писать мне в T.";
      if(l.contains("без ии"))return "Выключает модель и возвращает мои встроенные ответы.";
      if(l.contains("пауза"))return "Останавливает текущую загрузку. Каталожную загрузку можно продолжить позже.";
      if(l.contains("печать текста"))return "Я буду выводить ответ постепенно, а не одной большой строкой.";
      if(l.contains("над хотбаром")||l.contains("в чате minecraft")||l.contains("над головой"))return "Мои ответы появятся только здесь. Обычные реплики настраиваются отдельно.";
      if(l.contains("своя модель")||l.contains("gguf"))return "Добавь GGUF-файл с диска. Я буду использовать эту модель через автономный движок.";
      if(l.contains("автономный"))return "Скачай локальную модель, и я смогу отвечать без интернета после установки.";
      if(l.equals("api")||l.contains("api"))return "Подключает внешний сервис ИИ. Твои вопросы и контекст отправляются ему.";
      if(l.contains("производительность")||l.contains("устройство"))return "Выбери CPU или GPU, чтобы я не мешал игре. На слабом компьютере лучше маленькая модель.";
      if(l.contains("потоки"))return "Ограничивает число потоков CPU. Оставь часть процессора Minecraft.";
      if(l.contains("контекст"))return "Количество токенов, которые я могу учитывать. Большой контекст требует больше памяти.";
      if(l.contains("длина ответа"))return "Ограничивает длину моих ответов.";
      if(l.contains("выгрузка"))return "Освобождает память после бездействия.";
      if(l.contains("ответы:")||l.contains("стиль речи"))return "Выбери, насколько коротко мне отвечать: от одной фразы до подробного ответа.";
      if(l.contains("мат:")||l.contains("редкий мат"))return "Настраивает частоту эмоциональных ругательств в ответах. Оскорблять никого не буду.";
      if(l.contains("цензура:"))return "Если разрешён мат, скрывать его звёздочками или писать полностью. Обычные фоновые реплики остаются цензурированными.";
      if(l.contains("движок"))return "Устанавливает автономный llama.cpp, необходимый для локальных моделей.";
      if(l.contains("скачать"))return "Загружает выбранную модель и проверяет её целостность.";
      if(l.contains("телепорт")) return "Показывает кнопку возврата Бори в меню R.";
      if (l.contains("звук") || l.contains("прослуш")) return "Выбери событие, добавь свой файл или послушай текущий звук.";
      if (l.contains("добавить") || l.contains("загруз")) return "Перетащи файл сюда. Не нужно бросать его в лаву: это не обмен с пиглином.";
      if (l.contains("примен")) return "Надевает выбранный скин на Борю.";
      if (l.contains("глаза")) return "Включает или отключает анимированные глаза у выбранного скина.";
      if (l.contains("сохр")) return "Сохраняет изменения или комплект в выбранный слот.";
      if (l.contains("космет")) return "Примерочная аксессуаров. Боря одобряет модную броню, но не носки с сандалиями.";
      if (l.contains("кость")) return "Выбирает часть тела, к которой крепится аксессуар.";
      if (l.contains("ос") || l.endsWith(" +") || l.endsWith(" -") || l.equals("0")) return "Меняет положение, угол или размер аксессуара по выбранной оси.";
      if (l.contains("фраз") || l.contains("триггер")) return "Настраивает реплики Бори. Даже крипер не знает всех его шуток.";
      if (l.contains("назад") || l.contains("готово")) return "Возвращает на предыдущий экран.";
      if (l.contains("сброс")) return "Возвращает исходное значение выбранной настройки.";
      if (l.contains("litematica")) return "Настраивает ограничение размера чертежа.";
      if (l.contains("удал")) return "Удаляет выбранный пользовательский элемент.";
      return "«" + label + "» — нажми ЛКМ, чтобы выбрать это действие.";
   }
}
