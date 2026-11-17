import { ClientData } from "./ClientData"
import { Move } from "./Move"
import { Opponent } from "./Opponent"
import { Species } from "./Species"

export type LogEntry = {
    action: "NONE" | "FAST" | "STUN" | "SWITCH_1" | "SWITCH_2" | "SWITCH_3" | "CHARGED_1" | "CHARGED_2",
    afterHp: number,
    beforeHp: number,
    player: boolean,
    time: number,
    turn: number
}

export type BattleResultRaw = {
    timeElapsed: number,
    timeElapsedVariance: number,
    winPercent: number,
    hpPercent: number,
    score: number,
    playerLevel: number,
    trainerLevel: number,
    playerFastMove: string,
    playerChargedMove1: string,
    playerChargedMove2?: string,
    playerSpecies: string,
    opponent: string,
    log: undefined | LogEntry[]
}

export type BattleResult = {
    timeElapsed: number,
    timeElapsedVariance: number,
    winPercent: number,
    hpPercent: number,
    score: number,
    playerLevel: number,
    trainerLevel: number,
    playerFastMove: Move,
    playerChargedMove1: Move,
    playerChargedMove2?: Move,
    playerSpecies: Species,
    opponent: Opponent,
    log: undefined | unknown[]
}

export const BattleResult = {
    fromRaw(raw: BattleResultRaw, clientData: ClientData): BattleResult {
        return {
            timeElapsed: raw.timeElapsed,
            timeElapsedVariance: raw.timeElapsedVariance,
            winPercent: raw.winPercent,
            hpPercent: raw.hpPercent,
            score: raw.score,
            playerFastMove: clientData.moves[raw.playerFastMove],
            playerChargedMove1: clientData.moves[raw.playerChargedMove1],
            playerChargedMove2: raw.playerChargedMove2 ? clientData.moves[raw.playerChargedMove2] : undefined,
            playerSpecies: clientData.species[raw.playerSpecies],
            opponent: clientData.opponents[raw.opponent],
            playerLevel: raw.playerLevel,
            trainerLevel: raw.trainerLevel,
            log: raw.log
        }
    }
}