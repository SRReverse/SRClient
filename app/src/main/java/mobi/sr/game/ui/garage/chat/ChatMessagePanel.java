package mobi.sr.game.ui.garage.chat;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class ChatMessagePanel extends Table {
    private SRButton answerButton;
    private Cell<SRButton> answerCell;
    private Image arrowRight;
    private Image bg;
    private Image blinkImage;
    private IChatMessagePanelListener listener;
    private SRButton privateButton;
    private Cell<SRButton> privateCell;
    private SRButton raceButton;
    private Cell<SRButton> raceCell;

    public interface IChatMessagePanelListener {
        void answerPressed();

        void privatePressed();

        void racePressed();
    }

    public ChatMessagePanel() {
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        this.bg = new Image(common.findRegion("chat_message_bg"));
        this.bg.setFillParent(true);
        addActor(this.bg);
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new TextureRegionDrawable(common.findRegion("chat_button_answer_up"));
        style.down = new TextureRegionDrawable(common.findRegion("chat_button_answer_down"));
        style.disabled = new TextureRegionDrawable(common.findRegion("chat_button_answer_disabled"));
        this.answerButton = SRButton.newInstance(style);
        Button.ButtonStyle style2 = new Button.ButtonStyle();
        style2.up = new TextureRegionDrawable(common.findRegion("chat_button_private_up"));
        style2.down = new TextureRegionDrawable(common.findRegion("chat_button_private_down"));
        style2.disabled = new TextureRegionDrawable(common.findRegion("chat_button_private_disabled"));
        this.privateButton = SRButton.newInstance(style2);
        Button.ButtonStyle style3 = new Button.ButtonStyle();
        style3.up = new TextureRegionDrawable(common.findRegion("chat_button_race_up"));
        style3.down = new TextureRegionDrawable(common.findRegion("chat_button_race_down"));
        style3.disabled = new TextureRegionDrawable(common.findRegion("chat_button_race_disabled"));
        this.raceButton = SRButton.newInstance(style3);
        this.answerButton.addListener(new ClickListener() { // from class: mobi.sr.game.ui.garage.chat.ChatMessagePanel.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                if (ChatMessagePanel.this.listener != null) {
                    ChatMessagePanel.this.listener.answerPressed();
                }
            }
        });
        this.raceButton.addListener(new ClickListener() { // from class: mobi.sr.game.ui.garage.chat.ChatMessagePanel.2
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                if (ChatMessagePanel.this.listener != null) {
                    ChatMessagePanel.this.listener.racePressed();
                }
            }
        });
        this.privateButton.addListener(new ClickListener() { // from class: mobi.sr.game.ui.garage.chat.ChatMessagePanel.3
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                if (ChatMessagePanel.this.listener != null) {
                    ChatMessagePanel.this.listener.privatePressed();
                }
            }
        });
        this.arrowRight = new Image(common.findRegion("chat_item_arrow_right"));
        add(this.arrowRight).padLeft(2.0f).padRight(2.0f).expand();
        this.answerCell = add(this.answerButton).pad(10.0f);
        this.privateCell = add(this.privateButton).pad(10.0f);
        this.raceCell = add(this.raceButton).pad(10.0f);
        this.blinkImage = new Image(common.findRegion("blink_image"));
        this.blinkImage.setTouchable(Touchable.disabled);
        this.blinkImage.setFillParent(true);
        addActor(this.blinkImage);
        hideArrow(0.0f);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        setWidth(getWidth());
        setHeight(getHeight());
    }

    public void disableAnswerButton() {
        this.answerButton.remove();
    }

    public void enableAnswerButton() {
        this.answerCell.setActor(this.answerButton);
    }

    public void disablePrivateButton() {
        this.privateButton.remove();
    }

    public void enablePrivateButton() {
        this.privateCell.setActor(this.privateButton);
    }

    public void disableRaceButton() {
        this.raceButton.remove();
    }

    public void enableRaceButton() {
        this.raceCell.setActor(this.raceButton);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return 60.0f + this.answerCell.getPrefWidth() + this.raceCell.getPrefWidth() + this.privateCell.getPrefWidth() + 30.0f;
    }

    public void showArrow() {
        showArrow(0.25f);
    }

    public void showArrow(float duration) {
        this.arrowRight.clearActions();
        this.arrowRight.addAction(Actions.alpha(1.0f, duration, Interpolation.sine));
    }

    public void hideArrow() {
        hideArrow(0.25f);
    }

    public void hideArrow(float duration) {
        this.arrowRight.clearActions();
        this.arrowRight.addAction(Actions.alpha(0.0f, duration, Interpolation.sine));
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return getWidth();
    }

    public void updateHeight(float height) {
        setHeight(height);
    }

    public void setListener(IChatMessagePanelListener listener) {
        this.listener = listener;
    }

    public void blink(float duration) {
        this.blinkImage.getColor().a = 0.5f;
        this.arrowRight.setVisible(false);
        this.answerButton.setVisible(false);
        this.raceButton.setVisible(false);
        this.privateButton.setVisible(false);
        this.blinkImage.addAction(Actions.sequence(Actions.delay(duration), new Action() { // from class: mobi.sr.game.ui.garage.chat.ChatMessagePanel.4
            @Override // com.badlogic.gdx.scenes.scene2d.Action
            public boolean act(float delta) {
                ChatMessagePanel.this.arrowRight.setVisible(true);
                ChatMessagePanel.this.answerButton.setVisible(true);
                ChatMessagePanel.this.raceButton.setVisible(true);
                ChatMessagePanel.this.privateButton.setVisible(true);
                return true;
            }
        }, Actions.alpha(0.0f, duration)));
    }
}
