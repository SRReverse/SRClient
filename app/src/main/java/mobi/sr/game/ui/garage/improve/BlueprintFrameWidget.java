package mobi.sr.game.ui.garage.improve;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.facebook.appevents.AppEventsConstants;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.BlueprintWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.logic.items.wrappers.Blueprint;

/* JADX INFO: loaded from: classes3.dex */
public class BlueprintFrameWidget extends BackgroundTable {
    private BlueprintWidget blueprintWidget;
    private AdaptiveLabel labelBlueprints;
    private AdaptiveLabel labelCount;
    private AdaptiveLabel labelSlash;
    private AdaptiveLabel labelTotalCount;
    private BlueprintFrameWidgetListener listener;
    private Sound soundClick;
    private AdaptiveLabel.AdaptiveLabelStyle styleCount;
    private AdaptiveLabel.AdaptiveLabelStyle styleCountRed;
    private Table table;

    public interface BlueprintFrameWidgetListener {
        void blueprintsClicked();
    }

    private BlueprintFrameWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        setPatch(atlasCommon.createPatch("frame_blue_bg"));
        this.blueprintWidget = BlueprintWidget.newInstance();
        AdaptiveLabel.AdaptiveLabelStyle styleBlueprint = new AdaptiveLabel.AdaptiveLabelStyle();
        styleBlueprint.font = fontTahoma;
        styleBlueprint.fontColor = Color.WHITE;
        styleBlueprint.fontSize = 32.0f;
        this.labelBlueprints = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_BLUEPRINT_FRAME_WIDGET_BLUEPRINTS", new Object[0]), styleBlueprint);
        this.styleCount = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleCount.font = fontTahoma;
        this.styleCount.fontColor = new Color(-19499009);
        this.styleCount.fontSize = 64.0f;
        this.styleCountRed = new AdaptiveLabel.AdaptiveLabelStyle(this.styleCount);
        this.styleCountRed.fontColor = new Color(-33554177);
        this.labelCount = AdaptiveLabel.newInstance(AppEventsConstants.EVENT_PARAM_VALUE_NO, this.styleCount);
        this.labelSlash = AdaptiveLabel.newInstance("/", this.styleCount);
        this.labelTotalCount = AdaptiveLabel.newInstance(AppEventsConstants.EVENT_PARAM_VALUE_NO, this.styleCount);
        this.table = new Table();
        this.table.add(this.labelCount);
        this.table.add(this.labelSlash);
        this.table.add(this.labelTotalCount);
        setPrefWidth(288.0f);
        setPrefHeight(426.0f);
        pack();
        setBlueprint(null);
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        addListeners();
    }

    private void addListeners() {
        this.blueprintWidget.addListener(new ClickListener() { // from class: mobi.sr.game.ui.garage.improve.BlueprintFrameWidget.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (BlueprintFrameWidget.this.soundClick != null) {
                    BlueprintFrameWidget.this.soundClick.play();
                }
                if (BlueprintFrameWidget.this.listener != null) {
                    BlueprintFrameWidget.this.listener.blueprintsClicked();
                }
            }
        });
    }

    public static BlueprintFrameWidget newInstance() {
        BlueprintFrameWidget instance = new BlueprintFrameWidget();
        return instance;
    }

    public void setBlueprint(Blueprint blueprint) {
        Table root = getRoot();
        root.clear();
        if (blueprint != null) {
            this.blueprintWidget.setBlueprint(blueprint);
            int count = blueprint.getCount();
            int totalCount = blueprint.getTotalCount();
            this.labelCount.setValue(count);
            this.labelTotalCount.setValue(totalCount);
            if (count < totalCount) {
                this.labelCount.setStyle(this.styleCountRed);
            } else {
                this.labelCount.setStyle(this.styleCount);
            }
            root.add(this.blueprintWidget).padBottom(8.0f).row();
            root.add(this.labelBlueprints).padBottom(4.0f).row();
            root.add(this.table).row();
            return;
        }
        this.blueprintWidget.setBlueprint(null);
    }

    public Blueprint getBlueprint() {
        return this.blueprintWidget.getBlueprint();
    }

    public void setListener(BlueprintFrameWidgetListener listener) {
        this.listener = listener;
    }
}
