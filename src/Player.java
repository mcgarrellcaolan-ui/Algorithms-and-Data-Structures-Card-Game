/**
 * A player in Payload Pursuit.
 * Holds the player's score for the current match, plus their history
 * (matches played and wins) for the leaderboard in Levels 4 and 5.
 */
public class Player {
    private final String name;
    private final boolean bot;  // true for simulated players (BotPlayerYY)
    private int matchScore;     // running total for the current match (lowest wins)
    private int matchesPlayed;  // kept across matches for the leaderboard
    private int wins;

    // Match history: one final score per match played (array-based, no Collections)
    private int[] matchHistory = new int[10];

    public Player(String name) {
        this(name, false);   // a normal (human) player
    }

    public Player(String name, boolean bot) {
        this.name = name;
        this.bot = bot;
        this.matchScore = 0;
        this.matchesPlayed = 0;
        this.wins = 0;
    }

    /** Add one round's score to this match's total. O(1) */
    public void addRoundScore(int score) {
        matchScore += score;
    }

    /** Reset the match score at the start of a new match. History is kept. O(1) */
    public void resetMatchScore() {
        matchScore = 0;
    }

    /** Call once at the end of each match. O(1) */
    public void recordMatch(boolean won) {
        // Save this match's final score, growing the array if needed
        if (matchesPlayed == matchHistory.length) {
            int[] bigger = new int[matchHistory.length * 2];
            for (int i = 0; i < matchHistory.length; i++) {
                bigger[i] = matchHistory[i];
            }
            matchHistory = bigger;
        }
        matchHistory[matchesPlayed] = matchScore;
        matchesPlayed++;
        if (won) {
            wins++;
        }
    }

    /** Win percentage, used by Compare Two Players (Level 5). O(1) */
    public double getWinPercentage() {
        if (matchesPlayed == 0) {
            return 0.0;   // avoid dividing by zero
        }
        return (wins * 100.0) / matchesPlayed;
    }

    /** Final score from a past match (0 = first match). */
    public int getHistoryScore(int index) {
        return matchHistory[index];
    }

    public String getName() { return name; }
    public boolean isBot() { return bot; }
    public int getMatchScore() { return matchScore; }
    public int getMatchesPlayed() { return matchesPlayed; }
    public int getWins() { return wins; }

    @Override
    public String toString() {
        return name + " (score " + matchScore + ")";
    }
}