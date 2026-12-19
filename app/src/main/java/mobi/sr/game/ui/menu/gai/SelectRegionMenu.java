package mobi.sr.game.ui.menu.gai;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.CarNumberWidgetBase;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CarouselList;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.ScaleContainer;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.logic.police.Police;

/* JADX INFO: loaded from: classes3.dex */
public class SelectRegionMenu extends MenuBase {
    private Image background;
    private final RegionItem.RegionItemListener itemListener;
    private CarouselList listRegions;
    private SelectRegionMenuListener listener;
    private AdaptiveLabel title;

    public interface SelectRegionMenuListener extends MenuBase.MenuBaseListener {
        void regionSelected(int i);
    }

    public SelectRegionMenu(GameStage stage) {
        super(stage, false);
        this.itemListener = new RegionItem.RegionItemListener() { // from class: mobi.sr.game.ui.menu.gai.SelectRegionMenu.1
            @Override // mobi.sr.game.ui.menu.gai.SelectRegionMenu.RegionItem.RegionItemListener
            public void clicked(RegionItem sender) {
                if (SelectRegionMenu.this.listener != null) {
                    SelectRegionMenu.this.listener.regionSelected(sender.getRegion());
                }
            }
        };
        DistanceFieldFont font = SRGame.getInstance().getFontNeuropol();
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        TextureAtlas atlasGai = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Gai.pack");
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setRegion(atlasGai.findRegion("registration_menu_bg"));
        addActor(this.background);
        this.background.toBack();
        this.listRegions = new CarouselList();
        this.listRegions.setPadding(24.0f);
        addActorAfter(this.background, this.listRegions);
        AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTitle.font = font;
        styleTitle.fontSize = 24.0f;
        styleTitle.fontColor = Color.WHITE;
        styleTitle.background = new NinePatchDrawable(atlas.createPatch("menu_title_bg"));
        this.title = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_SELECT_REGION_MENU_TITLE", new Object[0]), styleTitle);
        this.title.setAlignment(1);
        addActorAfter(this.background, this.title);
        setRegions(Police.getRegions());
        addListeners();
    }

    private void addListeners() {
    }

    private void setRegions(int[] regions) {
        for (int region : regions) {
            RegionItem widget = RegionItem.newInstance(region);
            widget.setListener(this.itemListener);
            this.listRegions.addWidget(widget);
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        this.listRegions.setTouchable(Touchable.enabled);
        this.listRegions.setVisible(true);
        float width = getWidth();
        float height = getHeight();
        this.background.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.title.setSize(width * 0.5f, 150.0f);
        this.title.setPosition((width - this.title.getWidth()) * 0.5f, height);
        this.listRegions.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.listRegions.setSize(width, height - 150.0f);
        this.background.addAction(transparent000Action());
        this.listRegions.addAction(transparent000Action());
        this.title.addAction(moveToAction((width - this.title.getWidth()) * 0.5f, height - 150.0f));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.background.addAction(transparent100Action());
        this.listRegions.addAction(transparent100Action());
        this.title.addAction(moveToAction((width - this.title.getWidth()) * 0.5f, height));
    }

    public void setListener(SelectRegionMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public AdaptiveLabel getTitle() {
        return this.title;
    }

    public CarouselList getListRegions() {
        return this.listRegions;
    }

    public static class RegionItem extends ScaleContainer<RegionItem.RegionWidget> {
        private RegionItemListener listener;
        private Sound soundClick;

        public interface RegionItemListener {
            void clicked(RegionItem regionItem);
        }

        public RegionItem(int code) {
            super(new RegionWidget(code));
            this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
            addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.gai.SelectRegionMenu.RegionItem.1
                @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
                public void clicked(InputEvent event, float x, float y) {
                    super.clicked(event, x, y);
                    if (RegionItem.this.soundClick != null) {
                        RegionItem.this.soundClick.play();
                    }
                    if (RegionItem.this.listener != null) {
                        RegionItem.this.listener.clicked(RegionItem.this);
                    }
                }
            });
        }

        public static RegionItem newInstance(int code) {
            return new RegionItem(code);
        }

        @Override // mobi.sr.game.ui.base.ScaleContainer, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return super.getPrefWidth() * 2.0f;
        }

        @Override // mobi.sr.game.ui.base.ScaleContainer, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return super.getPrefHeight() * 2.0f;
        }

        public int getRegion() {
            return getWidget().getRegion();
        }

        public void setListener(RegionItemListener listener) {
            this.listener = listener;
        }

        public static class RegionWidget extends CarNumberWidgetBase {
            private AdaptiveLabel name;
            private final int region;

            public RegionWidget(int region) {
                DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
                this.region = region;
                AdaptiveLabel.AdaptiveLabelStyle styleName = new AdaptiveLabel.AdaptiveLabelStyle();
                styleName.font = font;
                styleName.fontSize = 24.0f;
                styleName.fontColor = Color.BLACK;
                this.name = AdaptiveLabel.newInstance(styleName);
                this.name.setAlignment(1);
                this.name.setWrap(true);
                this.name.setText(SRGame.getInstance().getRusRegionName(region));
                super.region.setFormatText("%02d", Integer.valueOf(region));
                this.tableNumber.add(this.name).grow();
            }

            public static RegionWidget newInstance(int region) {
                return new RegionWidget(region);
            }

            public int getRegion() {
                return this.region;
            }
        }
    }
}
