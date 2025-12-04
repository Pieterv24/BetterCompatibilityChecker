package dev.wuffs.bcc.mixin;

import dev.wuffs.bcc.contract.ServerDataExtension;
import dev.wuffs.bcc.data.BetterStatus;
import net.minecraft.client.multiplayer.ServerData;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Optional;

@Mixin(ServerData.class)
public class ServerDataMixin implements ServerDataExtension {
    public Optional<BetterStatus> betterStatus = Optional.empty();

    @Override
    public void setBetterData(BetterStatus status) {
        this.betterStatus = Optional.of(status);
    }

    @Override
    public Optional<BetterStatus> getBetterData() {
        return this.betterStatus;
    }
}
