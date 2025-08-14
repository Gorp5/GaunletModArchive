package com.gorp.mg.blocks.spellTable;
import com.gorp.mg.init.ModularGauntlets;
import com.gorp.mg.spells.Action;
import com.gorp.mg.spells.Behavior;
import com.gorp.mg.spells.Payload;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.gui.widget.button.ImageButton;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

public class SpellTableScreen extends ContainerScreen<SpellTableContianer> {

    private SpellTableTile entity;

    private ResourceLocation BACKGROUND_TEXTURE = new ResourceLocation(ModularGauntlets.MOD_ID, "textures/gui/spell_table_gui.png");
    public SpellTableScreen(SpellTableContianer screenContainer, PlayerInventory inv, ITextComponent titleIn) {
        super(screenContainer, inv, titleIn);
        entity = screenContainer.tileEntity;
        this.guiLeft = 0;
        this.guiTop = 0;
        this.xSize = 175;
        this.ySize = 199;
    }

    @Override
    protected void init() {
        super.init();
        makeButtons();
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
        this.font.drawString("Payloads", 31, 7, 4210752);
        this.font.drawString("Actions", 128, 7, 4210752);
        this.font.drawString("Behaviors", 128, 58, 4210752);

    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        RenderSystem.color4f(1.0f, 1.0f, 1.0f, 1.0f);
        this.minecraft.getTextureManager().bindTexture(BACKGROUND_TEXTURE);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        this.blit(x, y, 0, 0, this.xSize, this.ySize);
    }

    
    private void makeButtons() {

        // Payloads
        this.addButton(new ImageButton(17 + (this.width - this.xSize) / 2, 21 + (this.height - this.ySize) / 2, 10, 10, 0, 0, 10,
                new ResourceLocation(ModularGauntlets.MOD_ID, "textures/gui/pearls.png"), 240, 20, (button) -> { entity.addPayload(Payload.FIRE); }));
        this.addButton(new ImageButton(30 + (this.width - this.xSize) / 2, 21 + (this.height - this.ySize) / 2, 10, 10, 10, 0, 10,
                new ResourceLocation(ModularGauntlets.MOD_ID, "textures/gui/pearls.png"), 240, 20, (button) -> { entity.addPayload(Payload.ICE); }));

        // Actions
        this.addButton(new ImageButton(114 + (this.width - this.xSize) / 2, 17 + (this.height - this.ySize) / 2, 10, 10, 0, 0, 10,
                new ResourceLocation(ModularGauntlets.MOD_ID, "textures/gui/pearls.png"), 240, 20, (button) -> { entity.addAction(Action.INSTR_SPAWN_PROJECTILE); }));
        //ImageButton aSpawnProj = new ImageButton(30, 21, 10, 10, 11, 0, 10,
        // new ResourceLocation(ModularGauntlets.MOD_ID, "textures/gui/pearls.png"),(button) -> { tileEntity.setPayload(Payload.ICE); });

        // Behaviors
        this.addButton(new ImageButton(114 + (this.width - this.xSize) / 2, 67 + (this.height - this.ySize) / 2, 10, 10, 0, 0, 10,
                new ResourceLocation(ModularGauntlets.MOD_ID, "textures/gui/pearls.png"), 240, 20, (button) -> { entity.addBehavior(Behavior.EXPLODE); }));
        this.addButton(new ImageButton(126 + (this.width - this.xSize) / 2, 67 + (this.height - this.ySize) / 2, 10, 10, 10, 0, 10,
                new ResourceLocation(ModularGauntlets.MOD_ID, "textures/gui/pearls.png"), 240, 20, (button) -> { entity.addBehavior(Behavior.TIMED); }));

        // Clear Button
        this.addButton(new ImageButton(81 + (this.width - this.xSize) / 2, 13 + (this.height - this.ySize) / 2, 10, 10, 10, 0, 10,
                new ResourceLocation(ModularGauntlets.MOD_ID, "textures/gui/pearls.png"), 240, 20, (button) -> { entity.clearSpell(); }));
    }
}
