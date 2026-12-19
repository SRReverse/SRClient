package mobi.sr.game.ui.help;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public class TutorialStickerWidget extends HelpWidget {
    private Cell nextButtonCell;
    private Cell skipButtonCell;

    public TutorialStickerWidget() {
        getTable().center();
        getRoot().center().pad(10.0f).padBottom(0.0f);
        getRoot().getCell(getTable()).expand(true, false).fill(true, false);
        getCellDesc().padLeft(10.0f);
        getCellTitle().padLeft(10.0f);
        getTitleLabel().setWrap(true);
        getTitleLabel().setWidth(getPrefWidth());
        this.skipButtonCell = getTable().add();
        this.skipButtonCell.growX().center();
        this.nextButtonCell = getTable().add();
        this.nextButtonCell.growX().center();
    }

    @Override // mobi.sr.game.ui.DescriptionWidget
    public void setTitle(String title) {
        if (SRUtils.isEmpty(title)) {
            getTitleLabel().remove();
        }
        getTitleLabel().setText(title);
    }

    public void addNextButton(Actor button) {
        this.nextButtonCell.setActor(button);
    }

    public void addSkipButton(Actor button) {
        this.skipButtonCell.setActor(button);
    }
}
