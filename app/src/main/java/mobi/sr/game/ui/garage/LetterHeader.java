package mobi.sr.game.ui.garage;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.AdaptiveScaleContainer;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.mail.MailMessage;

/* JADX INFO: loaded from: classes3.dex */
public class LetterHeader extends Container {
    private Image background;
    private Cell<Image> cellAttach;
    private AdaptiveScaleContainer containerFromValue;
    private Drawable drawableLetter;
    private Drawable drawableLetterUnread;
    private Image icon;
    private Image iconAttach;
    private AdaptiveLabel labelDate;
    private AdaptiveLabel labelFromValue;
    private AdaptiveLabel labelTitle;
    private MailMessage mailMessage;
    private Table root;
    private Image separator;
    private AdaptiveLabel.AdaptiveLabelStyle styleTitle;
    private AdaptiveLabel.AdaptiveLabelStyle styleTitleUnread;
    private Table tableFrom;
    private boolean visibleAttach;
    private boolean visibleSeparator;
    private boolean visibleUnread;

    public LetterHeader() {
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.drawableLetter = new TextureRegionDrawable(atlas.findRegion("mail_icon_letter"));
        this.drawableLetterUnread = new TextureRegionDrawable(atlas.findRegion("mail_icon_letter_unread"));
        this.background = new Image();
        this.background.setFillParent(true);
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.icon = new Image();
        this.icon.setDrawable(this.drawableLetter);
        AdaptiveLabel.AdaptiveLabelStyle styleFrom = new AdaptiveLabel.AdaptiveLabelStyle();
        styleFrom.font = fontTahoma;
        styleFrom.fontColor = Color.WHITE;
        styleFrom.fontSize = 32.0f;
        AdaptiveLabel.AdaptiveLabelStyle styleFromValue = new AdaptiveLabel.AdaptiveLabelStyle();
        styleFromValue.font = fontTahoma;
        styleFromValue.fontColor = Color.WHITE;
        styleFromValue.fontSize = 32.0f;
        styleFromValue.background = new NinePatchDrawable(atlas.createPatch("text_underline_white"));
        this.labelFromValue = AdaptiveLabel.newInstance("", styleFromValue);
        this.containerFromValue = new AdaptiveScaleContainer(this.labelFromValue);
        AdaptiveLabel.AdaptiveLabelStyle styleDate = new AdaptiveLabel.AdaptiveLabelStyle();
        styleDate.font = fontTahoma;
        styleDate.fontColor = new Color(-1716128513);
        styleDate.fontSize = 32.0f;
        this.labelDate = AdaptiveLabel.newInstance(styleDate);
        this.tableFrom = new Table();
        this.tableFrom.add(this.containerFromValue).expandY().expandX().left().padBottom(4.0f).row();
        this.tableFrom.add(this.labelDate).expandY().left();
        this.separator = new Image();
        this.separator.setRegion(atlas.findRegion("mail_devider"));
        this.styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleTitle.font = fontTahoma;
        this.styleTitle.fontColor = Color.WHITE;
        this.styleTitle.fontSize = 42.0f;
        this.styleTitleUnread = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleTitleUnread.font = fontTahoma;
        this.styleTitleUnread.fontColor = new Color(-909057);
        this.styleTitleUnread.fontSize = 42.0f;
        this.labelTitle = AdaptiveLabel.newInstance(this.styleTitle);
        this.iconAttach = new Image();
        this.iconAttach.setRegion(atlas.findRegion("mail_icon_attach"));
        this.iconAttach.setScaling(Scaling.fit);
        this.iconAttach.setAlign(16);
        this.root.add(this.icon).pad(8.0f);
        this.root.add(this.tableFrom).padLeft(16.0f).padRight(8.0f).width(320.0f);
        this.root.add(this.separator).padLeft(8.0f).padRight(8.0f);
        this.root.add(this.labelTitle).padLeft(8.0f).padRight(8.0f).expandX().left();
        this.cellAttach = this.root.add();
        this.cellAttach.padLeft(8.0f).padRight(16.0f);
        this.visibleAttach = true;
        this.visibleUnread = true;
        this.visibleSeparator = true;
        this.mailMessage = null;
    }

    public static LetterHeader newInstance() {
        LetterHeader instance = new LetterHeader();
        return instance;
    }

    private void updateAttach() {
        if (this.visibleAttach && this.mailMessage != null && this.mailMessage.isHasAttach()) {
            this.cellAttach.setActor(this.iconAttach);
            this.cellAttach.size(96.0f);
        } else {
            this.cellAttach.setActor(null);
            this.cellAttach.size(0.0f);
        }
    }

    public void update() {
        if (this.mailMessage != null) {
            boolean isUnread = !this.mailMessage.isReaded() && this.visibleUnread;
            this.icon.setDrawable(isUnread ? this.drawableLetterUnread : this.drawableLetter);
            this.labelFromValue.setText(this.mailMessage.getFromName());
            Date date = new Date(this.mailMessage.getTime());
            DateFormat format = new SimpleDateFormat("dd MMM yyyy kk:mm");
            String dateText = format.format(date);
            this.labelDate.setText(dateText);
            this.labelTitle.setStyle(isUnread ? this.styleTitleUnread : this.styleTitle);
            this.labelTitle.setText(this.mailMessage.getTitle());
        } else {
            this.icon.setDrawable(this.drawableLetter);
            this.labelFromValue.setEmptyText();
            this.labelDate.setEmptyText();
            this.labelTitle.setEmptyText();
        }
        updateAttach();
    }

    public Drawable getBackground() {
        return this.background.getDrawable();
    }

    public void setBackground(Drawable drawable) {
        this.background.setDrawable(drawable);
    }

    public long getMailMessageId() {
        if (this.mailMessage != null) {
            return this.mailMessage.getId();
        }
        return -1L;
    }

    public MailMessage getMailMessage() {
        return this.mailMessage;
    }

    public void setMailMessage(MailMessage mailMessage) {
        this.mailMessage = mailMessage;
        update();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.root.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.root.getPrefHeight();
    }

    public boolean isVisibleAttach() {
        return this.visibleAttach;
    }

    public void setVisibleAttach(boolean visibleAttach) {
        this.visibleAttach = visibleAttach;
        updateAttach();
    }

    public boolean isVisibleUnread() {
        return this.visibleUnread;
    }

    public void setVisibleUnread(boolean visibleUnread) {
        this.visibleUnread = visibleUnread;
        update();
    }

    public boolean isVisibleSeparator() {
        return this.visibleSeparator;
    }

    public void setVisibleSeparator(boolean visibleSeparator) {
        this.visibleSeparator = visibleSeparator;
        this.separator.setVisible(visibleSeparator);
    }

    public int getTitleAlign() {
        return this.labelTitle.getLabelAlign();
    }

    public void setTitleAlign(int align) {
        this.labelTitle.setAlignment(align);
    }
}
