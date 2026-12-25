package com.kartersanamo.enchant;

import com.kartersanamo.core.util.ColorUtil;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class EnchantNBT {

    private static final String KEY = "ks_enchants";

    private EnchantNBT() {
    }

    public static int getLevel(ItemStack item, String id) {
        if (id == null) {
            return 0;
        }
        return getAll(item).getOrDefault(id.toLowerCase(), 0);
    }

    public static Map<String, Integer> getAll(ItemStack item) {
        Map<String, Integer> levels = new LinkedHashMap<>();
        NBTTagCompound tag = tag(item);
        if (tag == null || !tag.hasKey(KEY)) {
            return levels;
        }
        NBTTagCompound enchants = tag.getCompound(KEY);
        for (String id : enchants.c()) {
            int level = enchants.getInt(id);
            if (level > 0) {
                levels.put(id, level);
            }
        }
        return levels;
    }

    public static ItemStack set(ItemStack item, String id, int level) {
        if (isEmpty(item) || id == null || id.isEmpty()) {
            return item;
        }
        net.minecraft.server.v1_8_R3.ItemStack nms = CraftItemStack.asNMSCopy(item);
        NBTTagCompound tag = nms.getTag();
        if (tag == null) {
            tag = new NBTTagCompound();
        }
        NBTTagCompound enchants = tag.hasKey(KEY) ? tag.getCompound(KEY) : new NBTTagCompound();
        enchants.setInt(id.toLowerCase(), level);
        tag.set(KEY, enchants);
        nms.setTag(tag);
        return CraftItemStack.asBukkitCopy(nms);
    }

    public static ItemStack remove(ItemStack item, String id) {
        if (isEmpty(item) || id == null) {
            return item;
        }
        net.minecraft.server.v1_8_R3.ItemStack nms = CraftItemStack.asNMSCopy(item);
        NBTTagCompound tag = nms.getTag();
        if (tag == null || !tag.hasKey(KEY)) {
            return item;
        }
        NBTTagCompound enchants = tag.getCompound(KEY);
        enchants.remove(id.toLowerCase());
        if (enchants.isEmpty()) {
            tag.remove(KEY);
        } else {
            tag.set(KEY, enchants);
        }
        nms.setTag(tag);
        return CraftItemStack.asBukkitCopy(nms);
    }

    public static ItemStack syncLore(ItemStack item, EnchantManager manager) {
        if (isEmpty(item) || manager == null) {
            return item;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        List<String> lore = meta.getLore() == null ? new ArrayList<>() : new ArrayList<>(meta.getLore());
        lore.removeIf(line -> isEnchantLine(line, manager));
        for (Map.Entry<String, Integer> entry : getAll(item).entrySet()) {
            Enchant enchant = manager.get(entry.getKey());
            if (enchant != null) {
                lore.add(ColorUtil.translate(enchant.loreLine(entry.getValue())));
            }
        }
        meta.setLore(lore.isEmpty() ? null : lore);
        item.setItemMeta(meta);
        return item;
    }

    private static boolean isEnchantLine(String line, EnchantManager manager) {
        String stripped = ColorUtil.strip(line);
        if (stripped == null) {
            return false;
        }
        for (Enchant enchant : manager.getAll()) {
            if (stripped.regionMatches(true, 0, enchant.displayName, 0, enchant.displayName.length())
                    && stripped.length() > enchant.displayName.length()
                    && stripped.charAt(enchant.displayName.length()) == ' ') {
                return true;
            }
        }
        return false;
    }

    private static NBTTagCompound tag(ItemStack item) {
        if (isEmpty(item)) {
            return null;
        }
        net.minecraft.server.v1_8_R3.ItemStack nms = CraftItemStack.asNMSCopy(item);
        return nms.hasTag() ? nms.getTag() : null;
    }

    private static boolean isEmpty(ItemStack item) {
        return item == null || item.getType() == Material.AIR;
    }
}
