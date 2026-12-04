/**
 * An array-based list of Players, written from scratch because the
 * Java Collections Framework (ArrayList etc.) is not allowed.
 *
 * - add():          O(1) normally, O(n) when the array has to grow
 * - findByName():   linear search, O(n)
 * - sortedByWins(): insertion sort on a copy, O(n^2)
 *
 * Insertion sort is fine here because the number of players is small,
 * and it is STABLE: players with the same number of wins stay in the
 * order they were added.
 */
public class PlayerList {
    private Player[] players = new Player[10];
    private int count = 0;

    /** Add a player to the end of the list, doubling the array if it is full. */
    public void add(Player player) {
        if (count == players.length) {
            grow();
        }
        players[count] = player;
        count++;
    }

    /** Double the array size and copy everything across. O(n) */
    private void grow() {
        Player[] bigger = new Player[players.length * 2];
        for (int i = 0; i < count; i++) {
            bigger[i] = players[i];
        }
        players = bigger;
    }

    /**
     * Linear search for a player by name (ignores upper/lower case).
     * Returns null if no player has that name. O(n)
     */
    public Player findByName(String name) {
        for (int i = 0; i < count; i++) {
            if (players[i].getName().equalsIgnoreCase(name)) {
                return players[i];
            }
        }
        return null;
    }

    /**
     * Returns the existing player with this name, or creates and adds a new one.
     * This is how a returning player carries their history into a new match.
     */
    public Player findOrCreate(String name) {
        Player existing = findByName(name);
        if (existing != null) {
            System.out.println("Welcome back " + existing.getName() + "! Wins so far: " + existing.getWins());
            return existing;
        }
        Player created = new Player(name);
        add(created);
        return created;
    }

    /**
     * Returns a NEW array of players sorted by most wins first.
     * Uses insertion sort on a copy so the original order is not changed.
     */
    public Player[] sortedByWins() {
        Player[] sorted = new Player[count];
        for (int i = 0; i < count; i++) {
            sorted[i] = players[i];
        }

        for (int i = 1; i < count; i++) {
            Player current = sorted[i];
            int j = i - 1;
            // Shift players with FEWER wins one place to the right
            while (j >= 0 && sorted[j].getWins() < current.getWins()) {
                sorted[j + 1] = sorted[j];
                j--;
            }
            sorted[j + 1] = current;
        }
        return sorted;
    }

    public int size() {
        return count;
    }

    public boolean isEmpty() {
        return count == 0;
    }
}