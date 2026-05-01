package com.littlecircleoo.dynamicmotd.mixin;

import com.littlecircleoo.dynamicmotd.Dynamicmotd;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerStatusPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Objects;

@Mixin(ServerStatusPacketListenerImpl.class)
abstract public class ServerStatusPacketListenerImplMixin {

    @Redirect(
            method = "handleStatusRequest",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/network/ServerStatusPacketListenerImpl;status:Lnet/minecraft/network/protocol/status/ServerStatus;")
    )
    public ServerStatus injectHandleStatusRequest(final ServerStatusPacketListenerImpl instance) {
        final Dynamicmotd mod = Dynamicmotd.get();
        final MinecraftServer minecraftServer = Objects.requireNonNull(mod.requireServer(), "server cannot be null");
        final ServerStatus vanillaStatus = Objects.requireNonNull(minecraftServer.getStatus(), "vanillaStatus cannot be null");

        ServerLevel world = minecraftServer.overworld();

        String weather = world.isThundering() ? "雷雨" : world.isRaining() ? "雨天" : "晴天";
        String weatherIcon = world.isThundering() ? "\u26C8" : world.isRaining() ? "\uD83C\uDF27" : "\u2600";

        long rawGameDay = world.getDayTime() / 24000;
        String gameDay = "" + rawGameDay;

        String moonPhase = switch ((int) (rawGameDay % 8)) {
            case 0 -> "\uD83C\uDF15";
            case 1 -> "\uD83C\uDF16";
            case 2 -> "\uD83C\uDF17";
            case 3 -> "\uD83C\uDF18";
            case 4 -> "\uD83C\uDF11";
            case 5 -> "\uD83C\uDF12";
            case 6 -> "\uD83C\uDF13";
            case 7 -> "\uD83C\uDF14";
            default -> "";
        };

        long rawGameTime = (long) (world.getDayTime() * 3.6 / 60);
        String gameTime = String.format("%02d:%02d", (rawGameTime / 60 + 6) % 24, rawGameTime % 60);

        Component vanillaDescription = vanillaStatus.description();
        Component modifiedDescription = vanillaStatus.description().copy()
                .append("\n")
                .append(Component.literal("当前为第").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(gameDay).withStyle(ChatFormatting.AQUA))
                .append(Component.literal("游戏日, 时间:").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(gameTime).withStyle(ChatFormatting.YELLOW))
                .append(Component.literal(", 天气:").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(weatherIcon).withStyle(ChatFormatting.WHITE))
                .append(Component.literal(weather).withStyle(ChatFormatting.LIGHT_PURPLE))
                .append(Component.literal(", 月相:").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(moonPhase).withStyle(ChatFormatting.WHITE));

        return new ServerStatus(modifiedDescription, vanillaStatus.players(), vanillaStatus.version(), vanillaStatus.favicon(), vanillaStatus.enforcesSecureChat(), vanillaStatus.isModded());
    }
}
