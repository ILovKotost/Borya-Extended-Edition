package net.donila.friend.skills;

/** Server-authoritative purchase permission, shared by all skill branches. */
public enum PurchaseAccess {
    UNKNOWN("Ожидание данных сервера"), READY(""),
    NO_COMPANION("Бори рядом нет"), TOO_FAR("Подойди к Боре (до 32 блоков)"),
    NOT_OWNER("Только владелец может учить"), PERSONAL_REQUIRED("Нужен твой личный Боря");
    private final String message;
    PurchaseAccess(String message){this.message=message;}
    public String message(){return message;}
    public boolean allowed(){return this==READY;}
    public static PurchaseAccess decode(String value){try{return valueOf(value);}catch(IllegalArgumentException|NullPointerException e){return UNKNOWN;}}
    public static PurchaseAccess evaluate(boolean present,double distanceSquared,boolean owner,boolean hasOwner,boolean personal,boolean foreignNearby){
        if(!present)return foreignNearby?NOT_OWNER:NO_COMPANION;
        if(distanceSquared>1024)return TOO_FAR;
        if(!owner&&hasOwner)return NOT_OWNER;
        if(!owner&&personal)return PERSONAL_REQUIRED;
        return READY;
    }
}
