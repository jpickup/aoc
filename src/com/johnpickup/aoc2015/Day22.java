package com.johnpickup.aoc2015;

import com.johnpickup.util.Triple;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day22 {
    static boolean isTest;
    public static void main(String[] args) {
        List<String> inputFilenames = getInputFilenames(new Object(){});
        for (String inputFilename : inputFilenames) {
            
            long start = System.currentTimeMillis();
            System.out.println(inputFilename);
            isTest = inputFilename.contains("test");
            try (Stream<String> stream = Files.lines(Paths.get(inputFilename))) {
                List<String> lines = stream
                        .filter(s -> !s.isEmpty())
                        .toList();

                /* Test 1 - expected
                    Poison          173
                    Magic Missile   53
                    TOTAL           226
                 */
                /* Test 2 - expected
                    Recharge		229
                    Shield			113
                    Drain			73
                    Poison			173
                    Magic Missile	53
                    TOTAL           641
                */

                int playerStartHitPoints = isTest ? 10 : 50;
                int playerStartMana = isTest ? 250 : 500;

                BossState bossState = new BossState(lines);
                PlayerState playerState = PlayerState.initial(playerStartHitPoints, playerStartMana);
                GameState gameState = GameState.initial(playerState, bossState);
                Game game = new Game(gameState);

                debugLevel = 0;
                System.out.println("Part 1: " + game.solve(false));
                System.out.println("Part 2: " + game.solve(true));

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static int debugLevel = 0;

    static void log(int level, String fmt, Object... args) {
        if (level <= debugLevel) {
            System.out.printf(fmt, args);
        }
    }

    @RequiredArgsConstructor
    static class Game {
        final GameState initialGameState;

        public void test1() {
            runTestTurns(List.of(new Poison(), new MagicMissile()));
            runTestTurns(List.of(new MagicMissile(), new Drain()));
        }

        public void test() {
            //runTestTurns(List.of(new Poison(), new Recharge(), new Shield(), new MagicMissile(), new Poison(), new MagicMissile(), new MagicMissile(), new MagicMissile()));

            runTestTurns(List.of(new Poison(), new Drain(), new Recharge(), new Poison(), new Shield(), new Recharge(), new Poison(), new MagicMissile()));
        }

        private void runTestTurns(List<Spell> spells) {
            log(0, "start test --------%n");
            GameState state = initialGameState;
            for (Spell spell : spells) {
                log(0, "%s%n", state.toString());
                Set<Spell> nextSpells = state.possibleNextSpells();
                log(1, "Spells %s | next %s%n", state.spellsCast, nextSpells);

                state = state.playRound(spell, true);
            }
            log(0, "%s%n", state.toString());
            log(0, "end test --------%n");
        }

        public int solve(boolean hardMode) {
            int leastMana = 10_000;

            Set<GameState> currentStates = Collections.singleton(initialGameState);

            while (!currentStates.isEmpty()) {
                Set<GameState> nextGameStates = new HashSet<>();
                for (GameState state : currentStates) {
                    Set<Spell> nextSpells = state.possibleNextSpells();
                    log(1, "Spells %s | next %s%n", state.spellsCast, nextSpells);

                    if (nextSpells.isEmpty()) {
                        continue;           // no more spells
                    }

                    for (Spell nextSpell : nextSpells) {
                        GameState nextState = state.playRound(nextSpell, hardMode);
                        if (nextState.manaSpent >= leastMana) {
                            log(2,"** DISCARD: Exceeded best known mana spend %d%n", nextState.manaSpent);
                            continue;
                        }
                        switch (nextState.phase) {
                            case WON :
                                leastMana = nextState.manaSpent;
                                log(0, "*** WON with spend %d from casting %s%n", nextState.manaSpent, nextState.spellsCast);
                                break;
                            case IN_PROGRESS:
                                nextGameStates.add(nextState);
                                break;
                            case LOST:
                                log(1,"** DISCARD: lost the game casting %s%n", nextState.spellsCast);
                                break; // ignore
                        }
                    }
                }
                currentStates = nextGameStates;
            }
            return leastMana;
        }
    }

    @RequiredArgsConstructor
    @EqualsAndHashCode
    static class GameState {
        final int time;
        final PlayerState playerState;
        final BossState bossState;
        final List<Spell> spellsInEffect;
        final GamePhase phase;
        final int manaSpent;
        final List<Spell> spellsCast;
        final GameState previous;

        static GameState initial(PlayerState initialPlayerState, BossState initialBossState) {
            return new GameState(0, initialPlayerState, initialBossState, Collections.emptyList(), GamePhase.IN_PROGRESS, 0, Collections.emptyList(), null);
        }

        GameState playRound(Spell spell, boolean hardMode) {
            List<Spell> nextSpellsCast = new ArrayList<>(spellsCast);
            nextSpellsCast.add(spell);

            PlayerState nextPlayerState = playerState;
            BossState nextBossState = bossState;

            // player move
            log(2,"-- Player turn --%n");
            log(2,"- Player %s%n", playerState);
            log(2,"- Boss %s%n", bossState);
            if (hardMode) {
                nextPlayerState = nextPlayerState.hardMode();
            }
            if (!nextPlayerState.alive()) {
                return new GameState(time+1, nextPlayerState, this.bossState,
                        this.spellsCast,
                        GamePhase.LOST, this.manaSpent, nextSpellsCast, this);
            }

            List<Spell> playerTurnSpellsCast = new ArrayList<>();
            for (Spell spellInEffect : spellsInEffect) {
                Triple<PlayerState, BossState, Spell> newStates = spellInEffect.apply(this, nextPlayerState, nextBossState);
                nextPlayerState = newStates.getValue1();
                nextBossState = newStates.getValue2();
                playerTurnSpellsCast.add(newStates.getValue3());
            }

            nextPlayerState = spell.cast(nextPlayerState);
            playerTurnSpellsCast.add(spell);

            // boss move
            log(2,"-- Boss turn --%n");
            log(2,"- Player %s%n", nextPlayerState);
            log(2,"- Boss %s%n", nextBossState);

            List<Spell> bossTurnSpellsCast = new ArrayList<>();
            for (Spell spellInEffect : playerTurnSpellsCast.stream().filter(Spell::isInEffect).toList()) {
                Triple<PlayerState, BossState, Spell> newStates = spellInEffect.apply(this, nextPlayerState, nextBossState);
                nextPlayerState = newStates.getValue1();
                nextBossState = newStates.getValue2();
                bossTurnSpellsCast.add(newStates.getValue3());
            }

            if (nextBossState.alive()) {
                nextPlayerState = nextPlayerState.applyBossAttack(bossState);
            }

            int nextManaSpent = manaSpent + spell.cost();
            GamePhase nextPhase = nextPlayerState.alive() ? (nextBossState.alive() ? GamePhase.IN_PROGRESS : GamePhase.WON) : GamePhase.LOST;

            return new GameState(time+1, nextPlayerState, nextBossState,
                    bossTurnSpellsCast.stream().filter(Spell::isInEffect).toList(),
                    nextPhase, nextManaSpent, nextSpellsCast, this);
        }

        Set<Spell> possibleNextSpells() {
            Set<Spell> allSpells = Set.of(new MagicMissile(), new Drain(), new Shield(), new Poison(), new Recharge());
            Set<Spell> inEffect = spellsInEffect.stream().filter(s -> s.timer > 1).collect(Collectors.toSet());
            return allSpells.stream()
                    .filter(s -> !isSameSpellType(s, inEffect))     // not already active
                    .filter(s -> s.cost() <= playerState.mana)      // affordable
                    .collect(Collectors.toSet());
        }

        private static boolean isSameSpellType(Spell spell, Set<Spell> spellsInEffect) {
            return spellsInEffect.stream().map(Spell::getClass).anyMatch(sc -> spell.getClass() == sc);
        }

        @Override
        public String toString() {
            return String.format("Time: %d%n- Player: %s%n- Boss: %s%n- Phase: %s%n- Spells: %s%n- Spent: %d", time, playerState, bossState, phase, spellsCast, manaSpent);
        }

        public String dumpHistory() {
            String result = "";
            if (previous != null) result += previous.dumpHistory();
            result += this;
            result += "\n----------\n";
            return result;
        }
    }

    enum GamePhase {
        IN_PROGRESS,
        WON,
        LOST;
    }


    @RequiredArgsConstructor
    @EqualsAndHashCode
    static class PlayerState {
        final int hitPoints;
        final int mana;
        final int armor;
        static PlayerState initial(int initialHitPoints, int initialMana) {
            return new PlayerState(initialHitPoints, initialMana, 0);
        }

        public boolean alive() {
            return hitPoints > 0;
        }

        public PlayerState recover(int hits) {
            return new PlayerState(hitPoints + hits, mana, armor);
        }

        public PlayerState improveArmor(int temporaryArmor) {
            return new PlayerState(hitPoints, mana, temporaryArmor);
        }

        public PlayerState addMana(int extra) {
            return new PlayerState(hitPoints, mana + extra, armor);
        }

        public PlayerState spendMana(int cost) {
            return new PlayerState(hitPoints, mana - cost, armor);
        }

        public PlayerState applyBossAttack(BossState bossState) {
            int hit = Math.max(bossState.damage - armor, 1);
            log(2, "Boss attacks for %d damage%n%n", hit);
            return new PlayerState(hitPoints - hit, mana, armor);
        }

        public PlayerState hardMode() {
            log(2, "Hard mode causes 1 damage%n%n");
            return new PlayerState(hitPoints - 1, mana, armor);
        }

        @Override
        public String toString() {
            return String.format("%d hp, %d armor, %d mana", hitPoints, armor, mana);
        }
    }

    @RequiredArgsConstructor
    @EqualsAndHashCode
    static class BossState {
        final int hitPoints;
        final int damage;

        BossState(List<String> lines) {
            hitPoints = parseLine(lines.get(0));
            damage = parseLine(lines.get(1));
        }

        private static int parseLine(String line) {
            return Integer.parseInt(line.split(":")[1].trim());
        }

        public BossState hit(int hits) {
            return new BossState(hitPoints - hits, damage);
        }

        public boolean alive() {
            return hitPoints > 0;
        }

        @Override
        public String toString() {
            return String.format("%d hp", hitPoints);
        }
    }

    @EqualsAndHashCode
    static abstract class Spell {
        private final int timer;

        Spell(int timer) {
            this.timer = timer;
        }

        protected int nextTimer() {
            return timer - 1;
        }

        Triple<PlayerState, BossState, Spell> apply(GameState gameState, PlayerState playerState, BossState bossState) {
            if (timer < 0) throw new RuntimeException("Timer < 0!");
            BossState newBossState = playerState.alive() ? applyToBoss(gameState, bossState) : bossState;
            PlayerState newPlayerState = newBossState.alive() ? applyToPlayer(gameState, playerState) : playerState;
            Spell newSpell = decremented();
            if (newSpell.timer == 0) newPlayerState = revertPlayer(gameState, newPlayerState);

            return new Triple<>(newPlayerState, newBossState, newSpell);
        }

        public PlayerState cast(PlayerState playerState) {
            log(2, "Player casts %s%n", this.getClass().getSimpleName());
            return playerState.spendMana(cost());
        }

        abstract int cost();

        boolean isInEffect() {
            return timer > 0;
        }

        protected abstract PlayerState applyToPlayer(GameState gameState, PlayerState playerState);

        protected PlayerState revertPlayer(GameState gameState, PlayerState playerState) {
            log(2, "%s wears off%n", this.getClass().getSimpleName());
            return playerState;
        }
        protected abstract BossState applyToBoss(GameState gameState, BossState bossState);

        @Override
        public String toString() {
            return getClass().getSimpleName();
        }

        public abstract Spell decremented();
    }

    @EqualsAndHashCode(callSuper = true)
    static class Nothing extends Spell {
        Nothing() {
            super(0);
        }

        // just uses a turn
        int cost() {
            return 0;
        }

        protected BossState applyToBoss(GameState gameState, BossState bossState) {
            return bossState;
        }

        @Override
        public Spell decremented() {
            return new Nothing();
        }

        protected PlayerState applyToPlayer(GameState gameState, PlayerState playerState) {
            return playerState;
        }
    }

    @EqualsAndHashCode(callSuper = true)
    static class MagicMissile extends Spell {
        MagicMissile() {
            super(1);
        }

        MagicMissile(int timer) {
            super(timer);
        }

        // Magic Missile costs 53 mana. It instantly does 4 damage.
        int cost() {
            return 53;
        }

        protected BossState applyToBoss(GameState gameState, BossState bossState) {
            log(2, "Magic missile deals 4 damage; timer is now %d%n", nextTimer());
            return bossState.hit(4);
        }

        @Override
        public Spell decremented() {
            return new MagicMissile(nextTimer());
        }

        protected PlayerState applyToPlayer(GameState gameState, PlayerState playerState) {
            return playerState;
        }
    }

    @EqualsAndHashCode(callSuper = true)
    static class Drain extends Spell {
        // Drain costs 73 mana. It instantly does 2 damage and heals you for 2 hit points.
        Drain() {
            super(1);
        }

        Drain(int timer) {
            super(timer);
        }

        int cost() {
            return 73;
        }

        protected BossState applyToBoss(GameState gameState, BossState bossState) {
            log(2, "Drain deals 2 damage; timer is now %d%n", nextTimer());
            return bossState.hit(2);
        }

        @Override
        public Spell decremented() {
            return new Drain(nextTimer());
        }

        protected PlayerState applyToPlayer(GameState gameState, PlayerState playerState) {
            log(2, "Drain provides 2 recovery; timer is now %d%n", nextTimer());
            return playerState.recover(2);
        }
    }

    @EqualsAndHashCode(callSuper = true)
    static class Shield extends Spell {
        // costs 113 mana. It starts an effect that lasts for 6 turns. While it is active, your armor is increased by 7.
        Shield() {
            super(6);
        }

        Shield(int timer) {
            super(timer);
        }

        int cost() {
            return 113;
        }

        protected BossState applyToBoss(GameState gameState, BossState bossState) {
            return bossState;
        }

        @Override
        public Spell decremented() {
            return new Shield(nextTimer());
        }

        protected PlayerState applyToPlayer(GameState gameState, PlayerState playerState) {
            log(2, "Shield improves 7 armor; timer is now %d%n", nextTimer());
            return playerState.improveArmor(7);
        }

        protected PlayerState revertPlayer(GameState gameState, PlayerState playerState) {
            log(2, "Shield no longer improves armor; timer is now %d%n", nextTimer());
            return playerState.improveArmor(0);
        }
    }

    @EqualsAndHashCode(callSuper = true)
    static class Poison extends Spell {
        // costs 173 mana. It starts an effect that lasts for 6 turns. At the start of each turn while it is active, it deals the boss 3 damage.
        Poison() {
            super(6);
        }

        Poison(int timer) {
            super(timer);
        }

        int cost() {
            return 173;
        }

        protected BossState applyToBoss(GameState gameState, BossState bossState) {
            log(2, "Poison deals 3 damage; timer is now %d%n", nextTimer());
            return bossState.hit(3);
        }

        @Override
        public Spell decremented() {
            return new Poison(nextTimer());
        }

        protected PlayerState applyToPlayer(GameState gameState, PlayerState playerState) {
            return playerState;
        }
    }

    @EqualsAndHashCode(callSuper = true)
    static class Recharge extends Spell {
        // costs 229 mana. It starts an effect that lasts for 5 turns. At the start of each turn while it is active, it gives you 101 new mana.
        Recharge() {
            super(5);
        }

        Recharge(int timer) {
            super(timer);
        }

        int cost() {
            return 229;
        }

        protected BossState applyToBoss(GameState gameState, BossState bossState) {
            return bossState;
        }

        @Override
        public Spell decremented() {
            return new Recharge(nextTimer());
        }

        protected PlayerState applyToPlayer(GameState gameState, PlayerState playerState) {
            log(2, "Recharge provides 101 mana; its timer is now %d%n", nextTimer());
            return playerState.addMana(101);
        }
    }
}