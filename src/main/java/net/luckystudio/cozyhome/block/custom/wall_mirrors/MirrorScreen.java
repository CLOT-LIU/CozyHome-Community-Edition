package net.luckystudio.cozyhome.block.custom.wall_mirrors;

import com.mojang.blaze3d.systems.RenderSystem;
import net.luckystudio.cozyhome.CozyHomeMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** 镜子界面：中央渲染玩家形象，ESC 关闭（对应 jar 版 MirrorGUIScreen）。 */
public class MirrorScreen extends AbstractContainerScreen<MirrorMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/screens/mirror_gui.png");

    public MirrorScreen(MirrorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 0;
        this.imageHeight = 0;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTicks);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
        if (this.minecraft != null && this.minecraft.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsAngle(guiGraphics,
                    this.leftPos, this.topPos + 68, 80, 80, 80,
                    (float) Math.atan((this.leftPos - mouseX) / 40.0F),
                    (float) Math.atan((this.topPos + 19 - mouseY) / 40.0F),
                    partialTicks, this.minecraft.player);
        }
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
        RenderSystem.disableBlend();
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.closeContainer();
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
