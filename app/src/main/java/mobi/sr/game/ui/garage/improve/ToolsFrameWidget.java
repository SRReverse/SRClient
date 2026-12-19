package mobi.sr.game.ui.garage.improve;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.ToolsWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.items.wrappers.Tools;

/* JADX INFO: loaded from: classes3.dex */
public class ToolsFrameWidget extends BackgroundTable {
    private SRTextButton buttonAdd;
    private AdaptiveLabel labelAddInfo;
    private AdaptiveLabel labelChance;
    private AdaptiveLabel labelChanceValue;
    private ToolsFrameWidgetListener listener;
    private Sound soundClick;
    private Table tableChance;
    private Tools tools;
    private ToolsWidget toolsWidget;

    public interface ToolsFrameWidgetListener {
        void addClicked();

        void toolsClicked();
    }

    private ToolsFrameWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        setPatch(atlasCommon.createPatch("frame_blue_bg"));
        setPrefWidth(288.0f);
        setPrefHeight(426.0f);
        this.buttonAdd = SRTextButton.newAddButton(SRGame.getInstance().getString("L_TOOLS_FRAME_WIDGET_TOOLS", new Object[0]));
        AdaptiveLabel.AdaptiveLabelStyle styleAddInfo = new AdaptiveLabel.AdaptiveLabelStyle();
        styleAddInfo.font = fontTahoma;
        styleAddInfo.fontColor = Color.WHITE;
        styleAddInfo.fontSize = 32.0f;
        this.labelAddInfo = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOOLS_FRAME_WIDGET_INFO", new Object[0]), styleAddInfo);
        this.labelAddInfo.setAlignment(1);
        this.labelAddInfo.setWrap(true);
        this.toolsWidget = ToolsWidget.newInstance();
        this.tableChance = new Table();
        AdaptiveLabel.AdaptiveLabelStyle styleLabel = new AdaptiveLabel.AdaptiveLabelStyle();
        styleLabel.font = fontTahoma;
        styleLabel.fontColor = Color.WHITE;
        styleLabel.fontSize = 32.0f;
        this.labelChance = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOOLS_FRAME_WIDGET_SUCCESS", new Object[0]), styleLabel);
        AdaptiveLabel.AdaptiveLabelStyle styleChanceValue = new AdaptiveLabel.AdaptiveLabelStyle();
        styleChanceValue.font = fontTahoma;
        styleChanceValue.fontColor = new Color(-19499009);
        styleChanceValue.fontSize = 64.0f;
        this.labelChanceValue = AdaptiveLabel.newInstance(styleChanceValue);
        this.tableChance.add(this.labelChanceValue).row();
        this.tableChance.add(this.labelChance).padBottom(12.0f).row();
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        pack();
        addListeners();
    }

    private void addListeners() {
        this.buttonAdd.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.improve.ToolsFrameWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && ToolsFrameWidget.this.listener != null) {
                    ToolsFrameWidget.this.listener.addClicked();
                }
            }
        });
        this.toolsWidget.addListener(new ClickListener() { // from class: mobi.sr.game.ui.garage.improve.ToolsFrameWidget.2
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (ToolsFrameWidget.this.soundClick != null) {
                    ToolsFrameWidget.this.soundClick.play();
                }
                if (ToolsFrameWidget.this.listener != null) {
                    ToolsFrameWidget.this.listener.toolsClicked();
                }
            }
        });
    }

    public static ToolsFrameWidget newInstance() {
        ToolsFrameWidget instance = new ToolsFrameWidget();
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        Tools tools = this.tools;
        Table root = getRoot();
        root.clear();
        if (tools == null) {
            root.add(this.buttonAdd).padBottom(24.0f).row();
            root.add(this.labelAddInfo).growX();
        } else {
            this.toolsWidget.setTools(tools);
            this.labelChanceValue.setFormatText("+%.0f%%", Float.valueOf(tools.getBonus() * 100.0f));
            root.add(this.toolsWidget).padBottom(24.0f).row();
            root.add(this.tableChance);
        }
    }

    public Tools getTools() {
        return this.tools;
    }

    public void setTools(Tools tools) {
        this.tools = tools;
        updateWidget();
    }

    public void setListener(ToolsFrameWidgetListener listener) {
        this.listener = listener;
    }
}
