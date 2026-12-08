// Array-based List of players (Week 10 - Lists as Arrays). Can't use ArrayList.
// add: O(1), or O(n) when the array has to grow
// findByName: sequential search, O(n) (Week 11)
// sortedByWins: insertion sort, O(n^2) (Week 8)
// I picked insertion sort because there aren't many players and it's stable,
// so players on the same wins stay in the order they joined.
public class PlayerList {
    private Player[] players = new Player[10];
    private int count = 0;

    // Add to the end
    public void add(Player player) {
        if (count == players.length) {
            grow();
        }
        players[count] = player;
        count++;
    }

    // Double the size and copy across. Doubling means this rarely happens. O(n)
    private void grow() {
        Player[] bigger = new Player[players.length * 2];
        for (int i = 0; i < count; i++) {
            bigger[i] = players[i];
        }
        players = bigger;
    }

    // Sequential search, ignores case. Returns null if not found. O(n)
    public Player findByName(String name) {
        for (int i = 0; i < count; i++) {
            if (players[i].getName().equalsIgnoreCase(name)) {
                return players[i];
            }
        }
        return null;
    }

    // Insertion sort on a copy (so the real list order isn't changed), most wins first
    public Player[] sortedByWins() {
        Player[] sorted = new Player[count];
        for (int i = 0; i < count; i++) {
            sorted[i] = players[i];
        }

        for (int i = 1; i < count; i++) {
            Player current = sorted[i];
            int j = i - 1;
            // move players with fewer wins one place right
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