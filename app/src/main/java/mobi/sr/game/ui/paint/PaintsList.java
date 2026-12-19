package mobi.sr.game.ui.paint;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.AbstractInputLine;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.ui.windows.TitleWindowBase;
import mobi.sr.game.ui.windows.YesNoWindow;
import mobi.sr.game.ui.windows.YesNoWindowBase;

/* JADX INFO: loaded from: classes3.dex */
public class PaintsList extends Container {
    private final TextureAtlas atlas;
    private PaintsListListener listener;
    private SRScrollPane pane;
    private Table table = new Table();

    public interface PaintsListListener {
        void deletePaint(long j);

        void paintClicked(long j);

        void renamePaint(long j, String str);

        void sharePaint(long j);

        void unSharePaint(long j);
    }

    private PaintsList(TextureAtlas atlas) {
        this.atlas = atlas;
        Table cap = new Table() { // from class: mobi.sr.game.ui.paint.PaintsList.1
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                PaintsList.this.table.setCullingArea(cullingArea);
            }
        };
        cap.padTop(12.0f).padBottom(12.0f);
        cap.add(this.table).expand().top();
        this.pane = new SRScrollPane(cap);
        this.pane.setFillParent(true);
        addActor(this.pane);
    }

    public static PaintsList newInstance(TextureAtlas atlas) {
        PaintsList instance = new PaintsList(atlas);
        return instance;
    }

    public void setPaints(List<mobi.sr.logic.car.paint.PaintItem> paints) {
        this.table.clear();
        for (mobi.sr.logic.car.paint.PaintItem item : paints) {
            PaintItem paintItem = new PaintItem(item);
            this.table.add(paintItem).padBottom(10.0f).growX().row();
            paintItem.setListener(new PaintItem.PaintItemListener() { // from class: mobi.sr.game.ui.paint.PaintsList.2
                @Override // mobi.sr.game.ui.paint.PaintItem.PaintItemListener
                public void paintClicked(long paintId) {
                    if (PaintsList.this.listener != null) {
                        PaintsList.this.listener.paintClicked(paintId);
                    }
                }

                @Override // mobi.sr.game.ui.paint.PaintItem.PaintItemListener
                public void renameClicked(final long paintId, String oldName) {
                    if (PaintsList.this.listener != null) {
                        final RenameWindow renameWindow = new RenameWindow(SRGame.getInstance().getBaseString("L_APP_TITLE"), SRGame.getInstance().getString("L_RENAME_PAINT", new Object[0]), oldName);
                        renameWindow.setAutoHide(true);
                        renameWindow.setAutoRemove(true);
                        renameWindow.setListener(new RenameWindow.RenameWindowListener() { // from class: mobi.sr.game.ui.paint.PaintsList.2.1
                            @Override // mobi.sr.game.ui.paint.PaintsList.RenameWindow.RenameWindowListener
                            public void rename(String name) {
                                renameWindow.hide();
                                if (name != null && !name.isEmpty()) {
                                    PaintsList.this.listener.renamePaint(paintId, name);
                                }
                            }
                        });
                        if (PaintsList.this.getStage() != null) {
                            renameWindow.showInStage(PaintsList.this.getStage());
                        }
                    }
                }

                @Override // mobi.sr.game.ui.paint.PaintItem.PaintItemListener
                public void deletePaint(final long paintId) {
                    if (PaintsList.this.listener != null) {
                        final YesNoWindow yesNoWindow = new YesNoWindow(SRGame.getInstance().getBaseString("L_APP_TITLE"), SRGame.getInstance().getString("L_DELETE_PAINT_FROM_LIST", new Object[0]));
                        yesNoWindow.setAutoHide(false);
                        yesNoWindow.setAutoRemove(true);
                        yesNoWindow.setListener(new YesNoWindowBase.YesNoWindowListener() { // from class: mobi.sr.game.ui.paint.PaintsList.2.2
                            @Override // mobi.sr.game.ui.windows.YesNoWindowBase.YesNoWindowListener
                            public void yesClicked() {
                                yesNoWindow.hide();
                                PaintsList.this.listener.deletePaint(paintId);
                            }

                            @Override // mobi.sr.game.ui.windows.YesNoWindowBase.YesNoWindowListener
                            public void noClicked() {
                                yesNoWindow.hide();
                            }

                            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                            public void closeClicked() {
                                yesNoWindow.hide();
                            }
                        });
                        if (PaintsList.this.getStage() != null) {
                            yesNoWindow.showInStage(PaintsList.this.getStage());
                        }
                    }
                }

                @Override // mobi.sr.game.ui.paint.PaintItem.PaintItemListener
                public void sharePaint(final long paintId, final boolean shared) {
                    if (PaintsList.this.listener != null) {
                        String text = SRGame.getInstance().getString("L_SHARE_PAINT", new Object[0]);
                        if (shared) {
                            text = SRGame.getInstance().getString("L_UNSHARE_PAINT", new Object[0]);
                        }
                        final YesNoWindow yesNoWindow = new YesNoWindow(SRGame.getInstance().getBaseString("L_APP_TITLE"), text);
                        yesNoWindow.setAutoHide(false);
                        yesNoWindow.setAutoRemove(true);
                        yesNoWindow.setListener(new YesNoWindowBase.YesNoWindowListener() { // from class: mobi.sr.game.ui.paint.PaintsList.2.3
                            @Override // mobi.sr.game.ui.windows.YesNoWindowBase.YesNoWindowListener
                            public void yesClicked() {
                                yesNoWindow.hide();
                                if (shared) {
                                    PaintsList.this.listener.unSharePaint(paintId);
                                } else {
                                    PaintsList.this.listener.sharePaint(paintId);
                                }
                            }

                            @Override // mobi.sr.game.ui.windows.YesNoWindowBase.YesNoWindowListener
                            public void noClicked() {
                                yesNoWindow.hide();
                            }

                            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                            public void closeClicked() {
                                yesNoWindow.hide();
                            }
                        });
                        if (PaintsList.this.getStage() != null) {
                            yesNoWindow.showInStage(PaintsList.this.getStage());
                        }
                    }
                }
            });
        }
    }

    public void setListener(PaintsListListener listener) {
        this.listener = listener;
    }

    public static class RenameWindow extends TitleWindowBase {
        private Table body;
        private RenameInputLine inputLine;
        private RenameWindowListener listener;
        private AdaptiveLabel message;

        public interface RenameWindowListener {
            void rename(String str);
        }

        public RenameWindow(String title, String message, String oldName) {
            super(title);
            AdaptiveLabel.AdaptiveLabelStyle styleMessage = new AdaptiveLabel.AdaptiveLabelStyle();
            styleMessage.font = SRGame.getInstance().getFontTahoma();
            styleMessage.fontColor = Color.WHITE;
            styleMessage.fontSize = 36.0f;
            this.message = AdaptiveLabel.newInstance(message, styleMessage);
            this.message.setAlignment(1);
            this.message.setWrap(true);
            Table root = getRoot();
            this.body = new Table();
            root.add(this.body).grow().row();
            this.inputLine = RenameInputLine.newInstance();
            this.inputLine.setText(oldName);
            this.body.add(this.inputLine).center().padLeft(24.0f).padRight(24.0f).growX().row();
            this.body.add(this.message).center().growX().padLeft(24.0f).padRight(24.0f).padTop(25.0f).row();
            this.inputLine.setListener(new AbstractInputLine.InputLineListener() { // from class: mobi.sr.game.ui.paint.PaintsList.RenameWindow.1
                @Override // mobi.sr.game.ui.AbstractInputLine.InputLineListener
                public void sendClicked(String message2) {
                    if (RenameWindow.this.listener != null) {
                        RenameWindow.this.listener.rename(message2);
                    }
                }
            });
            this.deltaY = 0.9f;
        }

        @Override // mobi.sr.game.ui.windows.WindowBase
        public void hide() {
            super.hide();
            if (getStage() != null) {
                getStage().unfocusAll();
                Gdx.input.setOnscreenKeyboardVisible(false);
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Actor
        public float getHeight() {
            return 400.0f;
        }

        public void setListener(RenameWindowListener listener) {
            this.listener = listener;
        }
    }
}
