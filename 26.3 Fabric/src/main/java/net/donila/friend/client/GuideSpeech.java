package net.donila.friend.client;
public final class GuideSpeech {
    private static final int DELAY=110,STEP=24;
    public static int visible(String text,long age,boolean animate){if(!animate)return text.length();int n=(int)Math.min(text.length(),Math.max(0,(age-DELAY)/STEP));if(n>0&&n<text.length()&&Character.isHighSurrogate(text.charAt(n-1)))n--;return n;}
    public static char letter(String text,long age,boolean animate){int n=visible(text,age,animate);return !animate||n==0||age>=DELAY+(text.length()+1L)*STEP?'\0':text.charAt(n-1);}
    public static int mouth(char c){c=Character.toLowerCase(c);if(!Character.isLetter(c)||"мбпmbp".indexOf(c)>=0)return 0;if("оуёюoquw".indexOf(c)>=0)return 2;if("аэяеаиыaeiy".indexOf(c)>=0)return 3;return 1;}
    private GuideSpeech(){}
}
