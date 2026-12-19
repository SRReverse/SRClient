package mobi.sr.game.ui.viewer.base;

import com.badlogic.gdx.math.Ellipse;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;

/* JADX INFO: loaded from: classes3.dex */
public class CameraMoveByEquationAction extends WorldCameraAction {
    private ActionEquation equation;

    /* JADX INFO: Access modifiers changed from: package-private */
    public interface ActionEquation {
        double getX(float f);

        double getY(double d, float f);

        Vector2 offset();
    }

    public static CameraMoveByEquationAction newAction(ActionEquation equation, float duration, Interpolation interpolation) {
        CameraMoveByEquationAction action = (CameraMoveByEquationAction) Actions.action(CameraMoveByEquationAction.class);
        action.setEquation(equation);
        action.setDuration(duration);
        action.setInterpolation(interpolation);
        return action;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
    public void update(float percent) {
        double x = this.equation.getX(percent);
        float y = (float) this.equation.getY(x, percent);
        Vector2 offset = this.equation.offset();
        getCamera().setWorldX((float) (((double) offset.x) + x));
        getCamera().setWorldY(offset.y + y);
    }

    public void setEquation(ActionEquation equation) {
        this.equation = equation;
    }

    public static class EllipseEquation implements ActionEquation {
        private double a;
        private double b;
        private Vector2 offset;

        public EllipseEquation(Ellipse ellipse) {
            this.a = Math.max(ellipse.height, ellipse.width) / 2.0f;
            this.b = Math.min(ellipse.height, ellipse.width) / 2.0f;
            this.offset = Vector2.Zero.cpy().add(ellipse.x, ellipse.y);
        }

        @Override // mobi.sr.game.ui.viewer.base.CameraMoveByEquationAction.ActionEquation
        public double getY(double x, float percent) {
            return this.b * Math.sin(6.283185307179586d * ((double) (1.0f - percent)));
        }

        @Override // mobi.sr.game.ui.viewer.base.CameraMoveByEquationAction.ActionEquation
        public double getX(float percent) {
            return this.a * Math.cos(6.283185307179586d * ((double) (1.0f - percent)));
        }

        @Override // mobi.sr.game.ui.viewer.base.CameraMoveByEquationAction.ActionEquation
        public Vector2 offset() {
            return this.offset;
        }
    }
}
