package org.moddedmite.enigmatic;

import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.Slot;

import java.util.List;

public class ItemEnigmaticAmulet extends ItemEnigmaticBauble {
    private static final String[] COLOR_KEYS = {
            "red", "aqua", "violet", "magenta", "green", "black", "blue"
    };
    private static final String[] COLOR_DESC = {
            "§c赤红之力：近战与远程伤害 +3.0，死亡保留背包物品",
            "§b澄青之风：移动速度 +20% 并提升闪避，死亡保留背包物品",
            "§5紫罗兰之御：常驻抗性提升 I 与跳跃强化，死亡保留背包物品",
            "§d品红之韧：击退抗性与爆炸减伤 +35%，死亡保留背包物品",
            "§a翠绿之息：持续自然生命恢复，死亡保留背包物品",
            "§8玄黑之噬：攻击附带 15% 生命偷取，死亡保留背包物品",
            "§9湛蓝之潮：水下呼吸与水中移速/战力强化，死亡保留背包物品"
    };
    private Icon[] colorIcons;

    public ItemEnigmaticAmulet(int id) {
        super(id, "enigmatic_amulet", 7, CAT_AMULET,
                "灵魂绑定神秘护身符：赋予专属元素祝福并在死亡时守护背包",
                "可由无主护身符自动觉醒，或搭配对应元素晶石定向调谐");
    }

    @Override
    public void registerIcons(IconRegister reg) {
        super.registerIcons(reg);
        this.colorIcons = new Icon[COLOR_KEYS.length];
        for (int i = 0; i < COLOR_KEYS.length; i++) {
            this.colorIcons[i] = reg.registerIcon("enigmaticlegacy:enigmatic_amulet_" + COLOR_KEYS[i]);
        }
    }

    @Override
    public Icon getIconFromSubtype(int meta) {
        if (this.colorIcons != null && meta >= 0 && meta < this.colorIcons.length) {
            return this.colorIcons[meta];
        }
        return super.getIconFromSubtype(meta);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        int meta = stack != null ? (stack.getItemSubtype() % 7) : 0;
        return super.getUnlocalizedName(stack) + "." + meta;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        for (int i = 0; i < 7; i++) {
            list.add(new ItemStack(itemId, 1, i));
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean advanced, Slot slot) {
        EnigmaticTooltipHelper.appendEnigmaticAmuletTooltip(stack, player, info, advanced);
    }
}
