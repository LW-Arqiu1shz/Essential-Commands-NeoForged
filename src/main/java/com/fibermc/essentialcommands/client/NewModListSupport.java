package com.fibermc.essentialcommands.client;

import net.minecraft.network.chat.Component;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.modlist.DefaultModDisplayInfo;
import net.neoforged.neoforge.client.gui.modlist.ModDisplayInfo;

/**
 * 新版模组列表（NeoForge 26.1.2.130+ 的 {@code client.gui.modlist}）里的双语名称。
 *
 * <p>只有 {@link #available()} 为 true 时才能调用 {@link #register}：本类引用了老版本 NeoForge 里没有的类，
 * 在老版本上一旦加载就会 NoClassDefFoundError。{@link #available()} 只查类名，不加载这些类。</p>
 *
 * <p>名称沿用旧列表的 {@code fml.menu.mods.info.displayname.<modid>}；简介新列表本来就会依次查
 * {@code neoforge.screen.mods.info.description.<modid>} 和 {@code fml.menu.mods.info.description.<modid>}。</p>
 */
public final class NewModListSupport {
    private static final String MOD_DISPLAY_INFO = "net.neoforged.neoforge.client.gui.modlist.ModDisplayInfo";

    private NewModListSupport() {}

    public static boolean available() {
        return NewModListSupport.class.getClassLoader()
            .getResource(MOD_DISPLAY_INFO.replace('.', '/') + ".class") != null;
    }

    public static void register(ModContainer modContainer) {
        modContainer.registerExtensionPoint(ModDisplayInfo.class, new DefaultModDisplayInfo(modContainer) {
            @Override
            public Component displayName() {
                return Component.translatableWithFallback(ModListNames.NAME_KEY,
                    modContainer.getModInfo().getDisplayName());
            }
        });
    }
}
