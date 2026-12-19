package mobi.sr.game.ui.base;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.ui.SRActions;

/* JADX INFO: loaded from: classes3.dex */
public class HExpandableContainer<T extends WidgetGroup> extends ScaleContainer<T> {
    public static final float DURATION = 0.25f;
    private boolean isWidgetPrefHeight;
    private float prefHeight;

    public HExpandableContainer(T widget) {
        super(widget);
        setFillX(true);
        setScaling(Scaling.stretch);
        this.isWidgetPrefHeight = true;
    }

    public void fold() {
        this.isWidgetPrefHeight = false;
        this.prefHeight = 0.0f;
        invalidateHierarchy();
    }

    public final void foldAnimate() {
        foldAnimate(null);
    }

    public void foldAnimate(CompleteHandler handler) {
        clearActions();
        TemporalAction action = new TemporalAction() { // from class: mobi.sr.game.ui.base.HExpandableContainer.1
            private float endPrefHeight;
            private float startPrefHeight;

            @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
            protected void begin() {
                super.begin();
                HExpandableContainer.this.isWidgetPrefHeight = false;
                this.startPrefHeight = HExpandableContainer.this.prefHeight;
                this.endPrefHeight = 0.0f;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
            protected void update(float percent) {
                HExpandableContainer.this.prefHeight = this.startPrefHeight + ((this.endPrefHeight - this.startPrefHeight) * percent);
                HExpandableContainer.this.invalidateHierarchy();
            }

            @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
            protected void end() {
                super.end();
                HExpandableContainer.this.prefHeight = this.endPrefHeight;
            }
        };
        action.setDuration(0.25f);
        action.setInterpolation(Interpolation.exp5In);
        addAction(Actions.sequence(action, SRActions.complete(handler)));
    }

    public void expand() {
        this.isWidgetPrefHeight = true;
        this.prefHeight = super.getPrefHeight();
        invalidateHierarchy();
    }

    public final void expandAnimate() {
        expandAnimate(null);
    }

    public void expandAnimate(CompleteHandler handler) {
        clearActions();
        TemporalAction action = new TemporalAction() { // from class: mobi.sr.game.ui.base.HExpandableContainer.2
            private float endPrefHeight;
            private float startPrefHeight;

            @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
            protected void begin() {
                super.begin();
                HExpandableContainer.this.isWidgetPrefHeight = false;
                this.startPrefHeight = HExpandableContainer.this.prefHeight;
                this.endPrefHeight = HExpandableContainer.super.getPrefHeight();
            }

            @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
            protected void update(float percent) {
                HExpandableContainer.this.prefHeight = this.startPrefHeight + ((this.endPrefHeight - this.startPrefHeight) * percent);
                HExpandableContainer.this.invalidateHierarchy();
            }

            @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
            protected void end() {
                super.end();
                HExpandableContainer.this.isWidgetPrefHeight = true;
                HExpandableContainer.this.prefHeight = this.endPrefHeight;
            }
        };
        action.setDuration(0.25f);
        action.setInterpolation(Interpolation.exp5In);
        addAction(Actions.sequence(action, SRActions.complete(handler)));
    }

    @Override // mobi.sr.game.ui.base.ScaleContainer, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return super.getPrefWidth();
    }

    @Override // mobi.sr.game.ui.base.ScaleContainer, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        if (this.isWidgetPrefHeight) {
            this.prefHeight = super.getPrefHeight();
        }
        return this.prefHeight;
    }
}
