package mobi.sr.game.ui.garage;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.base.Container;
import mobi.sr.logic.mail.MailMessage;

/* JADX INFO: loaded from: classes3.dex */
public class LetterItem extends LetterHeader {
    private float layoutX;
    private float layoutY;
    private LetterItemListener listener;
    private Sound soundClick;
    private Sound soundReadMail;

    public interface LetterItemListener {
        void deleteMessageClicked(LetterItem letterItem);

        void openClicked(LetterItem letterItem);
    }

    public LetterItem() {
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        this.soundReadMail = SRGame.getInstance().getSound(SRSounds.READ_MAIL);
        setBackground(new NinePatchDrawable(atlas.createPatch("mail_item_bg")));
        addListeners();
    }

    private void addListeners() {
        addListener(new InputListener() { // from class: mobi.sr.game.ui.garage.LetterItem.1
            private int pointer = -1;
            private float parentTouchDownX = 0.0f;
            private float parentTouchDownY = 0.0f;
            private boolean tested = false;
            private boolean removing = false;
            private float tapHalfSquareSize = 14.0f;
            private final Vector2 tmp = new Vector2();

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer != -1) {
                    return false;
                }
                this.pointer = pointer;
                this.tmp.x = x;
                this.tmp.y = y;
                LetterItem.this.localToParentCoordinates(this.tmp);
                this.parentTouchDownX = this.tmp.x;
                this.parentTouchDownY = this.tmp.y;
                this.tested = false;
                this.removing = false;
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                if (this.pointer == pointer) {
                    this.tmp.x = x;
                    this.tmp.y = y;
                    LetterItem.this.localToParentCoordinates(this.tmp);
                    float parentX = this.tmp.x;
                    float parentY = this.tmp.y;
                    if (!this.tested) {
                        float adx = Math.abs(this.parentTouchDownX - parentX);
                        float ady = Math.abs(this.parentTouchDownY - parentY);
                        float ads = Math.max(adx, ady);
                        if (ads >= this.tapHalfSquareSize) {
                            this.tested = true;
                            if (adx > ady) {
                                this.removing = true;
                                LetterItem.this.getStage().cancelTouchFocusExcept(this, LetterItem.this);
                                return;
                            }
                            return;
                        }
                        return;
                    }
                    if (this.removing) {
                        LetterItem.this.clearActions();
                        float mdx = LetterItem.this.getWidth() * 0.5f;
                        float dx = MathUtils.clamp(parentX - this.parentTouchDownX, -mdx, mdx);
                        float alpha = 1.0f - Math.abs(dx / mdx);
                        LetterItem.this.setX(LetterItem.this.layoutX + dx);
                        LetterItem.this.setY(LetterItem.this.layoutY);
                        LetterItem.this.setAlpha(alpha);
                    }
                }
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == pointer) {
                    this.pointer = -1;
                    if (!this.tested) {
                        if (!isOver(event.getListenerActor(), x, y)) {
                            clicked(event, x, y);
                            return;
                        }
                        return;
                    }
                    if (this.removing) {
                        this.tmp.x = x;
                        this.tmp.y = y;
                        LetterItem.this.localToParentCoordinates(this.tmp);
                        float parentX = this.tmp.x;
                        float f = this.tmp.y;
                        float mdx = LetterItem.this.getWidth() * 0.5f;
                        float dx = MathUtils.clamp(parentX - this.parentTouchDownX, -mdx, mdx);
                        if (Math.abs(dx) >= mdx * 0.5f) {
                            LetterItem.this.clearActions();
                            LetterItem.this.addAction(Actions.sequence(Actions.parallel(Actions.moveTo(LetterItem.this.layoutX + (Math.signum(dx) * mdx), LetterItem.this.layoutY, 0.15f, Interpolation.exp5), Actions.alpha(0.0f, 0.15f)), Actions.visible(false), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.garage.LetterItem.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (LetterItem.this.listener != null) {
                                        LetterItem.this.listener.deleteMessageClicked(LetterItem.this);
                                    }
                                }
                            })));
                        } else {
                            LetterItem.this.clearActions();
                            LetterItem.this.addAction(Actions.parallel(Actions.alpha(1.0f, 0.2f), Actions.moveTo(LetterItem.this.layoutX, LetterItem.this.layoutY, 0.2f, Interpolation.exp5)));
                        }
                    }
                }
            }

            private boolean isOver(Actor actor, float x, float y) {
                Actor hit = actor.hit(x, y, true);
                return hit == null || !hit.isDescendantOf(actor);
            }

            private void clicked(InputEvent event, float x, float y) {
                if (LetterItem.this.getMailMessage() == null || LetterItem.this.getMailMessage().isReaded()) {
                    if (LetterItem.this.soundClick != null) {
                        LetterItem.this.soundClick.play();
                    }
                } else if (LetterItem.this.soundReadMail != null) {
                    LetterItem.this.soundReadMail.play();
                }
                if (LetterItem.this.listener != null) {
                    LetterItem.this.listener.openClicked(LetterItem.this);
                }
            }
        });
    }

    public static LetterItem newInstance(MailMessage mailMessage) {
        LetterItem instance = new LetterItem();
        instance.setMailMessage(mailMessage);
        return instance;
    }

    public void setListener(LetterItemListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public void setBounds(float x, float y, float width, float height) {
        this.layoutX = x;
        this.layoutY = y;
        if (getActions().size == 0) {
            super.setBounds(x, y, width, height);
        } else {
            super.setSize(width, height);
        }
    }

    public static class LetterItemContainer extends Container {
        private LetterItem child;
        private float prefHeight;
        private boolean inRemove = false;

        private LetterItemContainer(LetterItem child) {
            this.child = child;
            this.child.setFillParent(true);
            addActor(this.child);
        }

        public static LetterItemContainer newInstance(LetterItem child) {
            LetterItemContainer instance = new LetterItemContainer(child);
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Group
        public boolean removeActor(Actor actor) {
            if (this.child == actor) {
                removeAnimate();
            }
            return super.removeActor(actor);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Group
        public boolean removeActor(Actor actor, boolean unfocus) {
            if (this.child == actor) {
                removeAnimate();
            }
            return super.removeActor(actor, unfocus);
        }

        private void removeAnimate() {
            if (!this.inRemove) {
                this.inRemove = true;
                final float childPrefHeight = this.child.getPrefHeight();
                this.prefHeight = childPrefHeight;
                TemporalAction action = new TemporalAction() { // from class: mobi.sr.game.ui.garage.LetterItem.LetterItemContainer.1
                    @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
                    protected void update(float percent) {
                        LetterItemContainer.this.prefHeight = childPrefHeight * (1.0f - percent);
                        LetterItemContainer.this.invalidateHierarchy();
                    }

                    @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
                    protected void end() {
                        super.end();
                        LetterItemContainer.this.remove();
                    }
                };
                action.setDuration(0.25f);
                action.setInterpolation(Interpolation.exp5Out);
                addAction(action);
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return getParent() != null ? getParent().getWidth() : this.child.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.inRemove ? this.prefHeight : this.child.getPrefHeight();
        }
    }
}
