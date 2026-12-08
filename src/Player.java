// A player (human or bot). Keeps the current match score plus their history for the leaderboard.
public class Player {
    private final String name;
    private final boolean bot;  // true for BotPlayer1-10
    private int matchScore;     // lowest wins
    private int matchesPlayed;
    private int wins;

    // final score of every match played, grows like PlayerList
    private int[] matchHistory = new int[10];

    public Player(String name) {
        this(name, false);   // human
    }

    public Player(String name, boolean bot) {
        this.name = name;
        this.bot = bot;
        this.matchScore = 0;
        this.matchesPlayed = 0;
        this.wins = 0;
    }

    public void addRoundScore(int score) {
        matchScore += score;
    }

    // New match - history is kept
    public void resetMatchScore() {
        matchScore = 0;
    }

    // Called once at the end of every match
    public void recordMatch(boolean won) {
        // double the array if it's full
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

    // Used by Compare Two Players
    public double getWinPercentage() {
        if (matchesPlayed == 0) {
            return 0.0;   // stops divide by zero
        }
        return (wins * 100.0) / matchesPlayed;
    }

    // 0 = first match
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