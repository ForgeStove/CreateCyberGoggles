package io.github.forgestove.create_cyber_goggles.mixin.misc.schematic;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.simibubi.create.content.schematics.table.SchematicTableMenu;
import com.simibubi.create.content.schematics.table.SchematicTableScreen;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.gui.widget.Label;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import com.simibubi.create.foundation.gui.widget.SelectionScrollInput;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicExportButton;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicExportController;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicFolderSelector;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicFolderUtil;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicImageUtil;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicLang;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicPreviewAccess;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicPreviewPanel;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicTablePreviewController;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
@Mixin(SchematicTableScreen.class)
public abstract class SchematicTableScreenMixin extends AbstractSimiContainerScreen<SchematicTableMenu> implements SchematicPreviewAccess {
	@Shadow protected AllGuiTextures background;
	@Shadow private ScrollInput schematicsArea;
	@Shadow private IconButton folderButton;
	@Shadow private IconButton refreshButton;
	@Shadow private Label schematicsLabel;
	@Shadow private List<Rect2i> extraAreas;
	@Shadow
	@Final
	private Component availableSchematicsTitle;
	@Unique private SchematicFolderSelector ccg$folderSelector;
	@Unique private SchematicTablePreviewController ccg$previewController;
	@Unique private SchematicExportController ccg$exportController;
	protected SchematicTableScreenMixin(SchematicTableMenu container, Inventory inv, Component title) {
		super(container, inv, title);
	}
	@Inject(method = "init", at = @At("RETURN"))
	private void initExtras(CallbackInfo ci) {
		if (CCGClient.config.schematic.recursiveSchematicScan) {
			ccg$folderSelector = new SchematicFolderSelector(
				leftPos,
				topPos + 2,
				folderButton.getX(),
				folderButton.getY(),
				this::addRenderableWidget,
				this::ccg$rebuildSchematicList,
				this::ccg$setSchematicInputVisible
			);
			refreshButton.withCallback(ccg$folderSelector::refresh);
		}
		ccg$previewController = new SchematicTablePreviewController(this::ccg$selectedSchematicIndex);
		ccg$previewController.updateArea(leftPos, topPos, background.getWidth(), extraAreas);
		ccg$exportController = new SchematicExportController(
			leftPos + 206,
			topPos + 1,
			this::ccg$selectedSchematicIndex,
			ccg$previewController.panel()
		);
		addRenderableWidget(ccg$exportController.button());
	}
	@Unique
	private void ccg$rebuildSchematicList() {
		if (!CCGClient.config.schematic.recursiveSchematicScan) return;
		List<Component> displaySchematics = SchematicImageUtil.refreshSchematicNames();
		if (schematicsArea != null) removeWidget(schematicsArea);
		if (!displaySchematics.isEmpty()) {
			schematicsArea = new SelectionScrollInput(leftPos + 45, topPos + 21, 139, 18).forOptions(displaySchematics)
				.titled(availableSchematicsTitle.plainCopy())
				.writingTo(schematicsLabel);
			schematicsArea.onChanged();
			addRenderableWidget(schematicsArea);
		} else {
			schematicsArea = null;
			schematicsLabel.text = CommonComponents.EMPTY;
		}
		if (ccg$folderSelector != null) ccg$folderSelector.reassertVisibility();
	}
	@Unique
	private void ccg$setSchematicInputVisible(boolean visible) {
		if (schematicsArea != null) {
			schematicsArea.visible = visible;
			schematicsArea.active = visible;
		}
		if (schematicsLabel != null) schematicsLabel.visible = visible;
	}
	@Override
	public SchematicPreviewPanel ccg$getPreviewPanel() {
		return ccg$previewController == null ? null : ccg$previewController.panel();
	}
	@Unique
	private int ccg$selectedSchematicIndex() {
		return schematicsArea == null ? -1 : schematicsArea.getState();
	}
	@Inject(method = "renderBg", at = @At("TAIL"))
	private void renderPreviewPanel(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
		if (ccg$previewController == null) return;
		ccg$previewController.updateArea(leftPos, topPos, background.getWidth(), extraAreas);
		ccg$previewController.render(graphics, mouseX, mouseY);
	}
	@Inject(method = "getExtraAreas", at = @At("RETURN"), cancellable = true)
	private void includePreviewAreas(CallbackInfoReturnable<List<Rect2i>> cir) {
		var areas = new ArrayList<>(cir.getReturnValue());
		if (ccg$previewController != null) {
			Rect2i area = ccg$previewController.area();
			if (area != null) areas.add(area);
		}
		if (ccg$exportController != null) {
			SchematicExportButton button = ccg$exportController.button();
			areas.add(new Rect2i(button.getX(), button.getY(), button.getWidth(), button.getHeight()));
		}
		cir.setReturnValue(List.copyOf(areas));
	}
	@ModifyExpressionValue(
		method = "containerTick", at = @At(
		value = "FIELD",
		target = "Lcom/simibubi/create/content/schematics/table/SchematicTableBlockEntity;uploadingSchematic:Ljava/lang/String;",
		opcode = Opcodes.GETFIELD
	)
	)
	private String ccg$decodeUploadingName(String uploadingSchematic) {
		return uploadingSchematic == null ? null : SchematicFolderUtil.displayUploadName(uploadingSchematic);
	}
	@Inject(method = "containerTick", at = @At("TAIL"))
	private void containerTickTail(CallbackInfo ci) {
		if (ccg$folderSelector != null) ccg$folderSelector.reassertVisibility();
		if (ccg$exportController != null) ccg$exportController.refreshTooltip();
	}
	@Inject(method = "renderBg", at = @At("HEAD"))
	private void truncateSchematicName(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
		if (!CCGClient.config.schematic.truncateSchematicName) return;
		if (schematicsArea == null || schematicsLabel == null || schematicsLabel.text == null) return;
		String originalText = schematicsLabel.text.getString();
		if (originalText.isEmpty()) return;
		String truncated = SchematicLang.truncate(ClientUtil.mc.font, originalText, schematicsArea.getWidth() - 5);
		if (!truncated.equals(originalText)) schematicsLabel.text = Component.literal(truncated);
	}
}
