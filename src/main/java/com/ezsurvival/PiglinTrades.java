package com.ezsurvival;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.village.SimpleMerchant;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradedItem;

public class PiglinTrades {
    public static void open(ServerPlayerEntity player) {
        TradeOfferList offers = new TradeOfferList();
        offers.add(offer(Items.EMERALD, 1, Items.GOLD_INGOT, 8));
        offers.add(offer(Items.EMERALD, 2, Items.GOLDEN_APPLE, 1));
        offers.add(offer(Items.EMERALD, 16, Items.ENCHANTED_GOLDEN_APPLE, 1));
        offers.add(offer(Items.EMERALD, 2, Items.ENDER_PEARL, 4));
        offers.add(offer(Items.EMERALD, 4, Items.BLAZE_ROD, 4));
        offers.add(offer(Items.EMERALD, 3, Items.OBSIDIAN, 8));
        offers.add(offer(Items.EMERALD, 2, Items.QUARTZ, 16));
        offers.add(offer(Items.EMERALD, 3, Items.DIAMOND, 1));
        offers.add(offer(Items.EMERALD, 12, Items.ANCIENT_DEBRIS, 1));
        offers.add(offer(Items.EMERALD, 4, Items.NETHER_WART, 8));
        offers.add(offer(Items.GOLD_INGOT, 4, Items.EMERALD, 2));
        offers.add(offer(Items.GOLD_NUGGET, 16, Items.EMERALD, 1));

        SimpleMerchant merchant = new SimpleMerchant(player);
        merchant.setOffersFromServer(offers);
        merchant.sendOffers(player, Text.literal("Dagangan Piglin"), 1);
    }

    private static TradeOffer offer(Item pay, int payCount, Item get, int getCount) {
        return new TradeOffer(new TradedItem(pay, payCount), new ItemStack(get, getCount), 9999, 0, 0.0f);
    }
}
