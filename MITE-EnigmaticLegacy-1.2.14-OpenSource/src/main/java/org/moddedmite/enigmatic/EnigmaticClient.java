package org.moddedmite.enigmatic;

import com.inf1nlty.elytra.ElytraPhysics;
import com.inf1nlty.elytra.ItemElytra;
import com.inf1nlty.elytra.client.ModelElytra;
import net.minecraft.EntityPlayer;
import net.minecraft.FontRenderer;
import net.minecraft.GameSettings;
import net.minecraft.Gui;
import net.minecraft.GuiIngame;
import net.minecraft.KeyBinding;
import net.minecraft.Minecraft;
import net.minecraft.Packet250CustomPayload;
import net.minecraft.ResourceLocation;
import net.minecraft.ScaledResolution;
import net.minecraft.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.Arrays;

public final class EnigmaticClient {
    public static final ResourceLocation UNSEEN_ARMOR_TEX =
            new ResourceLocation("enigmaticlegacy", "textures/models/armor/unseen_armor.png");
    public static final ResourceLocation ETHERIUM_LAYER_1_TEX =
            new ResourceLocation("enigmaticlegacy", "textures/models/armor/etherium_layer_1.png");
    public static final ResourceLocation ETHERIUM_LAYER_2_TEX =
            new ResourceLocation("enigmaticlegacy", "textures/models/armor/etherium_layer_2.png");

    public static final ResourceLocation VANILLA_ELYTRA_TEX =
            new ResourceLocation("elytra", "textures/entity/elytra.png");
    public static final ResourceLocation MAJESTIC_ELYTRA_TEX =
            new ResourceLocation("enigmaticlegacy", "textures/models/misc/elytra.png");
    public static final ResourceLocation CHAOS_ELYTRA_TEX =
            new ResourceLocation("enigmaticlegacy", "textures/models/misc/chaos_elytra.png");
    public static final ResourceLocation BAUBLES_EXT_TEX =
            new ResourceLocation("enigmaticlegacy", "textures/gui/baubles_extension.png");

    private static ModelElytra wingModel;

    public static KeyBinding keySpellstone;
    public static KeyBinding keyEnderChest;

    public static boolean clientCursed = false;
    public static boolean clientRedeemed = false;
    public static int clientWorthyPermille = 0;
    public static int clientSpellCd = 0;
    public static int clientSpellMaxCd = 100;
    public static boolean clientArmorVisible = false;
    public static boolean clientShieldActive = false;
    public static boolean clientExtraRingUnlocked = false;
    public static boolean clientVoidTomeScrollUnlocked = false;
    public static final int[] clientBagBookIds = new int[9];
    public static boolean clientForbiddenFruit = false;

    private static String toastText = null;
    private static int toastTicks = 0;
    private static boolean lastSpaceDown = false;
    private static boolean lastJumpSynced = false;

    private EnigmaticClient() {}

    public static void appendKeyBindings(GameSettings settings) {
        if (settings == null || settings.keyBindings == null) return;
        for (KeyBinding kb : settings.keyBindings) {
            if (kb != null && "key.enigmatic.spellstone".equals(kb.keyDescription)) {
                return;
            }
        }
        keySpellstone = new KeyBinding("key.enigmatic.spellstone", Keyboard.KEY_N);
        keyEnderChest = new KeyBinding("key.enigmatic.ender_chest", Keyboard.KEY_O);
        KeyBinding[] oldArr = settings.keyBindings;
        KeyBinding[] newArr = Arrays.copyOf(oldArr, oldArr.length + 2);
        newArr[oldArr.length] = keySpellstone;
        newArr[oldArr.length + 1] = keyEnderChest;
        settings.keyBindings = newArr;
    }

    public static void onClientTick() {
        if (toastTicks > 0) toastTicks--;
        org.moddedmite.enigmatic.compat.EnigmaticEmiRuntimeHook.onClientTick();
        if (clientSpellCd > 0) clientSpellCd--;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null || mc.theWorld == null) {
            clientCursed = false;
            clientRedeemed = false;
            clientWorthyPermille = 0;
            clientSpellCd = 0;
            clientShieldActive = false;
            clientExtraRingUnlocked = false;
            clientVoidTomeScrollUnlocked = false;
            clientForbiddenFruit = false;
            Arrays.fill(clientBagBookIds, 0);
            return;
        }

        EnigmaticPlayerData localData = EnigmaticPlayerData.get(mc.thePlayer);
        localData.armorVisible = clientArmorVisible;
        localData.unlockedExtraRingSlot = clientExtraRingUnlocked;
        localData.unlockedVoidTomeScrollSlot = clientVoidTomeScrollUnlocked;
        for (int i = 0; i < 9; i++) {
            int bid = clientBagBookIds[i];
            localData.antiqueBagBooks[i] = (bid > 0 && bid < net.minecraft.Item.itemsList.length && net.minecraft.Item.itemsList[bid] != null)
                    ? new ItemStack(net.minecraft.Item.itemsList[bid], 1) : null;
        }
        localData.forbiddenFruitEaten = clientForbiddenFruit;
        if (clientWorthyPermille > 0) {
            localData.totalPlayTicks = 10000L;
            localData.cursedPlayTicks = (long) clientWorthyPermille * 10L;
        }

        if (mc.currentScreen != null) return;

        if (keySpellstone != null && keySpellstone.isPressed()) {
            EnigmaticNet.sendC2S(mc.thePlayer, EnigmaticNet.C2S_SPELLSTONE, mc.thePlayer.isSneaking());
        }
        if (keyEnderChest != null && keyEnderChest.isPressed()) {
            EnigmaticNet.sendC2S(mc.thePlayer, EnigmaticNet.C2S_QUICK_KEY, mc.thePlayer.isSneaking());
        }

        boolean jumpNow = Keyboard.isKeyDown(Keyboard.KEY_SPACE);
        if (jumpNow != lastJumpSynced && ElytraPhysics.getElytraFlying(mc.thePlayer)) {
            lastJumpSynced = jumpNow;
            EnigmaticNet.sendC2S(mc.thePlayer, EnigmaticNet.C2S_JUMP_STATE, jumpNow);
        }
    }

    /** Unified Elytra client tick supporting Chestplate slot AND Baubles BACK slot! */
    public static void handleUnifiedElytraClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null || mc.theWorld == null) return;
        if (mc.currentScreen != null) {
            lastSpaceDown = Keyboard.isKeyDown(Keyboard.KEY_SPACE);
            return;
        }
        EntityPlayer player = mc.thePlayer;
        ItemStack elytraStack = EnigmaticElytraBridge.findActiveElytra(player);
        boolean spaceDown = Keyboard.isKeyDown(Keyboard.KEY_SPACE);
        boolean justPressed = spaceDown && !lastSpaceDown;
        boolean flying = ElytraPhysics.getElytraFlying(player);

        if (justPressed && !flying && !player.onGround && player.motionY < 0.0D && !player.isInWater() && elytraStack != null) {
            sendElytraPacket(mc, "elytra:start");
            ElytraPhysics.setElytraFlying(player, true);
            ElytraPhysics.setTicksElytraFlying(player, 0);
            EnigmaticNet.sendC2S(mc.thePlayer, EnigmaticNet.C2S_JUMP_STATE, true);
            lastJumpSynced = true;
        } else if (flying) {
            boolean shouldStop = player.onGround || player.isInWater() || elytraStack == null;
            if (shouldStop) {
                sendElytraPacket(mc, "elytra:stop");
                ElytraPhysics.setElytraFlying(player, false);
                ElytraPhysics.setTicksElytraFlying(player, 0);
                if (lastJumpSynced) {
                    lastJumpSynced = false;
                    EnigmaticNet.sendC2S(mc.thePlayer, EnigmaticNet.C2S_JUMP_STATE, false);
                }
            }
        }
        lastSpaceDown = spaceDown;
    }

    private static void sendElytraPacket(Minecraft mc, String channel) {
        Packet250CustomPayload pkt = new Packet250CustomPayload(channel, new byte[0]);
        if (mc.getNetHandler() != null) {
            mc.getNetHandler().addToSendQueue(pkt);
        } else if (mc.thePlayer != null && mc.thePlayer.sendQueue != null) {
            mc.thePlayer.sendQueue.addToSendQueue(pkt);
        }
    }

    /** Renders 3D back wings for Vanilla Elytra, Majestic Elytra, and Chaos Elytra from Chestplate OR Baubles BACK slot! */
    public static void renderUnifiedBackElytra(EntityPlayer player) {
        ItemStack stack = EnigmaticElytraBridge.findRenderElytra(player);
        if (stack == null) return;

        if (wingModel == null) {
            wingModel = new ModelElytra();
        }
        ResourceLocation tex = VANILLA_ELYTRA_TEX;
        if (stack.getItem() instanceof ItemEnigmaticElytra) {
            ItemEnigmaticElytra ee = (ItemEnigmaticElytra) stack.getItem();
            tex = ee.isChaos ? CHAOS_ELYTRA_TEX : MAJESTIC_ELYTRA_TEX;
        }

        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        Minecraft.getMinecraft().getTextureManager().bindTexture(tex);

        int color = ItemElytra.getColorStatic(stack);
        if (color != -1 && tex == VANILLA_ELYTRA_TEX) {
            float r = ((color >> 16) & 255) / 255.0F;
            float g = ((color >> 8) & 255) / 255.0F;
            float b = (color & 255) / 255.0F;
            GL11.glColor4f(r, g, b, 1.0F);
        } else {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        GL11.glTranslatef(0.0F, 0.0F, 0.125F);
        boolean flying = ElytraPhysics.getElytraFlying(player);
        boolean sneaking = player.isSneaking();
        wingModel.setupAnim(flying, sneaking, player.rotationPitch);
        wingModel.render(0.0625F);

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();
    }

    private static int slotIconUvX(int baubleSlot) {
        switch (baubleSlot) {
            case BaublesBridge.SLOT_SPELLSTONE: return 18;
            case BaublesBridge.SLOT_SCROLL_1:
            case BaublesBridge.SLOT_SCROLL_2:
            case BaublesBridge.SLOT_SCROLL_3: return 36;
            case BaublesBridge.SLOT_EXTRA_RING: return 54;
            case BaublesBridge.SLOT_EXTRA_AMULET: return 72;
            default: return 0;
        }
    }

    /** Seamlessly extends Baubles' right-side rounded GUI panel downward and renders native pixel-art empty-slot silhouettes! */
    @SuppressWarnings("rawtypes")
    public static void drawSeamlessBaublesExtension(Gui gui, int guiLeft, int guiTop, EntityPlayer player, java.util.List containerSlots) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || gui == null || player == null || containerSlots == null) return;

        int activeCount = BaublesBridge.refreshDynamicSlotLayout(containerSlots, player);
        if (activeCount <= 0) return;

        int extraRows = (activeCount <= 3) ? 1 : 2;
        int bodyHeight = extraRows * 18;

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(3553);
        mc.getTextureManager().bindTexture(BAUBLES_EXT_TEX);

        // 1. Overwrite Baubles' old bottom border (y=79..85) with continuous 68px-wide side walls & #C6C6C6 body
        gui.drawTexturedModalRect(guiLeft + 177, guiTop + 79, 0, 0, 68, bodyHeight);
        // 2. Cap the bottom of the extended panel with Baubles' exact 68x7 rounded bottom border
        gui.drawTexturedModalRect(guiLeft + 177, guiTop + 79 + bodyHeight, 0, 40, 68, 7);

        // 3. Draw each unlocked recessed 18x18 slot with its native pixel-art silhouette (or clean #8B8B8B blank when occupied)
        for (Object obj : containerSlots) {
            if (obj instanceof SlotEnigmaticExtraBauble) {
                SlotEnigmaticExtraBauble seb = (SlotEnigmaticExtraBauble) obj;
                if (seb.xDisplayPosition > 0 && seb.yDisplayPosition > 0) {
                    int uvX = seb.getHasStack() ? 0 : slotIconUvX(seb.baubleSlot);
                    gui.drawTexturedModalRect(guiLeft + seb.xDisplayPosition - 1, guiTop + seb.yDisplayPosition - 1, uvX, 56, 18, 18);
                }
            }
        }
    }

    public static void onSync(boolean cursed, boolean redeemed, int permille, int cd, int maxCd,
                              boolean armorVis, boolean shieldOn, boolean extraRing, boolean voidScroll,
                              boolean forbidden, int lostSouls, int[] bagIds) {
        clientCursed = cursed;
        clientRedeemed = redeemed;
        clientWorthyPermille = permille;
        clientSpellCd = cd;
        clientSpellMaxCd = Math.max(1, maxCd);
        clientArmorVisible = armorVis;
        clientShieldActive = shieldOn;
        clientExtraRingUnlocked = extraRing;
        clientVoidTomeScrollUnlocked = voidScroll;
        clientForbiddenFruit = forbidden;
        if (bagIds != null) {
            System.arraycopy(bagIds, 0, clientBagBookIds, 0, Math.min(9, bagIds.length));
        }
    }

    public static void onToast(String msg) {
        toastText = msg;
        toastTicks = 90;
    }

    public static ResourceLocation resolveEtheriumArmorTexture(int slot) {
        if (!clientArmorVisible) {
            return UNSEEN_ARMOR_TEX;
        }
        return (slot == 2) ? ETHERIUM_LAYER_2_TEX : ETHERIUM_LAYER_1_TEX;
    }

    public static void renderHud(GuiIngame gui, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null || mc.gameSettings.gui_mode > 0) return;
        FontRenderer fr = mc.fontRenderer;
        if (fr == null) return;
        ScaledResolution sr = new ScaledResolution(mc.gameSettings, mc.displayWidth, mc.displayHeight);
        int sw = sr.getScaledWidth();
        int sh = sr.getScaledHeight();

        int y = 6;
        if (clientCursed) {
            String badge = "§5✦ 七咒 " + (clientWorthyPermille / 10) + "." + (clientWorthyPermille % 10) + "%";
            fr.drawStringWithShadow(badge, 6, y, 0xFFFFFF);
            y += 10;
        } else if (clientRedeemed) {
            fr.drawStringWithShadow("§e✦ 救赎圣护", 6, y, 0xFFFFFF);
            y += 10;
        }
        if (clientShieldActive) {
            fr.drawStringWithShadow("§b◈ 以太谐振盾", 6, y, 0xFFFFFF);
            y += 10;
        }
        if (clientSpellCd > 0) {
            int sec = (clientSpellCd + 19) / 20;
            fr.drawStringWithShadow("§d◆ 术石冷却: " + sec + "s", 6, y, 0xFFFFFF);
        }

        if (toastText != null && toastTicks > 0) {
            int tw = fr.getStringWidth(toastText);
            fr.drawStringWithShadow(toastText, (sw - tw) / 2, sh - 64, 0xFFFFFF);
        }
    }
}
