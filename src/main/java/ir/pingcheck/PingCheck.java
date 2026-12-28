package ir.pingcheck;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class PingCheck implements ModInitializer {
    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> dispatcher.register(
            literal("ping")
                .executes(c -> {
                    reply(c, line(c.getSource().getPlayerOrThrow()));
                    return 1;
                })
                .then(literal("all").executes(c -> {
                    reply(c, text("--- Ping ---", Formatting.GOLD, Formatting.BOLD));
                    c.getSource().getServer().getPlayerManager().getPlayerList()
                        .forEach(p -> reply(c, line(p)));
                    return 1;
                }))
                .then(literal("server").executes(c -> {
                    float mspt = c.getSource().getServer().getTickTime();
                    double tps = Math.min(20.0, 1000.0 / Math.max(mspt, 1.0f));
                    Formatting color = tps >= 18 ? Formatting.GREEN : tps >= 14 ? Formatting.YELLOW : Formatting.RED;
                    reply(c, text(String.format(Locale.ROOT, "Server TPS: %.1f / 20  (%.1f ms per tick)", tps, mspt),
                        color, Formatting.BOLD));
                    return 1;
                }))
                .then(argument("player", EntityArgumentType.player()).executes(c -> {
                    reply(c, line(EntityArgumentType.getPlayer(c, "player")));
                    return 1;
                }))
        ));
    }

    private static MutableText text(String message, Formatting... style) {
        return Text.literal(message).formatted(style);
    }

    private static void reply(CommandContext<ServerCommandSource> c, Text message) {
        c.getSource().sendFeedback(message, false);
    }

    private static MutableText line(ServerPlayerEntity player) {
        int ping = player.pingMilliseconds;
        Formatting color = ping < 100 ? Formatting.GREEN : ping < 200 ? Formatting.YELLOW : Formatting.RED;
        return text(player.getGameProfile().getName() + ": ", Formatting.WHITE, Formatting.BOLD)
            .append(text(ping + " ms", color, Formatting.BOLD));
    }
}
