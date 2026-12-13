package net.donila.friend.face;

import net.minecraft.class_243;
import net.minecraft.class_2487;

public record Face(
   float pupilX,
   float pupilY,
   float pupilW,
   float pupilH,
   boolean aiming,
   float aimX,
   float aimY,
   float aimZ,
   float leftUp,
   float leftUpTilt,
   float leftDown,
   float leftDownTilt,
   float rightUp,
   float rightUpTilt,
   float rightDown,
   float rightDownTilt,
   float eyeW,
   float eyeH,
   float gap,
   float band,
   float bump,
   float flare,
   float flareH,
   float reach,
   boolean lensPupil,
   float lensPad,
   float sweep,
   float eyeSpeed,
   float pupilTime,
   float lidTime,
   float glintFrom,
   float glintSize,
   float glintX,
   float glintY,
   float glintSecond,
   boolean alive,
   float sway,
   float swayAlive,
   float swayWait,
   float swayPause,
   float swaySpeed,
   boolean swaySmooth,
   int trick,
   int trickId,
   float trickHold,
   float hurtBack,
   boolean rimPupil,
   boolean rimWhole,
   float spread,
   float lift,
   float ahead,
   float thick,
   int blink
) {
   public static final long BLINK_MILLIS = 233L;
   public static final float BLINK_DEPTH = 96.0F;
   public static final Face CALM = new Face(
      0.0F,
      0.0F,
      231.0F,
      248.0F,
      false,
      0.0F,
      0.0F,
      0.0F,
      6.0F,
      0.0F,
      4.0F,
      0.0F,
      6.0F,
      0.0F,
      4.0F,
      0.0F,
      320.5F,
      503.5F,
      270.5F,
      244.5F,
      0.0F,
      0.64F,
      276.5F,
      1.0F,
      true,
      0.0F,
      1.5F,
      500.0F,
      0.03F,
      0.07F,
      240.0F,
      22.0F,
      -0.45F,
      -0.45F,
      45.0F,
      false,
      5.0F,
      35.0F,
      1.2F,
      0.5F,
      40.0F,
      false,
      0,
      0,
      0.35F,
      3.0F,
      true,
      true,
      8.0F,
      -0.95F,
      -0.83F,
      0.89F,
      0
   );
   public static final double HEAD_PIVOT = 1.501;
   public static final float FACE_MID_Y = -4.0F;

   public float leftUpWith(float blinkAmount) {
      return Math.min(100.0F, this.leftUp + blinkAmount);
   }

   public float rightUpWith(float blinkAmount) {
      return Math.min(100.0F, this.rightUp + blinkAmount);
   }

   public Face withBlink(int id) {
      return new Face(
         this.pupilX,
         this.pupilY,
         this.pupilW,
         this.pupilH,
         this.aiming,
         this.aimX,
         this.aimY,
         this.aimZ,
         this.leftUp,
         this.leftUpTilt,
         this.leftDown,
         this.leftDownTilt,
         this.rightUp,
         this.rightUpTilt,
         this.rightDown,
         this.rightDownTilt,
         this.eyeW,
         this.eyeH,
         this.gap,
         this.band,
         this.bump,
         this.flare,
         this.flareH,
         this.reach,
         this.lensPupil,
         this.lensPad,
         this.sweep,
         this.eyeSpeed,
         this.pupilTime,
         this.lidTime,
         this.glintFrom,
         this.glintSize,
         this.glintX,
         this.glintY,
         this.glintSecond,
         this.alive,
         this.sway,
         this.swayAlive,
         this.swayWait,
         this.swayPause,
         this.swaySpeed,
         this.swaySmooth,
         this.trick,
         this.trickId,
         this.trickHold,
         this.hurtBack,
         this.rimPupil,
         this.rimWhole,
         this.spread,
         this.lift,
         this.ahead,
         this.thick,
         id
      );
   }

   public Face withUpperLidsPlus(float ниже) {
      return ниже <= 0.0F ? this : this.withUpperLids(Math.min(100.0F, this.leftUp + ниже), Math.min(100.0F, this.rightUp + ниже));
   }

   public Face withUpperLids(float левое, float правое) {
      return this.leftUp == левое && this.rightUp == правое
         ? this
         : new Face(
            this.pupilX,
            this.pupilY,
            this.pupilW,
            this.pupilH,
            this.aiming,
            this.aimX,
            this.aimY,
            this.aimZ,
            левое,
            this.leftUpTilt,
            this.leftDown,
            this.leftDownTilt,
            правое,
            this.rightUpTilt,
            this.rightDown,
            this.rightDownTilt,
            this.eyeW,
            this.eyeH,
            this.gap,
            this.band,
            this.bump,
            this.flare,
            this.flareH,
            this.reach,
            this.lensPupil,
            this.lensPad,
            this.sweep,
            this.eyeSpeed,
            this.pupilTime,
            this.lidTime,
            this.glintFrom,
            this.glintSize,
            this.glintX,
            this.glintY,
            this.glintSecond,
            this.alive,
            this.sway,
            this.swayAlive,
            this.swayWait,
            this.swayPause,
            this.swaySpeed,
            this.swaySmooth,
            this.trick,
            this.trickId,
            this.trickHold,
            this.hurtBack,
            this.rimPupil,
            this.rimWhole,
            this.spread,
            this.lift,
            this.ahead,
            this.thick,
            this.blink
         );
   }

   public Face withUpperLids(float сколько) {
      return this.leftUp == сколько && this.rightUp == сколько
         ? this
         : new Face(
            this.pupilX,
            this.pupilY,
            this.pupilW,
            this.pupilH,
            this.aiming,
            this.aimX,
            this.aimY,
            this.aimZ,
            сколько,
            this.leftUpTilt,
            this.leftDown,
            this.leftDownTilt,
            сколько,
            this.rightUpTilt,
            this.rightDown,
            this.rightDownTilt,
            this.eyeW,
            this.eyeH,
            this.gap,
            this.band,
            this.bump,
            this.flare,
            this.flareH,
            this.reach,
            this.lensPupil,
            this.lensPad,
            this.sweep,
            this.eyeSpeed,
            this.pupilTime,
            this.lidTime,
            this.glintFrom,
            this.glintSize,
            this.glintX,
            this.glintY,
            this.glintSecond,
            this.alive,
            this.sway,
            this.swayAlive,
            this.swayWait,
            this.swayPause,
            this.swaySpeed,
            this.swaySmooth,
            this.trick,
            this.trickId,
            this.trickHold,
            this.hurtBack,
            this.rimPupil,
            this.rimWhole,
            this.spread,
            this.lift,
            this.ahead,
            this.thick,
            this.blink
         );
   }

   public Face withTrick(int какая, int номер, float держит) {
      return какая == this.trick && номер == this.trickId && держит == this.trickHold
         ? this
         : new Face(
            this.pupilX,
            this.pupilY,
            this.pupilW,
            this.pupilH,
            this.aiming,
            this.aimX,
            this.aimY,
            this.aimZ,
            this.leftUp,
            this.leftUpTilt,
            this.leftDown,
            this.leftDownTilt,
            this.rightUp,
            this.rightUpTilt,
            this.rightDown,
            this.rightDownTilt,
            this.eyeW,
            this.eyeH,
            this.gap,
            this.band,
            this.bump,
            this.flare,
            this.flareH,
            this.reach,
            this.lensPupil,
            this.lensPad,
            this.sweep,
            this.eyeSpeed,
            this.pupilTime,
            this.lidTime,
            this.glintFrom,
            this.glintSize,
            this.glintX,
            this.glintY,
            this.glintSecond,
            this.alive,
            this.sway,
            this.swayAlive,
            this.swayWait,
            this.swayPause,
            this.swaySpeed,
            this.swaySmooth,
            какая,
            номер,
            держит,
            this.hurtBack,
            this.rimPupil,
            this.rimWhole,
            this.spread,
            this.lift,
            this.ahead,
            this.thick,
            this.blink
         );
   }

   public Face withTrick(int какая, int номер) {
      return какая == this.trick && номер == this.trickId
         ? this
         : new Face(
            this.pupilX,
            this.pupilY,
            this.pupilW,
            this.pupilH,
            this.aiming,
            this.aimX,
            this.aimY,
            this.aimZ,
            this.leftUp,
            this.leftUpTilt,
            this.leftDown,
            this.leftDownTilt,
            this.rightUp,
            this.rightUpTilt,
            this.rightDown,
            this.rightDownTilt,
            this.eyeW,
            this.eyeH,
            this.gap,
            this.band,
            this.bump,
            this.flare,
            this.flareH,
            this.reach,
            this.lensPupil,
            this.lensPad,
            this.sweep,
            this.eyeSpeed,
            this.pupilTime,
            this.lidTime,
            this.glintFrom,
            this.glintSize,
            this.glintX,
            this.glintY,
            this.glintSecond,
            this.alive,
            this.sway,
            this.swayAlive,
            this.swayWait,
            this.swayPause,
            this.swaySpeed,
            this.swaySmooth,
            какая,
            номер,
            this.trickHold,
            this.hurtBack,
            this.rimPupil,
            this.rimWhole,
            this.spread,
            this.lift,
            this.ahead,
            this.thick,
            this.blink
         );
   }

   public Face looking(class_243 at, boolean живая) {
      return new Face(
         this.pupilX,
         this.pupilY,
         this.pupilW,
         this.pupilH,
         true,
         (float)at.field_1352,
         (float)at.field_1351,
         (float)at.field_1350,
         this.leftUp,
         this.leftUpTilt,
         this.leftDown,
         this.leftDownTilt,
         this.rightUp,
         this.rightUpTilt,
         this.rightDown,
         this.rightDownTilt,
         this.eyeW,
         this.eyeH,
         this.gap,
         this.band,
         this.bump,
         this.flare,
         this.flareH,
         this.reach,
         this.lensPupil,
         this.lensPad,
         this.sweep,
         this.eyeSpeed,
         this.pupilTime,
         this.lidTime,
         this.glintFrom,
         this.glintSize,
         this.glintX,
         this.glintY,
         this.glintSecond,
         живая,
         this.sway,
         this.swayAlive,
         this.swayWait,
         this.swayPause,
         this.swaySpeed,
         this.swaySmooth,
         this.trick,
         this.trickId,
         this.trickHold,
         this.hurtBack,
         this.rimPupil,
         this.rimWhole,
         this.spread,
         this.lift,
         this.ahead,
         this.thick,
         this.blink
      );
   }

   public Clip.Rect eye(boolean left) {
      return Clip.eye(left, this.eyeW, this.eyeH, this.gap);
   }

   /** Positive spacing moves both eyes outward; one unit is one skin pixel. */
   public Clip.Rect eye(boolean left, int spacing) {
      Clip.Rect base = this.eye(left);
      double shift = spacing * (900.0 / 128.0);
      return new Clip.Rect(base.x() + (left ? -shift : shift), base.y(), base.w(), base.h());
   }

   public double eyeSideX(boolean left) {
      return this.eyeSideX(left, 0);
   }

   public double eyeSideX(boolean left, int spacing) {
      return (this.eye(left, spacing).midX() - 450.0) * this.вКлетку() / 16.0;
   }

   public double eyeSideY(boolean left) {
      return -((this.eye(left).midY() - 210.0) * this.вКлетку() + -4.0 - this.lift) / 16.0;
   }

   private double вКлетку() {
      return this.spread / 900.0;
   }

   public float pupilReach() {
      if (this.sweep <= 0.0F) {
         return Float.MAX_VALUE;
      } else {
         float вЧислах = Math.max(0.0F, (float)(this.eye(true).w() - this.pupilW) / 2.0F);
         return вЧислах / this.sweep;
      }
   }

   public class_2487 save() {
      class_2487 tag = new class_2487();
      tag.method_10548("зх", this.pupilX);
      tag.method_10548("зу", this.pupilY);
      tag.method_10556("целимся", this.aiming);
      tag.method_10548("цх", this.aimX);
      tag.method_10548("цу", this.aimY);
      tag.method_10548("цз", this.aimZ);
      tag.method_10548("зш", this.pupilW);
      tag.method_10548("зв", this.pupilH);
      tag.method_10548("лвв", this.leftUp);
      tag.method_10548("лвн", this.leftUpTilt);
      tag.method_10548("лнв", this.leftDown);
      tag.method_10548("лнн", this.leftDownTilt);
      tag.method_10548("пвв", this.rightUp);
      tag.method_10548("пвн", this.rightUpTilt);
      tag.method_10548("пнв", this.rightDown);
      tag.method_10548("пнн", this.rightDownTilt);
      tag.method_10548("гш", this.eyeW);
      tag.method_10548("гв", this.eyeH);
      tag.method_10548("промежуток", this.gap);
      tag.method_10548("полоса", this.band);
      tag.method_10548("выступ", this.bump);
      tag.method_10548("вылет", this.flare);
      tag.method_10548("вылетВысота", this.flareH);
      tag.method_10548("заход", this.reach);
      tag.method_10556("поЗрачку", this.lensPupil);
      tag.method_10548("запас", this.lensPad);
      tag.method_10548("размах", this.sweep);
      tag.method_10548("скоростьЗрачка", this.eyeSpeed);
      tag.method_10548("размерЗа", this.pupilTime);
      tag.method_10548("векиЗа", this.lidTime);
      tag.method_10548("бликОт", this.glintFrom);
      tag.method_10548("бликРазмер", this.glintSize);
      tag.method_10548("бликХ", this.glintX);
      tag.method_10548("бликУ", this.glintY);
      tag.method_10548("бликВторой", this.glintSecond);
      tag.method_10556("живая", this.alive);
      tag.method_10548("плавРазмах", this.sway);
      tag.method_10548("плавНаЖивом", this.swayAlive);
      tag.method_10548("плавЖдёт", this.swayWait);
      tag.method_10548("плавПауза", this.swayPause);
      tag.method_10548("плавСкорость", this.swaySpeed);
      tag.method_10556("плавРовно", this.swaySmooth);
      tag.method_10569("выходка", this.trick);
      tag.method_10569("выходкаНомер", this.trickId);
      tag.method_10548("выходкаДержит", this.trickHold);
      tag.method_10548("отпускатьЗа", this.hurtBack);
      tag.method_10556("торецЗрачком", this.rimPupil);
      tag.method_10556("торецЦеликом", this.rimWhole);
      tag.method_10548("ширина", this.spread);
      tag.method_10548("выше", this.lift);
      tag.method_10548("вперёд", this.ahead);
      tag.method_10548("толщина", this.thick);
      tag.method_10569("моргание", this.blink);
      return tag;
   }

   public static Face load(class_2487 tag) {
      return tag != null && !tag.method_33133()
         ? new Face(
            get(tag, "зх", CALM.pupilX),
            get(tag, "зу", CALM.pupilY),
            get(tag, "зш", CALM.pupilW),
            get(tag, "зв", CALM.pupilH),
            tag.method_10545("целимся") && tag.method_10577("целимся").orElse(false),
            get(tag, "цх", 0.0F),
            get(tag, "цу", 0.0F),
            get(tag, "цз", 0.0F),
            get(tag, "лвв", CALM.leftUp),
            get(tag, "лвн", CALM.leftUpTilt),
            get(tag, "лнв", CALM.leftDown),
            get(tag, "лнн", CALM.leftDownTilt),
            get(tag, "пвв", CALM.rightUp),
            get(tag, "пвн", CALM.rightUpTilt),
            get(tag, "пнв", CALM.rightDown),
            get(tag, "пнн", CALM.rightDownTilt),
            get(tag, "гш", CALM.eyeW),
            get(tag, "гв", CALM.eyeH),
            get(tag, "промежуток", CALM.gap),
            get(tag, "полоса", CALM.band),
            get(tag, "выступ", CALM.bump),
            get(tag, "вылет", CALM.flare),
            get(tag, "вылетВысота", CALM.flareH),
            get(tag, "заход", CALM.reach),
            tag.method_10545("поЗрачку") ? tag.method_10577("поЗрачку").orElse(false) : CALM.lensPupil,
            get(tag, "запас", CALM.lensPad),
            get(tag, "размах", CALM.sweep),
            get(tag, "скоростьЗрачка", CALM.eyeSpeed),
            get(tag, "размерЗа", CALM.pupilTime),
            get(tag, "векиЗа", CALM.lidTime),
            get(tag, "бликОт", CALM.glintFrom),
            get(tag, "бликРазмер", CALM.glintSize),
            get(tag, "бликХ", CALM.glintX),
            get(tag, "бликУ", CALM.glintY),
            get(tag, "бликВторой", CALM.glintSecond),
            tag.method_10545("живая") && tag.method_10577("живая").orElse(false),
            get(tag, "плавРазмах", CALM.sway),
            get(tag, "плавНаЖивом", CALM.swayAlive),
            get(tag, "плавЖдёт", CALM.swayWait),
            get(tag, "плавПауза", CALM.swayPause),
            get(tag, "плавСкорость", CALM.swaySpeed),
            tag.method_10545("плавРовно") ? tag.method_10577("плавРовно").orElse(false) : CALM.swaySmooth,
            tag.method_10550("выходка").orElse(0),
            tag.method_10550("выходкаНомер").orElse(0),
            get(tag, "выходкаДержит", CALM.trickHold),
            get(tag, "отпускатьЗа", CALM.hurtBack),
            !tag.method_10545("торецЗрачком") || tag.method_10577("торецЗрачком").orElse(false),
            tag.method_10545("торецЦеликом") && tag.method_10577("торецЦеликом").orElse(false),
            get(tag, "ширина", CALM.spread),
            get(tag, "выше", CALM.lift),
            get(tag, "вперёд", CALM.ahead),
            get(tag, "толщина", CALM.thick),
            tag.method_10550("моргание").orElse(0)
         )
         : CALM;
   }

   private static float get(class_2487 tag, String key, float fallback) {
      return tag.method_10545(key) ? tag.method_10583(key).orElse(0F) : fallback;
   }
}
