package mobi.sr.game.ui.menu.engine;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import java.util.HashMap;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.ACar;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.UpgradeGrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;

/* JADX INFO: loaded from: classes3.dex */
class EngineUpgradeItem extends Container {
    private static final float ANIMATION_DURATION = 1.5f;
    private Image background;
    private Image flash;
    private UpgradeGrade grade;
    private Image icon;
    private Listener listener;
    private Progress progress;
    private EngineUpgradeSlot slot;
    private ACar.EngineUpgradeType type;
    private static final HashMap<ACar.EngineUpgradeType, String> ICONS = new HashMap<>();

    interface Listener {
        void slotClicked(EngineUpgradeSlot engineUpgradeSlot);
    }

    static {
        ICONS.put(ACar.EngineUpgradeType.CAMSHAFT, "engine/icons/camshaft");
        ICONS.put(ACar.EngineUpgradeType.CANDLE, "engine/icons/sparks");
        ICONS.put(ACar.EngineUpgradeType.CYLINDER_HEAD, "engine/icons/cylinder_block");
        ICONS.put(ACar.EngineUpgradeType.EXHAUST, "engine/icons/exhaust");
        ICONS.put(ACar.EngineUpgradeType.FUEL_PUMP, "engine/icons/fuel_pump");
        ICONS.put(ACar.EngineUpgradeType.GEARS, "engine/icons/gear");
        ICONS.put(ACar.EngineUpgradeType.PISTON, "engine/icons/piston");
        ICONS.put(ACar.EngineUpgradeType.ROD, "engine/icons/rods");
    }

    EngineUpgradeItem(ACar.EngineUpgradeType type, UpgradeSlot upgradeSlot) {
        this.grade = (upgradeSlot == null || upgradeSlot.isEmpty()) ? UpgradeGrade.WHITE : upgradeSlot.getUpgrade().getGrade();
        this.type = type;
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        this.progress = new Progress(UpgradeGrade.WHITE);
        TextureAtlas.AtlasRegion _reg = atlasGarage.findRegion("engine/circle_center_" + this.grade.toString().toLowerCase());
        if (_reg != null) {
            this.background = new Image(atlasGarage.findRegion("engine/circle_center_" + this.grade.toString().toLowerCase()));
        } else {
            this.background = new Image(atlasGarage.findRegion("engine/circle_center_white"));
        }
        this.icon = new Image(atlasGarage.findRegion(ICONS.get(type)));
        this.flash = new Image(atlasGarage.findRegion("engine/flash_big"));
        this.flash.setCustomShader(SRGame.getInstance().getShaderScreen());
        this.flash.setAlpha(0.0f);
        addActor(this.progress);
        addActor(this.background);
        addActor(this.icon);
        addActor(this.flash);
        if (upgradeSlot != null) {
            this.slot = new EngineUpgradeSlot(upgradeSlot);
            addActor(this.slot);
        }
        addListeners();
    }

    private void addListeners() {
        if (this.slot != null) {
            this.slot.setListener(new EngineUpgradeSlot.Listener() { // from class: mobi.sr.game.ui.menu.engine.EngineUpgradeItem.1
                @Override // mobi.sr.game.ui.menu.engine.EngineUpgradeSlot.Listener
                public void slotClicked(EngineUpgradeSlot sender) {
                    if (EngineUpgradeItem.this.listener != null) {
                        EngineUpgradeItem.this.listener.slotClicked(sender);
                    }
                }
            });
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return this.progress.getWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return this.progress.getHeight();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        if (this.slot != null) {
            this.slot.setPosition(getWidth() - this.slot.getWidth(), getHeight() - this.slot.getHeight());
        }
    }

    public void playClickAnimation() {
        this.flash.clearActions();
        this.flash.setAlpha(0.0f);
        this.flash.addAction(Actions.sequence(Actions.alpha(1.0f, 0.05f, Interpolation.exp5In), Actions.alpha(0.0f, ANIMATION_DURATION, Interpolation.exp5Out)));
    }

    public void riseSlotEvent() {
        if (this.slot != null) {
            this.slot.riseEvent();
        }
    }

    public ACar.EngineUpgradeType getType() {
        return this.type;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void update(ACar.EngineUpgrade upgrade, UserCar car, boolean fast) {
        float max = upgrade.getMax();
        float current = upgrade.getLevel();
        this.progress.setProgress(current / max, fast);
        if (upgrade.isMaxLevel() || upgrade.getLevel() == 0) {
            this.progress.hideFlare();
        } else {
            this.progress.showFlare();
        }
        if (this.slot != null) {
            this.slot.update(car, this);
        }
    }

    void updateGrade(UpgradeGrade grade) {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        this.background.setRegion(atlasGarage.findRegion("engine/circle_center_" + grade.toString().toLowerCase()));
        this.progress.updateGrade(grade);
    }

    void updateSlot(UpgradeSlot slot) {
        if (slot != null && this.slot != null) {
            this.slot.setSlot(slot);
        }
    }

    private static class Progress extends Container {
        private static final float OFFSET = 33.0f;
        private static final float andleDelta = 0.0027777778f;
        private static final float angleOffset = 0.09166667f;
        private Image background;
        private Image progress;
        private Image progressFlare;
        private Image progressLight;
        private static final float progressSize = 0.9083333f;
        private static final float step = 1.1009175f;
        private final Vector2 u_vecUV = new Vector2();
        private final Vector2 u_vecUV2 = new Vector2();
        private final Vector2 light_u_vecUV = new Vector2();
        private final Vector2 light_u_vecUV2 = new Vector2();
        private float u_angle = 0.0f;
        private final Vector2 flarePoint = new Vector2();
        private float currentValue = 0.0f;
        private float nextValue = 0.0f;
        private final Image.ImageCustomShaderParams shaderParamsProgress = new Image.ImageCustomShaderParams() { // from class: mobi.sr.game.ui.menu.engine.EngineUpgradeItem.Progress.1
            @Override // mobi.sr.game.ui.base.Image.ImageCustomShaderParams
            public void onSetCustomShader(ShaderProgram shader) {
                shader.setUniformf("u_vecUV", Progress.this.u_vecUV);
                shader.setUniformf("u_vecUV2", Progress.this.u_vecUV2);
                shader.setUniformf("u_angle", Progress.this.u_angle);
            }
        };
        private final Image.ImageCustomShaderParams shaderParamsLight = new Image.ImageCustomShaderParams() { // from class: mobi.sr.game.ui.menu.engine.EngineUpgradeItem.Progress.2
            @Override // mobi.sr.game.ui.base.Image.ImageCustomShaderParams
            public void onSetCustomShader(ShaderProgram shader) {
                shader.setUniformf("u_vecUV", Progress.this.light_u_vecUV);
                shader.setUniformf("u_vecUV2", Progress.this.light_u_vecUV2);
                shader.setUniformf("u_angle", Progress.this.u_angle);
            }
        };

        Progress(UpgradeGrade grade) {
            TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Garage.pack");
            this.background = new Image(atlas.findRegion("engine/circle_off_white"));
            this.progressFlare = new Image(atlas.findRegion("engine/flare_white"));
            TextureAtlas.AtlasRegion reg = atlas.findRegion("engine/circle_on_" + grade.toString().toLowerCase());
            reg = reg == null ? atlas.findRegion("engine/circle_on_white") : reg;
            this.progress = new Image(reg);
            this.u_vecUV.set(reg.getU(), reg.getV());
            this.u_vecUV2.set(reg.getU2(), reg.getV2());
            TextureAtlas.AtlasRegion regLight = atlas.findRegion("engine/circle_flare_white");
            this.progressLight = new Image(regLight);
            this.light_u_vecUV.set(regLight.getU(), regLight.getV());
            this.light_u_vecUV2.set(regLight.getU2(), regLight.getV2());
            addActor(this.background);
            addActor(this.progress);
            addActor(this.progressLight);
            addActor(this.progressFlare);
            hideFlare();
        }

        void updateGrade(UpgradeGrade grade) {
            TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Garage.pack");
            TextureAtlas.AtlasRegion reg = atlas.findRegion("engine/circle_on_" + grade.toString().toLowerCase());
            if (reg == null) {
                reg = atlas.findRegion("engine/circle_on_white");
            }
            if (reg != null) {
                this.progress.setRegion(reg);
                this.u_vecUV.set(reg.getU(), reg.getV());
                this.u_vecUV2.set(reg.getU2(), reg.getV2());
            }
        }

        public void setProgress(float progress, boolean fast) {
            this.nextValue = progress;
            if (fast) {
                this.currentValue = progress;
            }
        }

        private void update() {
            this.u_angle = this.currentValue / step;
            float angle = (this.u_angle * 360.0f * 0.017453292f) + 1.5707964f;
            getFlarePoint(angle, (getWidth() * 0.5f) - 22.0f);
            this.progressFlare.setPosition(this.flarePoint.x - (this.progressFlare.getWidth() * 0.5f), this.flarePoint.y - (this.progressFlare.getHeight() * 0.5f));
            if (this.u_angle > 0.53f) {
                float deg = 360.0f * this.u_angle;
                this.progressLight.setRotation((-deg) - 170.0f);
            } else {
                this.progressLight.setRotation(0.0f);
            }
        }

        @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
        public void act(float delta) {
            super.act(delta);
            if (this.currentValue < this.nextValue) {
                float d = (this.nextValue - this.currentValue) * 0.25f;
                this.currentValue += d;
                if (d < 0.001d || this.currentValue > this.nextValue) {
                    this.currentValue = this.nextValue;
                }
            }
            update();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            this.progress.setCustomShader(SRGame.getInstance().getShaderRadialCut());
            this.progress.setShaderParams(this.shaderParamsProgress);
            this.progressLight.setOrigin(1);
            this.progressLight.setCustomShader(SRGame.getInstance().getShaderRadialCut());
            this.progressLight.setShaderParams(this.shaderParamsLight);
            this.progressFlare.setCustomShader(SRGame.getInstance().getShaderScreen());
        }

        private Vector2 getFlarePoint(float angle, float radius) {
            this.flarePoint.set(getWidth() * 0.5f, getHeight() * 0.5f);
            Vector2 vector2 = this.flarePoint;
            vector2.x = (float) (((double) vector2.x) + (Math.sin(angle) * ((double) radius)));
            Vector2 vector3 = this.flarePoint;
            vector3.y = (float) (((double) vector3.y) + (Math.cos(angle) * ((double) radius)));
            return this.flarePoint;
        }

        public void hideFlare() {
            this.progressLight.setVisible(false);
            this.progressFlare.setVisible(false);
        }

        public void showFlare() {
            this.progressLight.setVisible(true);
            this.progressFlare.setVisible(true);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Actor
        public float getWidth() {
            return this.background.getWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Actor
        public float getHeight() {
            return this.background.getHeight();
        }
    }
}
