package mobi.sr.game.ui.help;

/* JADX INFO: loaded from: classes3.dex */
public class BasicHelpData implements HelpData {
    private String text;
    private String title;

    public BasicHelpData(String title, String text) {
        this.title = title;
        this.text = text;
    }

    @Override // mobi.sr.game.ui.help.HelpData
    public String getTitle() {
        return this.title;
    }

    @Override // mobi.sr.game.ui.help.HelpData
    public String getText() {
        return this.text;
    }
}
