package com.shadowbattler.simulator.model.battle;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;

public class BattleLog {
    private final List<LogEntry> list;

    public static class LogEntry {
        final boolean isPlayer;
        final byte action;
        final int beforeHp;
        final int afterHp;
        final int time;
        final int turn;

        LogEntry(
            boolean isPlayer,
            byte action,
            int beforeHp,
            int afterHp,
            int time,
            int turn
        ) {
            this.isPlayer = isPlayer;
            this.action = action;
            this.beforeHp = beforeHp;
            this.afterHp = afterHp;
            this.time = time;
            this.turn = turn;
        }

        public boolean isPlayer() {
            return this.isPlayer;
        }

        @JsonIgnore
        public byte getAction() {
            return this.action;
        }

        @JsonProperty(value="action")
        public String getActionName() {
            return Actions.getName(this.action);
        }

        public int getBeforeHp() {
            return this.beforeHp;
        }

        public int getAfterHp() {
            return this.afterHp;
        }

        public int getTime() {
            return this.time;
        }

        public int getTurn() {
            return this.turn;
        }

        @Override
        public String toString() {
            final StringBuilder sb = new StringBuilder();
            sb.append("[Turn ")
                .append(this.turn)
                .append(", ")
                .append(this.time/1000d)
                .append("s] ")
                .append(this.isPlayer ? "PLAYER_" : "OPPONENT_")
                .append(Actions.getName(this.action));
            
            if (this.action == Actions.FAST_ATTACK || Actions.isChargedAttack(this.action)) {
                sb.append(" (");
                if (this.beforeHp == this.afterHp && Actions.isChargedAttack(this.action)) {
                    sb.append("SHIELDED");
                } else {
                    sb.append(this.beforeHp)
                        .append("HP -> ")
                        .append(this.afterHp)
                        .append("HP");
                }
                sb.append(")");
            }
            return sb.toString();
        }
    }

    public BattleLog() {
        this.list = new ArrayList<>();
    }

    public BattleLog(BattleLog other) {
        this.list = new ArrayList<>(other.list);
    }

    @JsonValue
    public List<LogEntry> getEntries() {
        return List.copyOf(this.list);
    }
    
    /**
     * logs an entry performed in the given state. entries must be logged sequentially
     * @param state the state in which the action was performed
     * @param user the user who performed the action
     * @param action the action to log
     * @param beforeHp the hp of the opponent before the action
     * @param afterHp the hp of the opponent after the action
     * @throws IllegalStateException if an action is added which occurred before an already existing entry
     */
    public void addEntry(BattleState state, boolean isPlayer, byte action, int beforeHp, int afterHp) {
        if (!list.isEmpty()) {
            final LogEntry last = this.list.getLast();
            if (last.getTime() > state.timeElapsed || last.getTurn() > state.turnsElapsed) {
                throw new IllegalStateException("attempted to add log entry that occurs before previous entry");
            }
        }

        this.list.add(new LogEntry(
            isPlayer, 
            action, 
            beforeHp, 
            afterHp, 
            state.timeElapsed, 
            state.turnsElapsed
        ));
    }

    @Override
    public String toString() {
        return "BattleLog" + list;
    }
}
