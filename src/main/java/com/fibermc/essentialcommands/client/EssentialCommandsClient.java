package com.fibermc.essentialcommands.client;

import com.fibermc.essentialcommands.EssentialCommands;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * 客户端入口（专用服务端不会加载此类）。NeoForge 26.1.2.130 起用新版模组列表，旧列表的 Mixin 管不到，
 * 名称要靠 {@link NewModListSupport} 注册 {@code ModDisplayInfo}；老的 26.1.2 NeoForge 没有这个类，只在类存在时才注册。
 */
@Mod(value = EssentialCommands.MOD_ID, dist = Dist.CLIENT)
public final class EssentialCommandsClient {
    public EssentialCommandsClient(ModContainer modContainer) {
        if (NewModListSupport.available()) {
            NewModListSupport.register(modContainer);
        }
    }
}
