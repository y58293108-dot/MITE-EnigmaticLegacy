package org.moddedmite.enigmatic;

import net.minecraft.EntityClientPlayerMP;
import net.minecraft.EntityPlayer;
import net.minecraft.NetServerHandler;
import net.minecraft.Packet250CustomPayload;
import net.minecraft.ServerPlayer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;

public final class EnigmaticNet {
    public static final String CHANNEL = "MITE|Enigmatic";

    public static final byte C2S_SPELLSTONE = 1;
    public static final byte C2S_QUICK_KEY = 2;
    public static final byte C2S_JUMP_STATE = 3;

    public static final byte S2C_SYNC = 10;
    public static final byte S2C_TOAST = 11;

    private EnigmaticNet() {}

    public static void sendC2S(EntityClientPlayerMP player, byte action, boolean flag) {
        if (player == null) return;
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream(8);
            DataOutputStream dos = new DataOutputStream(bos);
            dos.writeByte(action);
            dos.writeBoolean(flag);
            player.sendPacket(new Packet250CustomPayload(CHANNEL, bos.toByteArray()));
        } catch (Exception ignored) {
        }
    }

    public static void sendToPlayer(EntityPlayer player, byte[] payload) {
        if (player instanceof ServerPlayer) {
            NetServerHandler handler = ((ServerPlayer) player).playerNetServerHandler;
            if (handler != null) {
                handler.sendPacketToPlayer(new Packet250CustomPayload(CHANNEL, payload));
            }
        }
    }

    public static void sendToast(EntityPlayer player, String msg) {
        if (player == null || msg == null) return;
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream(96);
            DataOutputStream dos = new DataOutputStream(bos);
            dos.writeByte(S2C_TOAST);
            dos.writeUTF(msg);
            sendToPlayer(player, bos.toByteArray());
        } catch (Exception ignored) {
        }
    }

    public static void syncToClient(EntityPlayer player) {
        if (player == null) return;
        try {
            EnigmaticPlayerData d = EnigmaticPlayerData.get(player);
            ByteArrayOutputStream bos = new ByteArrayOutputStream(32);
            DataOutputStream dos = new DataOutputStream(bos);
            dos.writeByte(S2C_SYNC);
            dos.writeBoolean(EnigmaticCore.isCursed(player));
            dos.writeBoolean(EnigmaticCore.isRedeemed(player));
            dos.writeInt(d.getWorthyPermille());
            dos.writeInt(d.spellstoneCooldown);
            dos.writeInt(Math.max(1, d.spellstoneMaxCooldown));
            dos.writeBoolean(d.armorVisible);
            dos.writeBoolean(d.activeShieldTicks > 0);
            dos.writeBoolean(d.unlockedExtraRingSlot);
            dos.writeBoolean(d.unlockedVoidTomeScrollSlot);
            dos.writeBoolean(d.forbiddenFruitEaten);
            dos.writeInt(d.lostSoulCrystals);
            for (int i = 0; i < d.antiqueBagBooks.length; i++) {
                dos.writeShort(d.antiqueBagBooks[i] != null ? d.antiqueBagBooks[i].itemID : 0);
            }
            sendToPlayer(player, bos.toByteArray());
        } catch (Exception ignored) {
        }
    }

    public static void handleServerPayload(ServerPlayer player, Packet250CustomPayload packet) {
        if (player == null || packet == null || !CHANNEL.equals(packet.channel) || packet.data == null) return;
        try {
            DataInputStream dis = new DataInputStream(new ByteArrayInputStream(packet.data));
            byte act = dis.readByte();
            boolean flag = dis.readBoolean();
            if (act == C2S_SPELLSTONE) {
                EnigmaticCore.triggerSpellstoneAbility(player);
            } else if (act == C2S_QUICK_KEY) {
                EnigmaticCore.triggerQuickActionKey(player, flag);
            } else if (act == C2S_JUMP_STATE) {
                EnigmaticPlayerData.get(player).jumpKeyHeldServer = flag;
            }
        } catch (Exception ignored) {
        }
    }

    public static void handleClientPayload(Packet250CustomPayload packet) {
        if (packet == null || !CHANNEL.equals(packet.channel) || packet.data == null) return;
        try {
            DataInputStream dis = new DataInputStream(new ByteArrayInputStream(packet.data));
            byte type = dis.readByte();
            if (type == S2C_SYNC) {
                boolean cursed = dis.readBoolean();
                boolean redeemed = dis.readBoolean();
                int permille = dis.readInt();
                int cd = dis.readInt();
                int maxCd = dis.readInt();
                boolean armorVis = dis.readBoolean();
                boolean shieldOn = dis.readBoolean();
                boolean extraRing = dis.readBoolean();
                boolean voidScroll = dis.readBoolean();
                boolean forbidden = dis.readBoolean();
                int lostSouls = dis.readInt();
                int[] bagIds = new int[9];
                for (int i = 0; i < 9; i++) {
                    bagIds[i] = dis.readShort();
                }
                EnigmaticClient.onSync(cursed, redeemed, permille, cd, maxCd, armorVis, shieldOn, extraRing, voidScroll, forbidden, lostSouls, bagIds);
            } else if (type == S2C_TOAST) {
                EnigmaticClient.onToast(dis.readUTF());
            }
        } catch (Exception ignored) {
        }
    }
}
