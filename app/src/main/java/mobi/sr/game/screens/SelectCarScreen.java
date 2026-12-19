package mobi.sr.game.screens;

import com.badlogic.gdx.graphics.Texture;
import java.util.List;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.logic.CarHandle;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.stages.SelectCarStage;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class SelectCarScreen extends SRScreenBase {
    private IReturnToScreenCommand command;
    private List<CarHandle> handles;
    private SelectCarStage stage;
    private TimesOfDay timesOfDay;

    public interface IReturnToScreenCommand extends ILoadScreenCommand {
        SelectCarResult getSelectCarResult();

        void setSelectCarResult(SelectCarResult selectCarResult);
    }

    public enum SelectCarResultType {
        CANCELLED,
        SELECTED
    }

    public SelectCarScreen(SRGame game, IReturnToScreenCommand command, List<CarHandle> handles) {
        super(game);
        if (command == null) {
            throw new IllegalArgumentException("command cannot be null");
        }
        if (handles == null) {
            throw new IllegalArgumentException("handles cannot be null");
        }
        this.command = command;
        this.handles = handles;
        this.timesOfDay = SRGame.getInstance().getUser().getWorld().getCurrentDayState();
        List<String> list = GarageGround.getTextures(this.timesOfDay);
        for (String texture : list) {
            addRequiredAsset(Resource.newAsset(texture, Texture.class));
        }
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new SelectCarStage(this, this.timesOfDay, this.command, this.handles);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }

    public static class SelectCarResult {
        private SelectCarResultType type = null;
        private CarHandle carHandle = null;

        public void setType(SelectCarResultType type) {
            this.type = type;
        }

        public SelectCarResultType getType() {
            return this.type;
        }

        public CarHandle getCarHandle() {
            return this.carHandle;
        }

        public void setCarHandle(CarHandle carHandle) {
            this.carHandle = carHandle;
        }
    }
}
