package net.donila.friend.task;

/** Stable wire IDs, procedural poses. Does not embed third-party animation assets. */
public enum DanceStyle {
   NONE, CLAP, WAVE, POINT, FLIP, CRY, PALM, KICK, POTION, SLOW_CLAP;
   public static DanceStyle fromDisc(String id){
      if(id==null)return NONE;
      String key=id.startsWith("minecraft:music_disc_")?id.substring("minecraft:music_disc_".length()):"";
      return switch(key){
         case "pigstep" -> KICK;
         case "blocks","chirp" -> POTION;
         case "wait","mall" -> CLAP;
         case "precipice","ward" -> FLIP;
         case "cat","strad","creator_music_box" -> WAVE;
         case "mellohi" -> SLOW_CLAP;
         case "far","creator","5" -> CRY;
         case "stal","otherside","relic" -> POINT;
         case "13","11" -> PALM;
         default -> key.isEmpty()?NONE:CLAP;
      };
   }
   public static DanceStyle fromWire(int id){return id<0||id>=values().length?NONE:values()[id];}
   public record Pose(float rightArm,float leftArm,float rightRoll,float leftRoll,float rightLeg,float leftLeg,float head){}
   public float bodyRoll(float ticks){
      return switch(this){
         case PALM -> .15f*(float)Math.sin(ticks*.18f);
         case KICK,POTION -> .09f*(float)Math.sin(ticks*.34f);
         default -> 0f;
      };
   }
   public Pose pose(float ticks){
      float s=(float)Math.sin(ticks*.34),f=(float)Math.sin(ticks*.64),c=(float)Math.cos(ticks*.34);
      return switch(this){
         case CLAP,SLOW_CLAP -> {float beat=(float)Math.sin(ticks*(this==SLOW_CLAP?.18:.48));yield new Pose(-1.3f,-1.3f,.30f+.28f*beat,-.30f-.28f*beat,0,0,.06f*beat);}
         case WAVE -> new Pose(-2.2f+.25f*s,-.2f,.55f+.32f*f,-.12f,0,0,.08f*s);
         case POINT -> new Pose(-1.43f,.12f,.1f+.1f*s,-.1f,0,0,.1f*c);
         case FLIP -> new Pose(-1.1f-.9f*s,-1.1f-.9f*s,.2f,-.2f,-.9f*Math.max(0,s),-.9f*Math.max(0,s),.25f*s);
         case CRY -> new Pose(-1.82f,-1.82f,.25f,-.25f,.04f*s,-.04f*s,.25f+.06f*f);
         case PALM -> {
            // Frightened reaction: cover the face, recoil, peer out, repeat.
            float slow=(float)Math.sin(ticks*.12f), recoil=(float)Math.pow(Math.max(0,f),3);
            float cover=.5f+.5f*slow;
            yield new Pose(-1.65f-.85f*cover-.22f*recoil,-.30f-1.10f*cover,
               .28f+.24f*c,-.18f-.30f*cover,.25f*s-.24f*recoil,-.25f*s-.24f*recoil,.25f+.25f*slow+.12f*f);
         }
         case KICK -> new Pose(-1.05f,-1.05f,.52f,-.52f,-.95f*Math.max(0,f),-.95f*Math.max(0,-f),.08f*s);
         case POTION -> new Pose(-1.45f+.55f*s,-1.45f-.55f*s,.48f+.18f*c,-.48f+.18f*c,.45f*f,-.45f*f,.15f*s);
         default -> new Pose(0,0,0,0,0,0,0);
      };
   }
}
