package mobi.sr.game.ui.base;

import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;

/* JADX INFO: loaded from: classes3.dex */
public class IntAdaptiveLabel extends AdaptiveLabel {
    private int value;

    public IntAdaptiveLabel(int value, AdaptiveLabel.AdaptiveLabelStyle style) {
        super("", style);
        setValue(value);
    }

    public static IntAdaptiveLabel newInstance(AdaptiveLabel.AdaptiveLabelStyle style) {
        return new IntAdaptiveLabel(0, style);
    }

    public static IntAdaptiveLabel newInstance(int value, AdaptiveLabel.AdaptiveLabelStyle style) {
        return new IntAdaptiveLabel(value, style);
    }

    @Override // mobi.sr.game.ui.base.AdaptiveLabel
    public void setValue(char value) {
        this.value = value;
        super.setValue(value);
    }

    public int getValue() {
        return this.value;
    }

    public static class ChangeValueAction extends TemporalAction {
        private int dValue = 0;

        @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
        protected void update(float percent) {
            IntAdaptiveLabel label = (IntAdaptiveLabel) getActor();
            label.setValue(label.getValue());
        }

        @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
        protected void begin() {
        }

        @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
        protected void end() {
        }

        public void setValue(int dValue) {
            this.dValue = dValue;
        }

        public int getValue() {
            return this.dValue;
        }
    }
}
