package FinalProject.Player;

public final class PlayerStats {
    private int level;
    private float strength;
    private float dexterity;
    private float luck;
    private float charisma;

    public PlayerStats(){
        level = 1;
        strength = 1;
        dexterity = 1;
        charisma = 1;
        luck = 1;
    }

    public int getLevel(){
        return this.level;
    }

    public float getStrength(){
        return this.strength;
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

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    public void setStrength(float strength) {
        this.strength = Math.max(1f, strength);
    }

    public void setDexterity(float dexterity) {
        this.dexterity = Math.max(1f, dexterity);
    }

    public void setLuck(float luck) {
        this.luck = Math.max(1f, luck);
    }

    public void setCharisma(float charisma) {
        this.charisma = Math.max(1f, charisma);
    }

    public void increaseLevel(int amount) {
        this.level += amount;
        if (this.level < 1) this.level = 1;
    }

    public void increaseStrength(float amount) {
        this.strength += amount;
    }

    public void increaseDexterity(float amount) {
        this.dexterity += amount;
    }

    public void increaseLuck(float amount) {
        this.luck += amount;
    }

    public void increaseCharisma(float amount) {
        this.charisma += amount;
    }
}