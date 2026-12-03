/**
 * A player in Payload Pursuit.
 * Holds the player's score for the current match, plus their history
 * (matches played and wins) for the leaderboard in Levels 4 and 5.
 */
public class Player {
    private final String name;
    private int matchScore;     // running total for the current match (lowest wins)
    private int matchesPlayed;  // kept across matches for the leaderboard
    private int wins;

    public Player(String name) {
        this.name = name;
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

    public String getName() { return name; }
    public int getMatchScore() { return matchScore; }
    public int getMatchesPlayed() { return matchesPlayed; }
    public int getWins() { return wins; }

    @Override
    public String toString() {
        return name + " (score " + matchScore + ")";
    }
}