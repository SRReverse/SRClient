package mobi.sr.game.ui.garage.friend;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.SRGame;
import mobi.sr.game.platform.v2.GdxPlatformActionHandler;
import mobi.sr.game.platform.v2.PlatformApiException;
import mobi.sr.game.platform.v2.social.IPlatformSocialApi;
import mobi.sr.game.platform.v2.social.SocialUser;
import mobi.sr.game.ui.Avatar;
import mobi.sr.game.ui.LoadingCircleWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.AdaptiveScaleContainer;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.IActionResultHandler;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class FriendWidget extends BackgroundTable implements Disposable {
    private Avatar avatar;
    private SRTextButton buttonInvite;
    private AdaptiveScaleContainer containerLabelName;
    private AdaptiveLabel labelInvited;
    private AdaptiveLabel labelName;
    private FriendWidgetListener listener;
    private LoadingCircleWidget loadingCircleWidget;
    private SocialUser socialUser;
    private Stack stack;
    private Table table;
    private Table userInfoTable;

    public interface FriendWidgetListener {
        void onFailureInvite(FriendWidget friendWidget, PlatformApiException platformApiException);
    }

    private FriendWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        setPatch(atlasGarage.createPatch("friend_widget_bg"));
        this.avatar = Avatar.newInstance();
        this.avatar.setMask(atlasCommon.findRegion("avatar_mask"));
        AdaptiveLabel.AdaptiveLabelStyle styleName = new AdaptiveLabel.AdaptiveLabelStyle();
        styleName.font = fontTahoma;
        styleName.fontColor = Color.WHITE;
        styleName.fontSize = 48.0f;
        this.labelName = AdaptiveLabel.newInstance(styleName);
        this.containerLabelName = new AdaptiveScaleContainer(this.labelName);
        this.containerLabelName.setAlign(8);
        this.userInfoTable = new Table();
        this.userInfoTable.add(this.containerLabelName).prefWidth(0.0f).growX().row();
        this.userInfoTable.add().expand().row();
        this.stack = new Stack();
        this.buttonInvite = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_FRIEND_WIDGET_INVITE", new Object[0]), 24.0f);
        this.loadingCircleWidget = LoadingCircleWidget.newInstance(false);
        this.loadingCircleWidget.setCircleSize(48.0f);
        this.loadingCircleWidget.pack();
        this.loadingCircleWidget.setVisible(false);
        AdaptiveLabel.AdaptiveLabelStyle styleInvited = new AdaptiveLabel.AdaptiveLabelStyle();
        styleInvited.font = fontTahoma;
        styleInvited.fontColor = Color.WHITE;
        styleInvited.fontSize = 48.0f;
        this.labelInvited = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_FRIEND_WIDGET_INVITED", new Object[0]), styleInvited);
        this.labelInvited.setVisible(false);
        this.labelInvited.setAlignment(1);
        this.stack.add(this.buttonInvite);
        this.stack.add(this.loadingCircleWidget);
        this.stack.add(this.labelInvited);
        this.table = new Table();
        this.table.add(this.stack).row();
        Table root = getRoot();
        root.padLeft(12.0f).padRight(12.0f);
        root.add(this.avatar).padLeft(10.0f).padTop(8.0f);
        root.add(this.userInfoTable).padLeft(12.0f).padTop(12.0f).padBottom(12.0f).padRight(12.0f).grow();
        root.add(this.table).padRight(10.0f);
        addListeners();
    }

    private void addListeners() {
        this.buttonInvite.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.friend.FriendWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    FriendWidget.this.inviteClicked();
                }
            }
        });
    }

    public static FriendWidget newInstance() {
        FriendWidget instance = new FriendWidget();
        return instance;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void inviteClicked() {
        final SocialUser socialUser = getSocialUser();
        if (socialUser != null && socialUser.getId() != null && socialUser.getSocialType() != null) {
            this.buttonInvite.setVisible(false);
            this.loadingCircleWidget.setVisible(true);
            this.labelInvited.setVisible(false);
            IPlatformSocialApi platformSocialApi = SRGame.getInstance().getPlatformSocialApi();
            if (platformSocialApi != null && platformSocialApi.isAvailableInviteFriend()) {
                platformSocialApi.inviteFriend(this.socialUser, SRGame.getInstance().getString("L_SOCIAL_INVITE", new Object[0]), new GdxPlatformActionHandler<>(new IActionResultHandler<String, PlatformApiException>() { // from class: mobi.sr.game.ui.garage.friend.FriendWidget.2
                    @Override // mobi.sr.game.utils.IActionResultHandler
                    public void onSuccess(String result) {
                        FriendWidget.this.buttonInvite.setVisible(false);
                        FriendWidget.this.loadingCircleWidget.setVisible(false);
                        FriendWidget.this.labelInvited.setVisible(true);
                        SRGame.getInstance().getController().socialUserInvited(socialUser.getSocialType(), socialUser.getId(), result);
                    }

                    @Override // mobi.sr.game.utils.IActionResultHandler
                    public void onFailure(PlatformApiException error) {
                        if (FriendWidget.this.getSocialUser() == socialUser) {
                            FriendWidget.this.buttonInvite.setVisible(true);
                            FriendWidget.this.loadingCircleWidget.setVisible(false);
                            FriendWidget.this.labelInvited.setVisible(false);
                            if (FriendWidget.this.listener != null) {
                                FriendWidget.this.listener.onFailureInvite(FriendWidget.this, error);
                            }
                        }
                    }

                    @Override // mobi.sr.game.utils.IActionResultHandler
                    public void onCancel() {
                        if (FriendWidget.this.getSocialUser() == socialUser) {
                            FriendWidget.this.buttonInvite.setVisible(true);
                            FriendWidget.this.loadingCircleWidget.setVisible(false);
                            FriendWidget.this.labelInvited.setVisible(false);
                        }
                    }
                }));
            }
        }
    }

    public SocialUser getSocialUser() {
        return this.socialUser;
    }

    public void setSocialUser(SocialUser socialUser) {
        this.socialUser = socialUser;
        if (socialUser != null) {
            SRGame.getInstance().getUser().getId();
            this.avatar.setAvatar(socialUser.getAvatarUrl());
            this.labelName.setText(socialUser.getName());
            this.table.setVisible(true);
            this.buttonInvite.setVisible(true);
            this.loadingCircleWidget.setVisible(false);
            this.labelInvited.setVisible(false);
            return;
        }
        this.avatar.setEmpty();
        this.table.setVisible(false);
        this.buttonInvite.setVisible(false);
        this.loadingCircleWidget.setVisible(false);
        this.labelInvited.setVisible(false);
    }

    public void setListener(FriendWidgetListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.avatar.dispose();
    }
}
