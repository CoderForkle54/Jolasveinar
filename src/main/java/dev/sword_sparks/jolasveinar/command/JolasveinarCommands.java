package dev.sword_sparks.jolasveinar.command;

import com.mojang.brigadier.CommandDispatcher;

import dev.sword_sparks.jolasveinar.JolasveinarConfig;
import dev.sword_sparks.jolasveinar.season.SeasonClock;
import dev.sword_sparks.jolasveinar.season.YuleLad;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class JolasveinarCommands {
    private JolasveinarCommands() {}

    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("jolasveinar")
                .requires(Commands.hasPermission(
                        new PermissionCheck.Require(
                                new Permission.HasCommandLevel(
                                        PermissionLevel.byId(JolasveinarConfig.commandPermissionLevel())))))
                .then(Commands.literal("start").executes(ctx -> {
                    ServerLevel level = ctx.getSource().getLevel();
                    SeasonClock.get(level).startAtNextNightfall(level);
                    ctx.getSource().sendSuccess(
                            () -> Component.translatable("command.jolasveinar.started"), true);
                    return 1;
                }))
                .then(Commands.literal("reset").executes(ctx -> {
                    ServerLevel level = ctx.getSource().getLevel();
                    SeasonClock.get(level).reset();
                    ctx.getSource().sendSuccess(
                            () -> Component.translatable("command.jolasveinar.reset"), true);
                    return 1;
                }))
                .then(Commands.literal("status").executes(ctx -> {
                    ServerLevel level = ctx.getSource().getLevel();
                    SeasonClock.Night night = SeasonClock.get(level).currentNight(level);
                    if (night.active()) {
                        YuleLad lad = YuleLad.forNight(night.index());
                        ctx.getSource().sendSuccess(() -> Component.translatable(
                                "command.jolasveinar.status.active",
                                night.index(), lad.icelandic()), false);
                    } else {
                        ctx.getSource().sendSuccess(() -> Component.translatable(
                                "command.jolasveinar.status.inactive"), false);
                    }
                    return 1;
                })));
    }
}