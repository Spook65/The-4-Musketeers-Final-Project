package FinalProject.Player;

public final class PlayerStats {
    private int level;
    private float dexterity;
    private float luck;
    private float charisma;

    public PlayerStats(){
        level = 1;
        dexterity = 1;
        charisma = 1;
        luck = 1;
    }

    public int getLevel(){
        return this.level;
    }

    public float getDexterity(){
        return this.dexterity;
    }

    public float getLuck(){
        return this.luck;
    }

    public float getCharisma(){
        return this.charisma;
    }
}
