package net.aniby.hybrid.backpack.mixin;

import lombok.extern.slf4j.Slf4j;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.AbstractInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.recipebook.RecipeBookProvider;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Slf4j
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractInventoryScreen<PlayerScreenHandler> implements RecipeBookProvider {
    @Shadow
    public abstract RecipeBookWidget getRecipeBookWidget();

    @Unique
    private HoverButtonWidget hoverButtonWidget;

    private InventoryScreenMixin(PlayerScreenHandler screenHandler, PlayerInventory playerInventory, Text text) {
        super(screenHandler, playerInventory, text);
    }

    @Inject(
            at = {@At("RETURN")},
            method = {"init"}
    )
    private void init(CallbackInfo ci) {
        this.hoverButtonWidget = new HoverButtonWidget(new Identifier(
                CosmeticMod.MOD_ID,
                "textures/gui/wardrobe_button.png"
        ), this.x + 126, this.y + 61, 19, 18) {
            @Override
            public void onClick(double mouseX, double mouseY) {
                MinecraftClient.getInstance().setScreen(new Wardrobe(new WardrobeGui()));
            }
        };
        this.addDrawableChild(this.hoverButtonWidget);
    }

    @Inject(at = @At("HEAD"), method = "method_19891(Lnet/minecraft/client/gui/widget/ButtonWidget;)V")
    private void onAddDrawableChild(ButtonWidget button, CallbackInfo ci) {
        boolean isRecipeBookButton = button.getX() == this.x + 104;
        if (isRecipeBookButton) {
            boolean isRecipeBookOpen = this.getRecipeBookWidget().isOpen();

            int offset = isRecipeBookOpen ? -77 : 77;
            this.hoverButtonWidget.setX(this.x + 126 + offset);
        }
    }
}
