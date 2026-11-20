/**
 * Centralised game rules for Payload Pursuit – Variant D.
 * Every rule value lives here so no numbers are hard-coded across other classes.
 * To switch variant, only this file needs to change.
 */
public final class RuleConfig {

    public static final String VARIANT = "D";

    public static final int ROUNDS_PER_MATCH = 5;
    public static final int INITIAL_TARGET = 40;

    public static final int OVERSHOOT_MULTIPLIER = 3;
    public static final int PERFECT_HIT_BONUS = -5;

    public static final int TARGET_SHIFT_BOTH_UNDER = 5;   // added when both players undershoot
    public static final int TARGET_SHIFT_BOTH_OVER = -5;   // added when both players overshoot

    public static final int SIM_FIRST_GUESS_MIN = 3;       // simulation: first player's guess range
    public static final int SIM_FIRST_GUESS_MAX = 7;
    public static final int SIM_SECOND_PLAYER_OFFSET = 1;  // simulation: second player = first + 1

    public static final int PLAYERS_PER_MATCH = 2;
    public static final int DECK_SIZE = 52;

    // Prevent anyone creating a RuleConfig object – it only holds constants
    private RuleConfig() { }
}