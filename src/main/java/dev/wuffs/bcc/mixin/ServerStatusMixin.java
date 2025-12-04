package dev.wuffs.bcc.mixin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wuffs.bcc.contract.ServerDataExtension;
import dev.wuffs.bcc.data.BetterStatus;
import dev.wuffs.bcc.data.BetterStatusServerHolder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.status.ServerStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(ServerStatus.class)
public class ServerStatusMixin implements ServerDataExtension {
    @Shadow
    @Final
    @Mutable
    public static Codec<ServerStatus> CODEC;

    private Optional<BetterStatus> betterStatus = Optional.of(BetterStatusServerHolder.INSTANCE.getStatus());

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void modifyCodec(CallbackInfo ci) {
        CODEC = RecordCodecBuilder.create((instance) -> instance.group(
                ComponentSerialization.CODEC.lenientOptionalFieldOf("description", CommonComponents.EMPTY).forGetter(ServerStatus::description),
                ServerStatus.Players.CODEC.lenientOptionalFieldOf("players").forGetter(ServerStatus::players),
                ServerStatus.Version.CODEC.lenientOptionalFieldOf("version").forGetter(ServerStatus::version),
                ServerStatus.Favicon.CODEC.lenientOptionalFieldOf("favicon").forGetter(ServerStatus::favicon),
                Codec.BOOL.optionalFieldOf("enforcesSecureChat", false).forGetter(ServerStatus::enforcesSecureChat),
                Codec.BOOL.optionalFieldOf("isModded", Boolean.FALSE).forGetter(ServerStatus::isModded),
                BetterStatus.CODEC.lenientOptionalFieldOf("bcc").forGetter(status -> ((ServerDataExtension) (Object) status).getBetterData())
        ).apply(instance, (description, players, version, favicon, enforcesSecureChat, isModded, bcc) -> {
            ServerStatus status = new ServerStatus(description, players, version, favicon, enforcesSecureChat, isModded);
            ((ServerDataExtension) (Object) status).setBetterData(bcc.get());

            return status;
        }));
    }

    public void setBetterData(BetterStatus status) {
        this.betterStatus = Optional.of(status);
    }

    public Optional<BetterStatus> getBetterData() {
        return this.betterStatus;
    }
}