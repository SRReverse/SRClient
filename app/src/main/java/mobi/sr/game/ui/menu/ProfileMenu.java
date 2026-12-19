package mobi.sr.game.ui.menu;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Disableable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.SRGame;
import mobi.sr.game.event.BooleanSettingChangedEvent;
import mobi.sr.game.event.SettingChangedEvent;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.Avatar;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.SwitchButton;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.user.User;
import mobi.sr.logic.user.UserInfo;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class ProfileMenu extends MenuBase implements Disposable {
    private Image background;
    private ProfileMenuListener listener;
    private LogoutOption logoutOption;
    private ProfileInfo profileInfo;
    private Table root;
    private SwitchOption switchOptionAccelerometer;
    private SwitchOption switchOptionEffects;
    private SwitchOption switchOptionFluctuation;
    private SwitchOption switchOptionKeepScreenOn;
    private SwitchOption switchOptionMusic;
    private SwitchOption switchOptionSound;
    private SwitchOption switchOptionTiresSound;

    public static abstract class ProfileMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void closeClicked();

        public abstract void logoutClicked();
    }

    public ProfileMenu(GameStage stage) {
        super(stage, false);
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setRegion(atlasCommon.findRegion("menu_bg_blue"));
        addActor(this.background);
        this.background.toBack();
        this.root = new Table();
        this.profileInfo = ProfileInfo.newInstance();
        this.root.add(this.profileInfo).growX().row();
        Table optTable = new Table();
        this.switchOptionSound = SwitchOption.newInstance(SRGame.getInstance().getString("L_PROFILE_MENU_SOUND", new Object[0]));
        this.switchOptionMusic = SwitchOption.newInstance(SRGame.getInstance().getString("L_PROFILE_MENU_MUSIC", new Object[0]));
        this.switchOptionEffects = SwitchOption.newInstance(SRGame.getInstance().getString("L_PROFILE_MENU_EFFECTS", new Object[0]));
        this.switchOptionTiresSound = SwitchOption.newInstance(SRGame.getInstance().getString("L_PROFILE_MENU_TIRES_SOUND", new Object[0]));
        this.switchOptionFluctuation = SwitchOption.newInstance(SRGame.getInstance().getString("L_PROFILE_MENU_FLUCTUATION", new Object[0]));
        this.switchOptionAccelerometer = SwitchOption.newInstance(SRGame.getInstance().getString("L_PROFILE_MENU_ACCELEROMETER", new Object[0]));
        this.switchOptionKeepScreenOn = SwitchOption.newInstance(SRGame.getInstance().getString("L_PROFILE_MENU_KEEP_SCREEN_ON", new Object[0]));
        optTable.setBackground(new NinePatchDrawable(atlasCommon.createPatch("profile_info_bg")));
        optTable.add(this.switchOptionSound).width(800.0f).left();
        optTable.add(this.switchOptionFluctuation).width(850.0f).left().padLeft(10.0f).expandX().row();
        optTable.add(this.switchOptionMusic).width(800.0f).left();
        optTable.add(this.switchOptionAccelerometer).width(850.0f).left().padLeft(10.0f).expandX().row();
        optTable.add(this.switchOptionTiresSound).width(800.0f).left();
        if (SRGame.getInstance().getPlatformApi().getPlatformSystemApi().isKeepScreenOnAvailable()) {
            optTable.add(this.switchOptionKeepScreenOn).width(850.0f).left().padLeft(10.0f).expandX().row();
        } else {
            optTable.add().expandX().row();
        }
        optTable.add(this.switchOptionEffects).width(800.0f).left();
        optTable.add().expandX().row();
        this.root.add(optTable).expand().left().row();
        this.logoutOption = LogoutOption.newInstance();
        this.root.add(this.logoutOption).growX();
        addActor(this.root);
        this.switchOptionSound.setSwitched(SRGame.getInstance().isEnableSound());
        this.switchOptionMusic.setSwitched(SRGame.getInstance().isEnableMusic());
        this.switchOptionEffects.setSwitched(SRGame.getInstance().isEffects());
        this.switchOptionTiresSound.setSwitched(SRGame.getInstance().isTiresSound());
        this.switchOptionFluctuation.setSwitched(SRGame.getInstance().isCameraFluctuationEnabled());
        this.switchOptionAccelerometer.setSwitched(SRGame.getInstance().isAccelerometerEnabled());
        this.switchOptionKeepScreenOn.setSwitched(SRGame.getInstance().isKeepScreenOn());
        addListeners();
    }

    private void addListeners() {
        this.switchOptionSound.setListener(new SwitchOption.SwitchOptionListener() { // from class: mobi.sr.game.ui.menu.ProfileMenu.1
            @Override // mobi.sr.game.ui.menu.ProfileMenu.SwitchOption.SwitchOptionListener
            public void changed(SwitchOption sender) {
                SRGame.getInstance().setEnableSound(sender.isSwitched());
            }
        });
        this.switchOptionMusic.setListener(new SwitchOption.SwitchOptionListener() { // from class: mobi.sr.game.ui.menu.ProfileMenu.2
            @Override // mobi.sr.game.ui.menu.ProfileMenu.SwitchOption.SwitchOptionListener
            public void changed(SwitchOption sender) {
                SRGame.getInstance().setEnableMusic(sender.isSwitched());
                ProfileMenu.this.post(new BooleanSettingChangedEvent(SettingChangedEvent.Setting.ENABLE_MUSIC, Boolean.valueOf(sender.isSwitched())));
            }
        });
        this.switchOptionEffects.setListener(new SwitchOption.SwitchOptionListener() { // from class: mobi.sr.game.ui.menu.ProfileMenu.3
            @Override // mobi.sr.game.ui.menu.ProfileMenu.SwitchOption.SwitchOptionListener
            public void changed(SwitchOption sender) {
                SRGame.getInstance().setEffects(sender.isSwitched());
                ProfileMenu.this.post(new BooleanSettingChangedEvent(SettingChangedEvent.Setting.ENABLE_EFFECTS, Boolean.valueOf(sender.isSwitched())));
            }
        });
        this.switchOptionTiresSound.setListener(new SwitchOption.SwitchOptionListener() { // from class: mobi.sr.game.ui.menu.ProfileMenu.4
            @Override // mobi.sr.game.ui.menu.ProfileMenu.SwitchOption.SwitchOptionListener
            public void changed(SwitchOption sender) {
                SRGame.getInstance().setTiresSound(sender.isSwitched());
                ProfileMenu.this.post(new BooleanSettingChangedEvent(SettingChangedEvent.Setting.ENABLE_TIRES_SOUNDS, Boolean.valueOf(sender.isSwitched())));
            }
        });
        this.switchOptionFluctuation.setListener(new SwitchOption.SwitchOptionListener() { // from class: mobi.sr.game.ui.menu.ProfileMenu.5
            @Override // mobi.sr.game.ui.menu.ProfileMenu.SwitchOption.SwitchOptionListener
            public void changed(SwitchOption sender) {
                SRGame.getInstance().setCameraFluctuationEnabled(sender.isSwitched());
                ProfileMenu.this.post(new BooleanSettingChangedEvent(SettingChangedEvent.Setting.ENABLE_CAMERA_FLUCTUATION, Boolean.valueOf(sender.isSwitched())));
            }
        });
        this.switchOptionAccelerometer.setListener(new SwitchOption.SwitchOptionListener() { // from class: mobi.sr.game.ui.menu.ProfileMenu.6
            @Override // mobi.sr.game.ui.menu.ProfileMenu.SwitchOption.SwitchOptionListener
            public void changed(SwitchOption sender) {
                SRGame.getInstance().setAccelerometerEnabled(sender.isSwitched());
                ProfileMenu.this.post(new BooleanSettingChangedEvent(SettingChangedEvent.Setting.USE_ACCELEROMETER, Boolean.valueOf(sender.isSwitched())));
            }
        });
        this.switchOptionKeepScreenOn.setListener(new SwitchOption.SwitchOptionListener() { // from class: mobi.sr.game.ui.menu.ProfileMenu.7
            @Override // mobi.sr.game.ui.menu.ProfileMenu.SwitchOption.SwitchOptionListener
            public void changed(SwitchOption sender) {
                SRGame.getInstance().setKeepScreenOn(sender.isSwitched());
                ProfileMenu.this.post(new BooleanSettingChangedEvent(SettingChangedEvent.Setting.KEEP_SCREEN_ON, Boolean.valueOf(sender.isSwitched())));
            }
        });
        this.logoutOption.setListener(new LogoutOption.LogoutOptionListener() { // from class: mobi.sr.game.ui.menu.ProfileMenu.8
            @Override // mobi.sr.game.ui.menu.ProfileMenu.LogoutOption.LogoutOptionListener
            public void logoutClicked() {
                if (ProfileMenu.this.listener != null) {
                    ProfileMenu.this.listener.logoutClicked();
                }
            }

            @Override // mobi.sr.game.ui.menu.ProfileMenu.LogoutOption.LogoutOptionListener
            public void closeClicked() {
                if (ProfileMenu.this.listener != null) {
                    ProfileMenu.this.listener.closeClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.background.setAlpha(0.0f);
        this.root.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.root.setSize(width - 64.0f, height - 64.0f);
        this.root.setPosition(32.0f, 32.0f);
        this.background.addAction(transparent000Action());
        this.root.addAction(transparent000Action());
        updateWidget();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        this.background.addAction(transparent100Action());
        this.root.addAction(transparent100Action());
    }

    public void onNewLevel(int newLevel) {
        this.profileInfo.updateLevel(newLevel);
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        User user = SRGame.getInstance().getUser();
        this.profileInfo.updateWidget(user);
    }

    public void setListener(ProfileMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.profileInfo.dispose();
    }

    public static class ProfileInfo extends Container implements Disposable {
        private Avatar avatar;
        private AdaptiveLabel labelId;
        private AdaptiveLabel labelLevel;
        private AdaptiveLabel labelName;
        private SRButton langEN;
        private SRButton langRU;
        private Table root;
        private Table table;

        private ProfileInfo() {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            this.avatar = new Avatar();
            this.avatar.setMask(atlasCommon.findRegion("avatar_mask"));
            AdaptiveLabel.AdaptiveLabelStyle styleLabel = new AdaptiveLabel.AdaptiveLabelStyle();
            styleLabel.font = fontTahoma;
            styleLabel.fontColor = Color.WHITE;
            styleLabel.fontSize = 42.0f;
            AdaptiveLabel.AdaptiveLabelStyle styleGray = new AdaptiveLabel.AdaptiveLabelStyle();
            styleGray.font = fontTahoma;
            styleGray.fontColor = Color.GRAY;
            styleGray.fontSize = 28.0f;
            this.labelName = AdaptiveLabel.newInstance(styleLabel);
            this.labelId = AdaptiveLabel.newInstance(styleGray);
            this.labelLevel = AdaptiveLabel.newInstance(styleLabel);
            this.table = new Table();
            this.table.add(this.labelName).expand().left().top().row();
            this.table.add(this.labelId).expand().padTop(10.0f).left().top().row();
            this.table.add(this.labelLevel).expand().padTop(16.0f).left().top();
            this.root = new Table();
            this.root.setFillParent(true);
            this.root.add(this.avatar).top();
            this.root.add(this.table).padLeft(16.0f).top().growX();
            TextureAtlas baseAtlas = SRGame.getInstance().getAtlasBase();
            Button.ButtonStyle ruStyle = new Button.ButtonStyle();
            ruStyle.disabled = new TextureRegionDrawable(baseAtlas.findRegion("button_RU_disabled"));
            ruStyle.up = new TextureRegionDrawable(baseAtlas.findRegion("button_RU_checked"));
            ruStyle.down = new TextureRegionDrawable(baseAtlas.findRegion("button_RU_checked"));
            ruStyle.checked = new TextureRegionDrawable(baseAtlas.findRegion("button_RU"));
            this.langRU = SRButton.newInstance(ruStyle);
            Button.ButtonStyle enStyle = new Button.ButtonStyle();
            enStyle.disabled = new TextureRegionDrawable(baseAtlas.findRegion("button_EN_disabled"));
            enStyle.up = new TextureRegionDrawable(baseAtlas.findRegion("button_EN_checked"));
            enStyle.down = new TextureRegionDrawable(baseAtlas.findRegion("button_EN_checked"));
            enStyle.checked = new TextureRegionDrawable(baseAtlas.findRegion("button_EN"));
            this.langEN = SRButton.newInstance(enStyle);
            this.root.add(this.langRU);
            this.root.add(this.langEN);
            addActor(this.root);
            addListeners();
        }

        private void addListeners() {
            this.langRU.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.ProfileMenu.ProfileInfo.1
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1) {
                        SRGame.getInstance().changeLang("RU");
                        SRGame.getInstance().updateLang();
                        SRGame.getInstance().unloadCurrentScreen();
                        SRGame.getInstance().loadGame();
                    }
                }
            });
            this.langEN.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.ProfileMenu.ProfileInfo.2
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1) {
                        SRGame.getInstance().changeLang("EN");
                        SRGame.getInstance().updateLang();
                        SRGame.getInstance().unloadCurrentScreen();
                        SRGame.getInstance().loadGame();
                    }
                }
            });
        }

        public static ProfileInfo newInstance() {
            ProfileInfo instance = new ProfileInfo();
            return instance;
        }

        public void updateWidget(User user) {
            if (user != null) {
                UserInfo userInfo = user.getInfo();
                if (userInfo != null) {
                    this.avatar.setAvatar(userInfo);
                    this.labelName.setText(userInfo.getName());
                    this.labelId.setText(SRGame.getInstance().getString("L_USER_ID", new Object[0]) + StringUtils.SPACE + userInfo.getId());
                } else {
                    this.avatar.setEmpty();
                    this.labelName.setFormatText("userId: %d", Long.valueOf(user.getId()));
                }
                updateLevel(user.getLevel());
            } else {
                this.avatar.setEmpty();
                this.labelName.setEmptyText();
                this.labelLevel.setEmptyText();
                this.labelId.setEmptyText();
            }
            String lng = SRGame.getInstance().getLang();
            if (lng.equals("RU")) {
                this.langRU.setChecked(true);
                this.langEN.setChecked(false);
            } else {
                this.langRU.setChecked(false);
                this.langEN.setChecked(true);
            }
        }

        public void updateLevel(int level) {
            this.labelLevel.setFormatText(SRGame.getInstance().getString("L_PROFILE_MENU_USER_LEVEL", new Object[0]), Integer.valueOf(level));
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }

        @Override // com.badlogic.gdx.utils.Disposable
        public void dispose() {
            this.avatar.dispose();
        }
    }

    public static class SwitchOption extends Container implements Disableable {
        private SwitchButton button;
        private AdaptiveLabel labelName;
        private SwitchOptionListener listener;
        private Table root;

        public interface SwitchOptionListener {
            void changed(SwitchOption switchOption);
        }

        private SwitchOption(String name) {
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            AdaptiveLabel.AdaptiveLabelStyle styleName = new AdaptiveLabel.AdaptiveLabelStyle();
            styleName.font = fontTahoma;
            styleName.fontColor = Color.WHITE;
            styleName.fontSize = 48.0f;
            this.labelName = AdaptiveLabel.newInstance(name, styleName);
            this.button = SwitchButton.newInstance();
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            this.root.add(this.labelName).expand().padLeft(12.0f).left();
            this.root.add(this.button).padLeft(32.0f).row();
            addListeners();
        }

        private void addListeners() {
            this.button.addListener(new ChangeListener() { // from class: mobi.sr.game.ui.menu.ProfileMenu.SwitchOption.1
                @Override // com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
                public void changed(ChangeListener.ChangeEvent event, Actor actor) {
                    if (SwitchOption.this.listener != null) {
                        SwitchOption.this.listener.changed(SwitchOption.this);
                    }
                }
            });
        }

        public static SwitchOption newInstance(String name) {
            SwitchOption instance = new SwitchOption(name);
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }

        public void setSwitched(boolean switched) {
            this.button.setSwitched(switched);
        }

        public boolean isSwitched() {
            return this.button.isSwitched();
        }

        public void setListener(SwitchOptionListener listener) {
            this.listener = listener;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
        public boolean isDisabled() {
            return this.button.isDisabled();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
        public void setDisabled(boolean isDisabled) {
            this.button.setDisabled(isDisabled);
        }
    }

    public static class LogoutOption extends Container {
        private SRTextButton button;
        private SRTextButton close;
        private AdaptiveLabel labelName;
        private LogoutOptionListener listener;
        private Table root;

        public interface LogoutOptionListener {
            void closeClicked();

            void logoutClicked();
        }

        private LogoutOption() {
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            AdaptiveLabel.AdaptiveLabelStyle styleName = new AdaptiveLabel.AdaptiveLabelStyle();
            styleName.font = fontTahoma;
            styleName.fontColor = Color.WHITE;
            styleName.fontSize = 32.0f;
            this.labelName = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_PROFILE_MENU_LOGOUT_LABEL", new Object[0]), styleName);
            this.button = SRTextButton.newButton(SRTextButton.ButtonColor.RED, SRGame.getInstance().getString("L_PROFILE_MENU_LOGOUT_BUTTON", new Object[0]));
            this.close = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_PROFILE_MENU_CLOSE_BUTTON", new Object[0]));
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            this.root.add(this.labelName).padLeft(12.0f).padBottom(10.0f);
            this.root.add().growX().row();
            this.root.add(this.button).left();
            this.root.add(this.close).expandX().right();
            addListeners();
        }

        private void addListeners() {
            this.button.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.ProfileMenu.LogoutOption.1
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && LogoutOption.this.listener != null) {
                        LogoutOption.this.listener.logoutClicked();
                    }
                }
            });
            this.close.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.ProfileMenu.LogoutOption.2
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && LogoutOption.this.listener != null) {
                        LogoutOption.this.listener.closeClicked();
                    }
                }
            });
        }

        public static LogoutOption newInstance() {
            LogoutOption instance = new LogoutOption();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }

        public void setListener(LogoutOptionListener listener) {
            this.listener = listener;
        }
    }
}
