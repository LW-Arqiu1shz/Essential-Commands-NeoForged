package com.fibermc.essentialcommands.client;

import com.fibermc.essentialcommands.EssentialCommands;

import net.minecraft.network.chat.Component;

import net.neoforged.fml.ModList;

/**
 * 新版模组列表（NeoForge 26.1.2.130+ / 26.3）的搜索只拿 {@code displayName()} 做包含匹配；本模组名称被翻译后，
 * 中文界面下搜英文原名就搜不到了。ModListSearchMixin 在搜索过滤处调用这里，
 * 把匹配用的文本换成"翻译名 + 原名"，显示的名称不变。
 */
public final class ModListSearch {
    private ModListSearch() {}

    public static Component searchName(String modId, Component shown) {
        if (!EssentialCommands.MOD_ID.equals(modId)) {
            return shown;
        }
        String original = ModList.get().getModContainerById(modId)
            .map(container -> container.getModInfo().getDisplayName())
            .orElse("");
        String translated = shown.getString();
        return original.isEmpty() || translated.equals(original)
            ? shown : Component.literal(translated + " " + original);
    }
}
