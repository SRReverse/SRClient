package mobi.sr.game.ui;

/* JADX INFO: loaded from: classes3.dex */
public final class AbstractButton implements IAbstractButton {
    private boolean checked = false;
    private IAbstractGroupButton group = null;
    private UIUtils.ChangeListener<IAbstractButton> listener = null;
    private int bId = -1;

    @Override // mobi.sr.game.ui.IAbstractButton
    public void setChecked(boolean checked) {
        setChecked(checked, true);
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public void setChecked(boolean checked, boolean notify) {
        if (this.checked != checked) {
            this.checked = checked;
            if (notify && this.listener != null) {
                this.listener.onChanged(this);
            }
        }
        if (checked && this.group != null) {
            if (this.group.getChecked() == null || !this.group.getChecked().buttonEquals(this)) {
                this.group.setChecked(this, notify);
            }
        }
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public boolean isChecked() {
        return this.checked;
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public void setGroup(IAbstractGroupButton group) {
        if (this.group != null && this.group != group && group != null) {
            this.group.removeButton(this);
        }
        this.group = group;
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public IAbstractGroupButton getGroup() {
        return this.group;
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public void setListener(UIUtils.ChangeListener<IAbstractButton> listener) {
        this.listener = listener;
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public UIUtils.ChangeListener<IAbstractButton> getListener() {
        return this.listener;
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public int getBId() {
        return this.bId;
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public void setBId(int bId) {
        this.bId = bId;
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public boolean buttonEquals(IAbstractButton obj) {
        return obj != null && this.bId == obj.getBId();
    }
}
