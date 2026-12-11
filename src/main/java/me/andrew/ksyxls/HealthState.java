package me.andrew.ksyxls;

/** Extra data copied from the player onto its render state each frame. */
public interface HealthState {
    void ksyxls$set(boolean show, float health, float maxHealth, float absorption);

    boolean ksyxls$show();

    float ksyxls$health();

    float ksyxls$maxHealth();

    float ksyxls$absorption();
}
