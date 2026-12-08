import java.util.Random;
import java.util.Scanner;

/*
 * Payload Pursuit - COM498 Algorithms and Data Structures, Coursework 2
 * Author: Caolan
 *
 * ASSIGNED VARIANT: D (student ID ends in 8 or 9)
 *   5 rounds, starting target 40, overshoot x3, perfect hit -5
 *   target +5 if both under, -5 if both over
 *   simulation: first bot guesses 3-7 cards, second bot guesses +1
 * All these values are in RuleConfig.
 */
public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static final Random random = new Random();

    // every player while the program runs (memory only, nothing saved)
    private static final PlayerList allPlayers = new PlayerList();

    // turned off for bot matches so they don't print every card
    private static boolean showDetails = true;

    public static void main(String[] args) {
        System.out.println("=== Payload Pursuit (Variant " + RuleConfig.VARIANT + ") ===");
        addPlaceholderPlayers();

        boolean running = true;
        while (running) {
            System.out.println("\n=========== MENU ===========");
            // same numbering as the spec menu
            System.out.println("1. Play Match");
            System.out.println("2. View Leaderboard");
            System.out.println("3. Run a Simulation");
            System.out.println("4. Compare Two Players");
            System.out.println("5. Search Player History");
            System.out.println("6. List Players with > X Match Wins");
            System.out.println("7. Tournament Mode (extra feature)");
            System.out.println("8. Exit");
            int choice = readInt("Choose an option (1-8): ", 1, 8);

            switch (choice) {
                case 1:
                    startMatch();
                    break;
                case 2:
                    showLeaderboard();
                    break;
                case 3:
                    runSimulation();
                    break;
                case 4:
                    comparePlayers();
                    break;
                case 5:
                    searchPlayerHistory();
                    break;
                case 6:
                    listPlayersAboveWins();
                    break;
                case 7:
                    runTournament();
                    break;
                case 8:
                    running = false;
                    System.out.println("Thanks for playing!");
                    break;
            }
        }
    }

    // Placeholder players so the leaderboard has something in it from the start (spec Level 4 note)
    private static void addPlaceholderPlayers() {
        addPlaceholder("Jo44", new int[]{12, 30, 8, 25}, new boolean[]{true, false, true, true});
        addPlaceholder("Sam89", new int[]{20, 15, 33}, new boolean[]{false, true, false});
        addPlaceholder("Alex07", new int[]{18, 22}, new boolean[]{true, true});
    }

    private static void addPlaceholder(String name, int[] scores, boolean[] wins) {
        Player p = new Player(name);
        for (int i = 0; i < scores.length; i++) {
            p.resetMatchScore();
            p.addRoundScore(scores[i]);
            p.recordMatch(wins[i]);
        }
        p.resetMatchScore();
        allPlayers.add(p);
    }

    // Option 1. Player 2 can be a human or a bot (Level 6)
    private static void startMatch() {
        Player p1 = getHumanPlayer("Player 1 name: ");

        System.out.println("Is Player 2 a human or a bot?");
        System.out.println("1. Human");
        System.out.println("2. Bot");
        int type = readInt("Choose (1-2): ", 1, 2);

        Player p2;
        if (type == 2) {
            p2 = getBot(randomBotNumber());
            System.out.println("You are playing against " + p2.getName() + ".");
        } else {
            while (true) {
                p2 = getHumanPlayer("Player 2 name: ");
                if (p2 != p1) {
                    break;
                }
                System.out.println("Player 2 must have a different name.");
            }
        }
        playMatch(p1, p2);
    }

    // Gets a returning player or makes a new one. BotPlayer names are kept for bots.
    private static Player getHumanPlayer(String prompt) {
        while (true) {
            String name = readName(prompt);
            if (name.toLowerCase().startsWith("botplayer")) {
                System.out.println("Names starting with BotPlayer are reserved for bots - pick another.");
                continue;
            }
            Player existing = allPlayers.findByName(name);
            if (existing != null) {
                if (existing.isBot()) {
                    System.out.println("That name belongs to a bot - pick another.");
                    continue;
                }
                System.out.println("Welcome back " + existing.getName() + "! Wins so far: " + existing.getWins());
                return existing;
            }
            Player created = new Player(name);
            allPlayers.add(created);
            return created;
        }
    }

    // Gets BotPlayer1-10, making it the first time so its history carries on
    private static Player getBot(int number) {
        String name = "BotPlayer" + number;
        Player bot = allPlayers.findByName(name);
        if (bot == null) {
            bot = new Player(name, true);
            allPlayers.add(bot);
        }
        return bot;
    }

    // 1 to 10
    private static int randomBotNumber() {
        return random.nextInt(10) + 1;
    }

    // Option 3 (Level 6). Bots play each other and the results go on the leaderboard.
    private static void runSimulation() {
        int matches = readInt("How many matches to simulate? (1-1000): ", 1, 1000);

        showDetails = false;
        int draws = 0;
        System.out.println("\n========== SIMULATION ==========");
        for (int m = 1; m <= matches; m++) {
            // two different bots
            int n1 = randomBotNumber();
            int n2 = randomBotNumber();
            while (n2 == n1) {
                n2 = randomBotNumber();
            }
            Player b1 = getBot(n1);
            Player b2 = getBot(n2);

            Player winner = playMatch(b1, b2);
            if (winner == null) {
                draws++;
            }
            // only list each match for small runs, 1000 lines is too much
            if (matches <= 20) {
                System.out.println("Match " + m + ": " + b1.getName() + " " + b1.getMatchScore()
                        + " vs " + b2.getName() + " " + b2.getMatchScore()
                        + " -> " + (winner == null ? "draw" : winner.getName() + " wins"));
            }
        }
        showDetails = true;

        System.out.println("Simulated " + matches + " match(es), " + draws + " draw(s).");
        System.out.println("Choose 2 from the menu to see the updated leaderboard.");
    }

    // Option 2. Most wins first
    private static void showLeaderboard() {
        if (allPlayers.isEmpty()) {
            System.out.println("No players yet.");
            return;
        }
        Player[] sorted = allPlayers.sortedByWins();
        System.out.println("\n======== LEADERBOARD ========");
        System.out.printf("%-4s %-12s %5s %7s%n", "Pos", "Player", "Wins", "Played");
        for (int i = 0; i < sorted.length; i++) {
            System.out.printf("%-4d %-12s %5d %7d%n", i + 1, sorted[i].getName(),
                    sorted[i].getWins(), sorted[i].getMatchesPlayed());
        }
    }

    // Option 5
    private static void searchPlayerHistory() {
        String name = readName("Enter player name to search: ");
        Player p = allPlayers.findByName(name);
        if (p == null) {
            System.out.println("No player called \"" + name + "\" found.");
            return;
        }
        System.out.println("\n--- " + p.getName() + " ---");
        System.out.println("Matches played: " + p.getMatchesPlayed());
        System.out.println("Wins: " + p.getWins());
        System.out.printf("Win percentage: %.1f%%%n", p.getWinPercentage());
        if (p.getMatchesPlayed() > 0) {
            System.out.print("Final scores by match: ");
            for (int i = 0; i < p.getMatchesPlayed(); i++) {
                System.out.print(p.getHistoryScore(i) + " ");
            }
            System.out.println();
        }
    }

    // Option 4 (Level 5). Stats side by side. Names found with sequential search, O(n)
    private static void comparePlayers() {
        Player a = findExistingPlayer("First player to compare: ");
        if (a == null) {
            return;
        }
        Player b = findExistingPlayer("Second player to compare: ");
        if (b == null) {
            return;
        }
        if (a == b) {
            System.out.println("Please choose two different players.");
            return;
        }

        System.out.println("\n========== COMPARE PLAYERS ==========");
        System.out.printf("%-16s %12s %12s%n", "", a.getName(), b.getName());
        System.out.printf("%-16s %12d %12d%n", "Matches played", a.getMatchesPlayed(), b.getMatchesPlayed());
        System.out.printf("%-16s %12d %12d%n", "Wins", a.getWins(), b.getWins());
        System.out.printf("%-16s %11.1f%% %11.1f%%%n", "Win percentage", a.getWinPercentage(), b.getWinPercentage());

        if (a.getWinPercentage() > b.getWinPercentage()) {
            System.out.println(a.getName() + " has the better win rate.");
        } else if (b.getWinPercentage() > a.getWinPercentage()) {
            System.out.println(b.getName() + " has the better win rate.");
        } else {
            System.out.println("Both players have the same win rate.");
        }
    }

    // Option 6 (Level 5). Uses the sorted leaderboard so it can stop as soon as
    // someone has X wins or less - nobody after them can have more.
    private static void listPlayersAboveWins() {
        int x = readInt("Show players with more than how many wins? (0-1000): ", 0, 1000);
        Player[] sorted = allPlayers.sortedByWins();

        System.out.println("\n--- Players with more than " + x + " wins ---");
        int shown = 0;
        for (int i = 0; i < sorted.length; i++) {
            if (sorted[i].getWins() <= x) {
                break;   // sorted, so the rest won't have more
            }
            System.out.println(sorted[i].getName() + " - " + sorted[i].getWins() + " wins");
            shown++;
        }
        if (shown == 0) {
            System.out.println("No players have more than " + x + " wins.");
        }
    }

    // null if not found
    private static Player findExistingPlayer(String prompt) {
        String name = readName(prompt);
        Player p = allPlayers.findByName(name);
        if (p == null) {
            System.out.println("No player called \"" + name + "\" found.");
        }
        return p;
    }

    // Option 7 (Level 7 extra). Knockout tournament for 4 or 8 players using my Queue.
    // Players are shuffled and enqueued. The front two are dequeued and play, the winner
    // is enqueued at the back. Because it's first in first out, everyone in a round plays
    // before any winner plays again, so the bracket sorts itself out. Last one left wins.
    private static void runTournament() {
        int size = readInt("Tournament size - 4 or 8 players? ", 4, 8);
        while (size != 4 && size != 8) {
            size = readInt("Please enter 4 or 8: ", 4, 8);
        }
        int humans = readInt("How many human players? (0-" + size + "): ", 0, size);

        // humans first, then fill up with bots
        Player[] entrants = new Player[size];
        for (int i = 0; i < humans; i++) {
            Player p = getHumanPlayer("Name for human player " + (i + 1) + ": ");
            if (alreadyEntered(entrants, i, p)) {
                System.out.println("That player is already in the tournament.");
                i--;   // ask again
                continue;
            }
            entrants[i] = p;
        }
        for (int i = humans; i < size; i++) {
            Player bot;
            do {
                bot = getBot(randomBotNumber());
            } while (alreadyEntered(entrants, i, bot));
            entrants[i] = bot;
        }

        // random draw - same Fisher-Yates shuffle as the Deck
        for (int i = size - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Player temp = entrants[i];
            entrants[i] = entrants[j];
            entrants[j] = temp;
        }

        Queue<Player> queue = new Queue<>();
        for (int i = 0; i < size; i++) {
            queue.enqueue(entrants[i]);
        }

        System.out.println("\n========== TOURNAMENT (" + size + " players) ==========");
        while (queue.size() > 1) {
            int matchesThisRound = queue.size() / 2;
            System.out.println("\n***** " + stageName(queue.size()) + " *****");

            for (int m = 0; m < matchesThisRound; m++) {
                Player a = queue.dequeue();
                Player b = queue.dequeue();
                System.out.println(a.getName() + " vs " + b.getName());

                Player winner = playTournamentMatch(a, b);
                String result = queue.isEmpty() ? " wins the final (" : " goes through (";
                System.out.println("  -> " + winner.getName() + result
                        + a.getName() + " " + a.getMatchScore() + ", "
                        + b.getName() + " " + b.getMatchScore() + ")");
                queue.enqueue(winner);
            }
        }

        Player champion = queue.dequeue();
        System.out.println("\n=================================");
        System.out.println("  TOURNAMENT CHAMPION: " + champion.getName());
        System.out.println("=================================");
    }

    // Bot vs bot runs quietly, if a human is in it every card is shown
    private static Player playTournamentMatch(Player a, Player b) {
        boolean humanPlaying = !a.isBot() || !b.isBot();
        showDetails = humanPlaying;
        Player winner = playMatch(a, b);
        if (winner == null) {
            System.out.println("  Match drawn on " + a.getMatchScore() + " - sudden death!");
            winner = suddenDeath(a, b);
        }
        showDetails = true;
        return winner;
    }

    // The spec doesn't say what happens if a knockout match is a draw, so I added
    // sudden death: extra rounds at target 40 until someone scores lower.
    // The match still counts as a draw in their history.
    private static Player suddenDeath(Player a, Player b) {
        while (true) {
            int scoreA = a.getMatchScore();
            int scoreB = b.getMatchScore();
            playRound(a, b, RuleConfig.INITIAL_TARGET);
            int roundA = a.getMatchScore() - scoreA;
            int roundB = b.getMatchScore() - scoreB;
            if (roundA < roundB) {
                return a;
            } else if (roundB < roundA) {
                return b;
            }
            // still level, go again
        }
    }

    // Stops anyone entering twice. Sequential search, O(n)
    private static boolean alreadyEntered(Player[] entrants, int filled, Player p) {
        for (int i = 0; i < filled; i++) {
            if (entrants[i] == p) {
                return true;
            }
        }
        return false;
    }

    private static String stageName(int playersLeft) {
        if (playersLeft == 8) {
            return "QUARTER-FINALS";
        } else if (playersLeft == 4) {
            return "SEMI-FINALS";
        } else {
            return "FINAL";
        }
    }

    // Level 3 - a full match. 5 rounds, random first player in round 1 then they swap,
    // target changes after each round, lowest total wins. Returns null for a draw.
    private static Player playMatch(Player p1, Player p2) {
        p1.resetMatchScore();
        p2.resetMatchScore();

        int target = RuleConfig.INITIAL_TARGET;

        // random first player in round 1 only
        boolean p1First = random.nextBoolean();
        Player first = p1First ? p1 : p2;
        Player second = p1First ? p2 : p1;

        for (int round = 1; round <= RuleConfig.ROUNDS_PER_MATCH; round++) {
            say("\n========== ROUND " + round + " of " + RuleConfig.ROUNDS_PER_MATCH
                    + " | Target: " + target + " ==========");
            say(first.getName() + " goes first.");

            target = playRound(first, second, target);

            say("Running totals: " + p1.getName() + " " + p1.getMatchScore()
                    + " | " + p2.getName() + " " + p2.getMatchScore());

            // swap for next round
            Player temp = first;
            first = second;
            second = temp;
        }

        return declareMatchWinner(p1, p2);
    }

    // One round. Both players draw from the same new deck. Returns the next target.
    private static int playRound(Player first, Player second, int target) {
        Deck deck = new Deck();   // fresh deck every round
        deck.shuffle();

        int firstGuess = chooseGuess(first, deck, 0);
        int firstTotal = playTurn(first, deck, target, firstGuess);

        int secondGuess = chooseGuess(second, deck, firstGuess);
        int secondTotal = playTurn(second, deck, target, secondGuess);

        int firstScore = Scorer.scoreFor(firstTotal, target);
        int secondScore = Scorer.scoreFor(secondTotal, target);
        first.addRoundScore(firstScore);
        second.addRoundScore(secondScore);

        say("\n--- Round result ---");
        say(first.getName() + ": " + firstScore + "   " + second.getName() + ": " + secondScore);
        if (firstScore < secondScore) {
            say(first.getName() + " wins the round!");
        } else if (secondScore < firstScore) {
            say(second.getName() + " wins the round!");
        } else {
            say("Round drawn!");
        }

        int newTarget = Scorer.nextTarget(firstTotal, secondTotal, target);
        if (newTarget > target) {
            say("Both players undershot -> target rises to " + newTarget);
        } else if (newTarget < target) {
            say("Both players overshot -> target drops to " + newTarget);
        } else {
            say("Target stays at " + target);
        }
        return newTarget;
    }

    // Human types it in. Bot going first (firstGuess is 0) picks 3-7, bot going second picks first + 1.
    private static int chooseGuess(Player player, Deck deck, int firstGuess) {
        say("\n" + player.getName() + "'s turn (" + deck.size() + " cards left)");
        if (player.isBot()) {
            int guess;
            if (firstGuess == 0) {
                guess = BotStrategy.firstGuess(random);
            } else {
                guess = BotStrategy.secondGuess(firstGuess, deck.size());
            }
            say(player.getName() + " chooses " + guess + " cards.");
            return guess;
        }
        return readInt("How many cards do you want to draw? (1-" + deck.size() + "): ", 1, deck.size());
    }

    // Draws the cards and does Ace optimisation. Returns the total (not the score)
    // because the round needs to know if they were over or under for the target change.
    private static int playTurn(Player player, Deck deck, int target, int guess) {
        Hand hand = new Hand();
        for (int i = 0; i < guess; i++) {
            hand.add(deck.draw());
        }

        int rawTotal = hand.getRawTotal();
        int finalTotal = Scorer.bestTotal(hand, target);

        say("Cards drawn: " + hand);
        if (finalTotal != rawTotal) {
            say("Total " + rawTotal + " -> Ace optimised to " + finalTotal);
        } else {
            say("Total: " + finalTotal);
        }
        say("Score: " + Scorer.scoreFor(finalTotal, target));
        return finalTotal;
    }

    // Lowest total wins. Updates both players' history. null = draw
    private static Player declareMatchWinner(Player p1, Player p2) {
        say("\n========== FINAL SCORES ==========");
        say(p1.getName() + ": " + p1.getMatchScore());
        say(p2.getName() + ": " + p2.getMatchScore());

        if (p1.getMatchScore() < p2.getMatchScore()) {
            say(p1.getName() + " wins the match!");
            p1.recordMatch(true);
            p2.recordMatch(false);
            return p1;
        } else if (p2.getMatchScore() < p1.getMatchScore()) {
            say(p2.getName() + " wins the match!");
            p2.recordMatch(true);
            p1.recordMatch(false);
            return p2;
        } else {
            say("The match is a draw!");
            p1.recordMatch(false);
            p2.recordMatch(false);
            return null;
        }
    }

    // Only prints when showDetails is on
    private static void say(String message) {
        if (showDetails) {
            System.out.println(message);
        }
    }

    private static String readName(String prompt) {
        while (true) {
            System.out.print(prompt);
            String name = input.nextLine().trim();
            if (!name.isEmpty()) {
                return name;
            }
            System.out.println("Name can't be empty - try again.");
        }
    }

    // Keeps asking until it gets a whole number between min and max
    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("That's not a number - try again.");
            }
        }
    }
}