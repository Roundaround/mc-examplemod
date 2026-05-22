package com.example.examplemod.client;

import me.roundaround.trove.client.gui.screen.ConfigScreen;
import me.roundaround.trove.client.gui.screen.PositionEditScreen;
import me.roundaround.trove.client.gui.widget.config.SubScreenControl;
import me.roundaround.trove.client.gui.widget.drawable.LabelWidget;
import me.roundaround.trove.config.option.PositionConfigOption;
import me.roundaround.trove.config.value.Position;
import net.minecraft.network.chat.Component;

// Mock PositionEditScreen so examplemod's hudOffset has somewhere to land
// when ConfigListWidget asks ControlRegistry for a factory. The abstract
// base supplies the directional movers, back/reset buttons, and help text;
// a consumer only needs to provide a title and the factory wired into
// ControlRegistry.
public final class HudOffsetEditScreen extends PositionEditScreen {
    private LabelWidget valueLabel;

    private HudOffsetEditScreen(ConfigScreen parent, PositionConfigOption option) {
        super(Component.translatable("examplemod.hud.offset.title"), parent, option);
    }

    public static SubScreenControl.SubScreenFactory<Position, PositionConfigOption> factory() {
        return HudOffsetEditScreen::new;
    }

    @Override
    protected void initElements() {
        super.initElements();

        // Demo-only: dump the live pending value at screen center so it's
        // visible when nudging the position. Spans the whole root so the
        // text-centering alignment lands it dead-center.
        this.valueLabel = LabelWidget.builder(this.font, Component.literal(this.getValue().toString()))
                .alignTextCenterX()
                .alignTextCenterY()
                .hideBackground()
                .showShadow()
                .build();

        this.nonPositioningRoot.add(
                this.valueLabel,
                (parent, self) -> self.setRectangle(
                        parent.getWidth(), parent.getHeight(), parent.getX(), parent.getY()
                )
        );

        this.subscriptions.add(this.getOption().pendingValue.subscribe(
                (Position value) -> this.valueLabel.setText(Component.literal(value.toString()))
        ));
    }
}
