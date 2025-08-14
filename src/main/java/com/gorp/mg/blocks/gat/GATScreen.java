package com.gorp.mg.blocks.gat;

import com.gorp.mg.init.ModularGauntlets;
import com.gorp.mg.spells.Payload;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.widget.button.ImageButton;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

public class GATScreen extends ContainerScreen<GATContainer> {

    private com.gorp.mg.blocks.gat.GATTile entity;
    private boolean isNormal = true;

    private static ResourceLocation BACKGROUND_TEXTURE = new ResourceLocation(ModularGauntlets.MOD_ID, "textures/gui/gat_gui.png");
    public GATScreen(GATContainer screenContainer, PlayerInventory inv, ITextComponent titleIn) {
        super(screenContainer, inv, titleIn);
        entity = screenContainer.tileEntity;
        this.guiLeft = 0;
        this.guiTop = 0;
        this.xSize = 176;
        this.ySize = 165;
    }

    @Override
    public void init(Minecraft p_init_1_, int p_init_2_, int p_init_3_) {
        super.init(p_init_1_, p_init_2_, p_init_3_);
        this.addButton(new Button(83 + (this.width - this.xSize) / 2, 36 + (this.height - this.ySize) / 2, 10, 10, "",  (button) -> {this.change();}));
    }

    private void change() {
        if(isNormal) {
            container.changeToSpells();
            changeToSpells();
            isNormal = false;
        }
        else {
            container.changeToGauntlet();
            changeToGauntlet();
            isNormal = true;
        }
    }

    public static void changeToSpells() {
        BACKGROUND_TEXTURE = new ResourceLocation(ModularGauntlets.MOD_ID, "textures/gui/gat_gui2.png");
    }

    public static void changeToGauntlet() {
        BACKGROUND_TEXTURE = new ResourceLocation(ModularGauntlets.MOD_ID, "textures/gui/gat_gui.png");
    }

    @Override
    public void render(final int mouseX, final int mouseY, final float partialTicks) {
        this.renderBackground();
        super.render(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        super.drawGuiContainerForegroundLayer(mouseX, mouseY);
        this.font.drawString(this.title.getFormattedText(), 53.0f, 4.0f, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        RenderSystem.color4f(1.0f, 1.0f, 1.0f, 1.0f);
        this.minecraft.getTextureManager().bindTexture(BACKGROUND_TEXTURE);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        this.blit(x, y, 0, 0, this.xSize, this.ySize);
    }
}
