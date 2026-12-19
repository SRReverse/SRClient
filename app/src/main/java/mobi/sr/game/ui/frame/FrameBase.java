package mobi.sr.game.ui.frame;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.ScaleContainer;

/* JADX INFO: loaded from: classes3.dex */
public class FrameBase extends Container {
    private FrameClickListener clickListener;
    private Container container;
    private Image imageBg;
    private Image imageClose;
    private Image imageOpen;
    private Image imageSlotIcon;
    private Image imageSlotIconBg;
    private Image imageStroke;
    private boolean isClickable;
    private boolean isEditable;
    private boolean isOpened;
    private boolean isVisibleSlotIcon;
    private Sound soundClick;
    private TextureRegion strokeActive;
    private TextureRegion strokeNormal;
    private static final String TAG = UpgradeFrame.class.getSimpleName();

    public interface FrameClickListener {
        void clicked(FrameBase frameBase);
    }

    public FrameBase() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        this.imageBg = new Image(atlasCommon.findRegion("frame_bg"));
        this.imageBg.setFillParent(true);
        addActor(this.imageBg);
        this.imageSlotIconBg = new Image(atlasCommon.findRegion("frame_icon_bg"));
        this.imageSlotIconBg.setFillParent(true);
        this.imageSlotIconBg.setVisible(false);
        addActor(this.imageSlotIconBg);
        this.imageSlotIcon = new Image();
        this.imageSlotIcon.setScaling(Scaling.fit);
        this.imageSlotIcon.setVisible(false);
        addActor(this.imageSlotIcon);
        this.isVisibleSlotIcon = false;
        this.strokeNormal = atlasCommon.findRegion("frame_stroke");
        this.strokeActive = atlasCommon.findRegion("frame_stroke_active");
        this.imageStroke = new Image(this.strokeNormal);
        this.imageStroke.setVisible(false);
        addActor(this.imageStroke);
        this.container = new Container();
        this.container.setTouchable(Touchable.childrenOnly);
        addActor(this.container);
        this.imageOpen = new Image(atlasCommon.findRegion("frame_open"));
        this.imageOpen.setFillParent(true);
        this.imageOpen.setVisible(false);
        this.imageOpen.setTouchable(Touchable.disabled);
        addActor(this.imageOpen);
        this.imageClose = new Image(atlasCommon.findRegion("frame_close"));
        this.imageClose.setFillParent(true);
        this.imageClose.setTouchable(Touchable.disabled);
        addActor(this.imageClose);
        this.isEditable = true;
        this.isClickable = false;
        this.clickListener = null;
        pack();
        addListeners();
    }

    private void addListeners() {
        addListener(new ClickListener() { // from class: mobi.sr.game.ui.frame.FrameBase.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (FrameBase.this.isClickable) {
                    if (FrameBase.this.soundClick != null) {
                        FrameBase.this.soundClick.play();
                    }
                    if (FrameBase.this.clickListener != null) {
                        FrameBase.this.clickListener.clicked(FrameBase.this);
                    }
                }
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.imageSlotIcon.setBounds(0.15f * width, 0.175f * height, width * 0.7f, 0.7f * height);
        this.container.setBounds(0.072f * width, 0.082f * height, 0.859f * width, 0.858f * height);
        this.imageStroke.setSize(width + 36.0f, height + 36.0f);
        this.imageStroke.setPosition(-18.0f, -16.0f);
    }

    public void addToContainer(Actor actor) {
        this.container.addActor(actor);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 260.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 260.0f;
    }

    public boolean isVisibleSlotIcon() {
        return this.isVisibleSlotIcon;
    }

    public void setVisibleSlotIcon(boolean isVisibleSlotIcon) {
        this.isVisibleSlotIcon = isVisibleSlotIcon;
        this.imageSlotIconBg.setVisible(isVisibleSlotIcon);
        this.imageSlotIcon.setVisible(isVisibleSlotIcon);
    }

    public void setSlotIcon(Texture texture) {
        this.imageSlotIcon.setTexture(texture);
    }

    public void setSlotIcon(TextureRegion region) {
        this.imageSlotIcon.setRegion(region);
    }

    public void setSlotIcon(Sprite sprite) {
        this.imageSlotIcon.setSprite(sprite);
    }

    public void setSlotIcon(Drawable drawable) {
        this.imageSlotIcon.setDrawable(drawable);
    }

    public void setSlotIconEmpty() {
        this.imageSlotIcon.setEmpty();
    }

    public boolean isVisibleStroke() {
        return this.imageStroke.isVisible();
    }

    public void setVisibleStroke(boolean visible) {
        this.imageStroke.setVisible(visible);
    }

    public void setStrokeActive(boolean active) {
        if (active) {
            this.imageStroke.setRegion(this.strokeActive);
        } else {
            this.imageStroke.setRegion(this.strokeNormal);
        }
    }

    public Container getContainer() {
        return this.container;
    }

    public boolean isOpened() {
        return this.isOpened;
    }

    public void setOpened(boolean opened) {
        this.isOpened = opened;
        this.imageOpen.setVisible(opened);
        this.imageClose.setVisible(!opened);
    }

    public boolean isEditable() {
        return this.isEditable;
    }

    public void setEditable(boolean editable) {
        this.isEditable = editable;
        this.container.setTouchable(editable ? Touchable.enabled : Touchable.disabled);
    }

    public boolean isClickable() {
        return this.isClickable;
    }

    public void setClickable(boolean clickable) {
        this.isClickable = clickable;
    }

    public FrameClickListener getClickListener() {
        return this.clickListener;
    }

    public void setClickListener(FrameClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public static class FrameContainer<T extends Container> extends ScaleContainer<T> {
        private FrameContainerListener listener;

        public interface FrameContainerListener<T extends Container> {
            void removed(T t);
        }

        public FrameContainer() {
            setScaling(Scaling.fit);
            setAlign(1);
        }

        @Override // mobi.sr.game.ui.base.ScaleContainer, com.badlogic.gdx.scenes.scene2d.Group
        public boolean removeActor(Actor actor, boolean unfocus) {
            T widget = getWidget();
            boolean result = super.removeActor(actor, unfocus);
            if (result && widget == actor && this.listener != null) {
                this.listener.removed(widget);
            }
            return result;
        }

        public void setListener(FrameContainerListener<T> listener) {
            this.listener = listener;
        }
    }
}
