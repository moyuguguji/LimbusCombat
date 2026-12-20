package top.morenrx.limbuscombat.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import top.morenrx.limbuscombat.data.PlayerResistanceKnowledge;
import top.morenrx.limbuscombat.init.LCAttachments;
import top.morenrx.limbuscombat.network.S2CSyncPlayerKnowledgePacket;

import java.util.List;

public class LCCommands {
    public static void init() {
        NeoForge.EVENT_BUS.addListener(LCCommands::onRegisterCommands);
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("limbus_combat")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("knowledge")
                        .then(Commands.literal("unlock_all")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    PlayerResistanceKnowledge knowledge = player.getData(LCAttachments.PLAYER_KNOWLEDGE);
                                    List<ResourceLocation> allIds = BuiltInRegistries.ENTITY_TYPE.keySet().stream().toList();
                                    knowledge.unlockAll(allIds);
                                    PacketDistributor.sendToPlayer(player, new S2CSyncPlayerKnowledgePacket(knowledge.getRawMap()));
                                    ctx.getSource().sendSuccess(() -> Component.translatable("commands.limbus_combat.knowledge.unlock_all"), true);
                                    return 1;
                                }))
                        .then(Commands.literal("reset")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    PlayerResistanceKnowledge knowledge = player.getData(LCAttachments.PLAYER_KNOWLEDGE);
                                    knowledge.clear();
                                    PacketDistributor.sendToPlayer(player, new S2CSyncPlayerKnowledgePacket(knowledge.getRawMap()));
                                    ctx.getSource().sendSuccess(() -> Component.translatable("commands.limbus_combat.knowledge.reset"), true);
                                    return 1;
                                }))));
    }
}
