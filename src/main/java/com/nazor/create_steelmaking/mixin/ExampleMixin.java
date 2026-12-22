package com.nazor.create_steelmaking.mixin;

import com.nazor.create_steelmaking.CreateSteelmakingInit;

import net.minecraft.client.gui.screens.TitleScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class ExampleMixin {

    @Inject(method = "init", at = @At("HEAD"))
    void init(CallbackInfo ci) {
        CreateSteelmakingInit.LOGGER.info("Stonecutter example mixin init in %s".formatted(CreateSteelmakingInit.PLATFORM.getModLoader()));
    }

}
