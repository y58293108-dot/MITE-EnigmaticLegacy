package org.moddedmite.enigmatic;

import com.google.common.eventbus.Subscribe;
import net.minecraft.ServerPlayer;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.event.PlayerLoggedInEvent;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;

public class EnigmaticEventBusHandler {
    @Subscribe
    public void onItemRegister(ItemRegistryEvent event) {
        EnigmaticItems.registerAll(event);
    }

    @Subscribe
    public void onRecipeRegister(RecipeRegistryEvent event) {
        EnigmaticRecipes.registerAll(event);
    }

    @Subscribe
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        ServerPlayer player = event.getPlayer();
        if (player != null) {
            EnigmaticCore.grantStarterKitIfNeeded(player);
            EnigmaticNet.syncToClient(player);
        }
    }
}
