package com.meramera.command;

import com.meramera.data.FruitData;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;

/** /meramera grant [гравці] та /meramera revoke [гравці] (потрібен рівень доступу 2). */
public final class MeraCommand {

    private MeraCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("meramera")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("grant")
                        .executes(ctx -> set(ctx.getSource(), List.of(ctx.getSource().getPlayerOrException()), true))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> set(ctx.getSource(), EntityArgument.getPlayers(ctx, "targets"), true))))
                .then(Commands.literal("revoke")
                        .executes(ctx -> set(ctx.getSource(), List.of(ctx.getSource().getPlayerOrException()), false))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> set(ctx.getSource(), EntityArgument.getPlayers(ctx, "targets"), false)))));
    }

    private static int set(CommandSourceStack source, Collection<ServerPlayer> targets, boolean value) {
        for (ServerPlayer player : targets) {
            FruitData.set(player, value);
        }
        int count = targets.size();
        source.sendSuccess(() -> Component.translatable(
                value ? "command.meramera.granted" : "command.meramera.revoked", count), true);
        return count;
    }
}
