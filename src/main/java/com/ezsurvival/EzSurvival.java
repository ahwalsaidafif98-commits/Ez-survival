package com.ezsurvival;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.mob.PiglinEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class EzSurvival implements ModInitializer {
    private static final int MAX = 6400; // 100 stack per perintah, agar game tidak lag

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) ->
            dispatcher.register(literal("emerald")
                .then(argument("jumlah", IntegerArgumentType.integer(1, MAX))
                    .executes(c -> give(c.getSource(), IntegerArgumentType.getInteger(c, "jumlah")))
                    .then(literal("stack")
                        .executes(c -> give(c.getSource(), IntegerArgumentType.getInteger(c, "jumlah") * 64))))));

        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!Config.INSTANCE.piglinTrade || hand != Hand.MAIN_HAND || player.isSpectator()
                    || !(entity instanceof PiglinEntity piglin) || piglin.isBaby()
                    || player.getMainHandStack().isOf(Items.GOLD_INGOT)) { // barter biasa tetap jalan
                return ActionResult.PASS;
            }
            if (player instanceof ServerPlayerEntity serverPlayer) PiglinTrades.open(serverPlayer);
            return ActionResult.success(world.isClient);
        });
    }

    private static int give(ServerCommandSource source, int amount) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        if (!Config.INSTANCE.emeraldCommand) {
            source.sendError(Text.literal("/emerald dimatikan di pengaturan ez Survival"));
            return 0;
        }
        if (amount > MAX) {
            source.sendError(Text.literal("Maksimal " + MAX + " emerald (100 stack)"));
            return 0;
        }
        for (int left = amount; left > 0; left -= 64) {
            ItemStack stack = new ItemStack(Items.EMERALD, Math.min(left, 64));
            player.getInventory().insertStack(stack);
            if (!stack.isEmpty()) player.dropItem(stack, false); // tas penuh: jatuh di kaki
        }
        source.sendFeedback(() -> Text.literal("Kamu dapat " + amount + " emerald"), false);
        return amount;
    }
}
