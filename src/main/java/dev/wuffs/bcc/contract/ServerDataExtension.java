package dev.wuffs.bcc.contract;

import dev.wuffs.bcc.data.BetterStatus;

import java.util.Optional;

public interface ServerDataExtension {
    void setBetterData(BetterStatus status);

    Optional<BetterStatus> getBetterData();
}