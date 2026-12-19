package mobi.sr.game.ui.viewer;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import java.util.Arrays;
import java.util.List;
import mobi.sr.game.ground.EnemyGround;
import mobi.sr.game.ui.CarLinkWidget;
import mobi.sr.game.ui.CarNumberWidget;
import mobi.sr.game.ui.EnemyInfoWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.ScaleContainer;
import mobi.sr.game.ui.utils.OneTouchListener;
import mobi.sr.game.ui.utils.ScrollTouchListener;
import mobi.sr.game.ui.viewer.base.CarBounds;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.ui.viewer.base.WorldViewerConfig;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.race.enemies.PointsEnemies;
import mobi.sr.logic.race.enemies.UserEnemies;
import org.joda.time.DateTimeUtils;

/* JADX INFO: loaded from: classes3.dex */
public class EnemyViewer extends WorldViewer {
    private EnemyInfo animation;
    private final Array<EnemyInfo> enemies;
    private final EnemyInfoWidget.EnemyInfoWidgetListener enemyInfoWidgetListener;
    private boolean isEnableScroll;
    private EnemyViewerListener listener;
    private final RaceType raceType;
    private float scrollVelocity;
    private float scrollX;
    private float scrollXMax;
    private float scrollXMin;

    public static class EnemyViewerConfig extends WorldViewerConfig {
        public RaceType raceType;
    }

    public interface EnemyViewerListener {
        void enemyClicked(Enemy enemy);
    }

    public EnemyViewer(EnemyViewerConfig config) {
        super(config);
        this.enemyInfoWidgetListener = new EnemyInfoWidget.EnemyInfoWidgetListener() { // from class: mobi.sr.game.ui.viewer.EnemyViewer.1
            @Override // mobi.sr.game.ui.EnemyInfoWidget.EnemyInfoWidgetListener
            public void clicked(EnemyInfoWidget sender) {
                if (sender != null && !sender.isDisabled() && (sender.getUserObject() instanceof EnemyInfo)) {
                    EnemyInfo info = (EnemyInfo) sender.getUserObject();
                    if (EnemyViewer.this.listener != null) {
                        EnemyViewer.this.listener.enemyClicked(info.getEnemy());
                    }
                }
            }
        };
        this.raceType = config.raceType;
        EnemyGround.Builder builder = new EnemyGround.Builder();
        builder.setTimesOfDay(config.timesOfDay);
        setGround(builder);
        this.enemies = new Array<>();
        this.animation = null;
        addListeners();
        setTimesOfDay(config.timesOfDay);
    }

    private void addListeners() {
        addListener(new OneTouchListener() { // from class: mobi.sr.game.ui.viewer.EnemyViewer.2
            private long lastTime;
            private float lastX;
            private float velocity;

            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public boolean touchDown(InputEvent event, float x, float y, int button) {
                if (!EnemyViewer.this.isEnableScroll) {
                    return false;
                }
                this.lastX = x;
                this.lastTime = DateTimeUtils.currentTimeMillis();
                this.velocity = 0.0f;
                EnemyViewer.this.scrollVelocity = 0.0f;
                return true;
            }

            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public void touchDragged(InputEvent event, float x, float y) {
                float dx = this.lastX - x;
                this.lastX = x;
                long time = DateTimeUtils.currentTimeMillis();
                float dt = (time - this.lastTime) * 0.001f;
                this.lastTime = time;
                if (dx != 0.0f) {
                    float dwx = dx / EnemyViewer.this.getPointsPerMeterX();
                    float newScrollX = MathUtils.clamp(EnemyViewer.this.scrollX + dwx, EnemyViewer.this.scrollXMin, EnemyViewer.this.scrollXMax);
                    EnemyViewer.this.scrollX = newScrollX;
                    EnemyViewer.this.getWorldCamera().setWorldCenterX(newScrollX);
                    this.velocity = dwx / dt;
                }
            }

            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public void touchUp(InputEvent event, float x, float y, int button) {
                float dx = this.lastX - x;
                long time = DateTimeUtils.currentTimeMillis();
                if (dx != 0.0f) {
                    float dwx = dx / EnemyViewer.this.getPointsPerMeterX();
                    float newScrollX = MathUtils.clamp(EnemyViewer.this.scrollX + dwx, EnemyViewer.this.scrollXMin, EnemyViewer.this.scrollXMax);
                    EnemyViewer.this.scrollX = newScrollX;
                    EnemyViewer.this.getWorldCamera().setWorldCenterX(newScrollX);
                    float dt = (time - this.lastTime) * 0.001f;
                    this.velocity = dwx / dt;
                } else if (time - this.lastTime > 300) {
                    this.velocity = 0.0f;
                }
                float sign = Math.signum(this.velocity);
                EnemyViewer.this.scrollVelocity = Math.min(Math.abs(this.velocity), 5.0f) * sign;
            }
        });
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.isEnableScroll && this.scrollVelocity != 0.0f) {
            float dwx = this.scrollVelocity * delta;
            float dv = 5.0f * delta;
            if (Math.abs(this.scrollVelocity) < dv) {
                this.scrollVelocity = 0.0f;
            } else {
                this.scrollVelocity += (-Math.signum(this.scrollVelocity)) * dv;
            }
            float newScrollX = MathUtils.clamp(this.scrollX + dwx, this.scrollXMin, this.scrollXMax);
            if (newScrollX == this.scrollXMin || newScrollX == this.scrollXMax) {
                this.scrollVelocity = 0.0f;
            }
            this.scrollX = newScrollX;
            getWorldCamera().setWorldCenterX(newScrollX);
        }
        updateWidgetPositions();
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        if (this.isEnableScroll) {
            getWorldCamera().setWorldCenterX(this.scrollX);
        } else {
            getWorldCamera().setWorldCenterX(5.9f);
        }
    }

    private void clearEnemies() {
        for (EnemyInfo info : this.enemies) {
            info.dispose();
        }
        this.enemies.clear();
        this.animation = null;
    }

    private void addEnemy(Enemy enemy, float x, float y, float z, boolean scroll) {
        EnemyInfo info = new EnemyInfo(enemy);
        CarEntity carEntity = createCar(enemy.getCar(), x, y, z, false);
        carEntity.getCarControl().setHandBraking(true);
        ScaleContainer<CarNumberWidget> carNumber = new ScaleContainer<>(CarNumberWidget.newInstance());
        carNumber.setSize(240.0f, 60.0f);
        ((CarNumberWidget) carNumber.getWidget()).setCarNumber(enemy.getCar().getNumber());
        carNumber.setVisible(false);
        final EnemyInfoWidget enemyInfoWidget = EnemyInfoWidget.newInstance(this.raceType);
        enemyInfoWidget.setVisible(false);
        enemyInfoWidget.setEnemy(enemy);
        enemyInfoWidget.setUserObject(info);
        if (scroll) {
            enemyInfoWidget.addListener(new ScrollTouchListener() { // from class: mobi.sr.game.ui.viewer.EnemyViewer.3
                @Override // mobi.sr.game.ui.utils.ScrollTouchListener
                public void clicked(InputEvent event, float x2, float y2, int button) {
                    EnemyViewer.this.enemyInfoWidgetListener.clicked(enemyInfoWidget);
                }
            });
        } else {
            enemyInfoWidget.setListener(this.enemyInfoWidgetListener);
        }
        CarLinkWidget carLink = CarLinkWidget.newInstance(this, carEntity);
        addActor(carNumber);
        addActor(enemyInfoWidget);
        addActor(carLink);
        info.setCarEntity(carEntity);
        info.setEnemyInfoWidget(enemyInfoWidget);
        info.setCarNumber(carNumber);
        info.setCarLinkWidget(carLink);
        this.enemies.add(info);
    }

    public void showEnemies(List<Enemy> enemies) {
        clearEnemies();
        if (enemies != null && !enemies.isEmpty()) {
            if (enemies.size() == 1) {
                addEnemy(enemies.get(0), 5.55f, 1.0f, 0.0f, false);
            } else if (enemies.size() == 2) {
                addEnemy(enemies.get(0), 3.0f, 1.0f, 0.0f, false);
                addEnemy(enemies.get(1), 8.85f, 1.0f, 0.0f, false);
            } else if (enemies.size() == 3) {
                addEnemy(enemies.get(0), 3.0f, 1.0f, 0.0f, false);
                addEnemy(enemies.get(1), 5.55f, 1.0f, 1.5f, false);
                addEnemy(enemies.get(2), 8.85f, 1.0f, 0.0f, false);
            } else {
                float x = 3.0f;
                float z = 0.0f;
                int size = enemies.size();
                for (int i = 0; i < size; i++) {
                    addEnemy(enemies.get(i), x, 1.0f, z, true);
                    if (i % 2 == 0) {
                        x += 2.2f;
                        z = 1.5f;
                    } else {
                        x += 3.2f;
                        z = 0.0f;
                    }
                }
                computeScrollBounds();
            }
            updateWidgetPositions();
            playNextAnimation();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playNextAnimation() {
        if (this.enemies.size > 0) {
            if (this.animation == null) {
                this.animation = this.enemies.get(0);
                final EnemyInfoWidget enemyInfoWidget = this.animation.getEnemyInfoWidget();
                enemyInfoWidget.addAction(Actions.sequence(Actions.delay(3.0f), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.viewer.EnemyViewer.4
                    @Override // java.lang.Runnable
                    public void run() {
                        enemyInfoWidget.playArrowAnimation(new CompleteHandler() { // from class: mobi.sr.game.ui.viewer.EnemyViewer.4.1
                            @Override // mobi.sr.game.ui.base.CompleteHandler
                            public void onComplete() {
                                EnemyViewer.this.playNextAnimation();
                            }
                        });
                    }
                })));
                return;
            }
            int index = this.enemies.indexOf(this.animation, true);
            if (index != -1 && index < this.enemies.size - 1) {
                this.animation = this.enemies.get(index + 1);
                this.animation.getEnemyInfoWidget().playArrowAnimation(new CompleteHandler() { // from class: mobi.sr.game.ui.viewer.EnemyViewer.5
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        EnemyViewer.this.playNextAnimation();
                    }
                });
            } else {
                this.animation = null;
                playNextAnimation();
            }
        }
    }

    public void showEnemies(UserEnemies enemies) {
        showEnemies(enemies != null ? enemies.getList() : null);
    }

    public void showEnemies(PointsEnemies enemies) {
        showEnemies(enemies != null ? enemies.getList() : null);
    }

    public void showEnemy(Enemy enemy) {
        showEnemies(enemy != null ? Arrays.asList(enemy) : null);
    }

    public void hideEnemies() {
        clearEnemies();
    }

    private void updateWidgetPositions() {
        for (EnemyInfo info : this.enemies) {
            CarBounds bounds = info.carLinkWidget.getBounds();
            info.carNumber.setPosition(bounds.position.x - (info.carNumber.getWidth() * 0.5f), bounds.bottom - info.carNumber.getHeight());
            info.enemyInfoWidget.setPosition(bounds.position.x - (info.enemyInfoWidget.getWidth() * 0.5f), bounds.top);
            info.enemyInfoWidget.setVisible(info.carEntity.isVisible());
            info.carNumber.setVisible(info.carEntity.isVisible());
        }
    }

    private void computeScrollBounds() {
        Array<EnemyInfo> enemies = this.enemies;
        int size = this.enemies.size;
        if (size <= 3) {
            this.isEnableScroll = false;
            this.scrollXMin = 0.0f;
            this.scrollXMax = 0.0f;
            this.scrollX = 0.0f;
            this.scrollVelocity = 0.0f;
            return;
        }
        this.isEnableScroll = true;
        CarEntity e0 = enemies.get(0).getCarEntity();
        CarEntity e2 = enemies.get(2).getCarEntity();
        CarEntity el0 = enemies.get(size - 1).getCarEntity();
        CarEntity el2 = enemies.get(size - 3).getCarEntity();
        this.scrollXMin = (e0.getPosition().x + e2.getPosition().x) * 0.5f;
        this.scrollXMax = (el0.getPosition().x + el2.getPosition().x) * 0.5f;
        this.scrollX = this.scrollXMin;
        this.scrollVelocity = 0.0f;
        getWorldCamera().setWorldCenterX(this.scrollX);
    }

    public void setListener(EnemyViewerListener listener) {
        this.listener = listener;
    }

    public static class EnemyInfo implements Disposable {
        private Enemy enemy;
        private CarEntity carEntity = null;
        private EnemyInfoWidget enemyInfoWidget = null;
        private ScaleContainer<CarNumberWidget> carNumber = null;
        private CarLinkWidget carLinkWidget = null;

        public EnemyInfo(Enemy enemy) {
            this.enemy = enemy;
        }

        public Enemy getEnemy() {
            return this.enemy;
        }

        public CarEntity getCarEntity() {
            return this.carEntity;
        }

        public void setCarEntity(CarEntity carEntity) {
            this.carEntity = carEntity;
        }

        public EnemyInfoWidget getEnemyInfoWidget() {
            return this.enemyInfoWidget;
        }

        public void setEnemyInfoWidget(EnemyInfoWidget enemyInfoWidget) {
            this.enemyInfoWidget = enemyInfoWidget;
        }

        public ScaleContainer<CarNumberWidget> getCarNumber() {
            return this.carNumber;
        }

        public void setCarNumber(ScaleContainer<CarNumberWidget> carNumber) {
            this.carNumber = carNumber;
        }

        public CarLinkWidget getCarLinkWidget() {
            return this.carLinkWidget;
        }

        public void setCarLinkWidget(CarLinkWidget carLinkWidget) {
            this.carLinkWidget = carLinkWidget;
        }

        @Override // com.badlogic.gdx.utils.Disposable
        public void dispose() {
            if (this.carEntity != null) {
                this.carEntity.dispose();
                this.carEntity = null;
            }
            if (this.enemyInfoWidget != null) {
                this.enemyInfoWidget.remove();
                this.enemyInfoWidget.dispose();
                this.enemyInfoWidget = null;
            }
            if (this.carNumber != null) {
                this.carNumber.remove();
            }
            if (this.carLinkWidget != null) {
                this.carLinkWidget.remove();
                this.carLinkWidget = null;
            }
        }
    }
}
