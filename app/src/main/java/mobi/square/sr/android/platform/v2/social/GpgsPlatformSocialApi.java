package mobi.square.sr.android.platform.v2.social;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentSender;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.badlogic.gdx.utils.Disposable;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.games.Games;
import com.google.android.gms.games.Player;
import mobi.square.android.IActivityResultHandler;
import mobi.square.common.social.SocialType;
import mobi.square.sr.android.statistics.GoogleEventsImpl;
import mobi.sr.game.platform.v2.GdxLoginResultHandler;
import mobi.sr.game.platform.v2.PlatformApiConfig;
import mobi.sr.game.platform.v2.PlatformApiErrorCode;
import mobi.sr.game.platform.v2.PlatformApiException;
import mobi.sr.game.platform.v2.social.PlatformSocialApiBase;
import mobi.sr.game.platform.v2.social.SocialData;
import mobi.sr.game.statistics.Statistics;

/* JADX INFO: loaded from: classes2.dex */
public class GpgsPlatformSocialApi extends PlatformSocialApiBase implements GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, IActivityResultHandler, Disposable {
    private Activity activity;
    private GoogleApiClient googleApiClient;

    public GpgsPlatformSocialApi(Activity activity, PlatformApiConfig config) {
        super(SocialType.GPGS, config);
        this.activity = activity;
        GoogleApiClient.Builder builder = new GoogleApiClient.Builder(activity);
        builder.addApi(Games.API);
        builder.addScope(Games.SCOPE_GAMES);
        builder.addConnectionCallbacks(this);
        builder.addOnConnectionFailedListener(this);
        this.googleApiClient = builder.build();
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void login(GdxLoginResultHandler handler) {
        if (startLoginAction(handler)) {
            gpgsLogin();
        }
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void checkValidLoggedIn(SocialData socialData, GdxLoginResultHandler handler) {
        if (startLoginAction(handler)) {
            gpgsCheckValidLoggedIn(socialData);
        }
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isLoggedIn() {
        return this.googleApiClient.isConnected();
    }

    private void gpgsLogin() {
        this.googleApiClient.reconnect();
    }

    private void gpgsCheckValidLoggedIn(SocialData socialData) {
        gpgsLogin();
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void logout() {
        this.googleApiClient.disconnect();
    }

    @Override // com.google.android.gms.common.api.GoogleApiClient.ConnectionCallbacks
    public void onConnected(@Nullable Bundle connectionHint) {
        Player player = Games.Players.getCurrentPlayer(this.googleApiClient);
        SocialData socialData = new SocialData();
        socialData.setSocialType(SocialType.GPGS);
        socialData.setId(player.getPlayerId());
        socialData.setAvatarUrl(player.getHiResImageUrl());
        socialData.setName(player.getName());
        notifyLoginSuccess(socialData);
        GoogleEventsImpl googleEvents = new GoogleEventsImpl(this.googleApiClient);
        Statistics.setGoogleEventsImplementation(googleEvents);
    }

    @Override // com.google.android.gms.common.api.GoogleApiClient.ConnectionCallbacks
    public void onConnectionSuspended(int cause) {
    }

    @Override // com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
        try {
            connectionResult.startResolutionForResult(this.activity, 10002);
        } catch (IntentSender.SendIntentException e) {
            if (getConfig().debug) {
                e.printStackTrace();
            }
            notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.CONNECTION_FAILED));
        }
    }

    @Override // mobi.square.android.IActivityResultHandler
    public boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != 10002) {
            return false;
        }
        if (resultCode == -1) {
            this.googleApiClient.reconnect();
        } else {
            notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.LOGIN_FAILED));
        }
        return true;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        Statistics.setGoogleEventsImplementation(null);
        if (this.googleApiClient != null) {
            this.googleApiClient.disconnect();
            this.googleApiClient = null;
        }
    }
}
