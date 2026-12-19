package mobi.sr.game.ui;

import com.badlogic.gdx.utils.Array;
import mobi.sr.game.ui.IAbstractButton;

/* JADX INFO: loaded from: classes3.dex */
public class AbstractGroupButton<T extends IAbstractButton> implements IAbstractGroupButton<T> {
    private boolean isCanUnchecked;
    private Array<T> buttons = new Array<>();
    private T checked = null;
    private UIUtils.ChangeListener<T> listener = null;
    private int bId = 0;

    public AbstractGroupButton(boolean isCanUnchecked) {
        this.isCanUnchecked = isCanUnchecked;
    }

    @Override // mobi.sr.game.ui.IAbstractGroupButton
    public void addButton(T button) {
        if (button == null) {
            throw new IllegalArgumentException("button cannot be null");
        }
        if (this.buttons.contains(button, false)) {
            throw new IllegalArgumentException("group already cotains button");
        }
        int i = this.bId;
        this.bId = i + 1;
        button.setBId(i);
        this.buttons.add(button);
        button.setGroup(this);
        if (!this.isCanUnchecked && this.buttons.size == 1) {
            setChecked(button, true);
        } else if (button.isChecked()) {
            setChecked(button);
        }
    }

    private int findButtonByBId(int bid) {
        int size = this.buttons.size;
        if (bid >= 0 && bid < this.buttons.size) {
            IAbstractButton button = this.buttons.get(bid);
            if (button.getBId() == bid) {
                return bid;
            }
        }
        for (int i = 0; i < size; i++) {
            IAbstractButton button2 = this.buttons.get(i);
            if (button2.getBId() == bid) {
                return i;
            }
        }
        return -1;
    }

    private T find(int bid) {
        int index = findButtonByBId(bid);
        if (index != -1) {
            return this.buttons.get(index);
        }
        return null;
    }

    @Override // mobi.sr.game.ui.IAbstractGroupButton
    public void removeButton(T button) {
        int index = findButtonByBId(button.getBId());
        if (index == -1) {
            throw new IllegalArgumentException("group don't cotains button");
        }
        this.buttons.removeIndex(index);
        if (button.isChecked()) {
            if (!this.isCanUnchecked && this.buttons.size > 0) {
                if (index == 0) {
                    this.buttons.get(0).setChecked(true);
                    return;
                } else {
                    this.buttons.get(index - 1).setChecked(true);
                    return;
                }
            }
            if (this.listener != null) {
                this.listener.onChanged(null);
            }
        }
    }

    public Array<T> getButtons() {
        return this.buttons;
    }

    @Override // mobi.sr.game.ui.IAbstractGroupButton
    public T getChecked() {
        return this.checked;
    }

    @Override // mobi.sr.game.ui.IAbstractGroupButton
    public void setChecked(T button) {
        setChecked(button, true);
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$UnknownArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    @Override // mobi.sr.game.ui.IAbstractGroupButton
    public void setChecked(T t, boolean z) {
        if (getChecked() == null || !getChecked().equals(t)) {
            T t2 = null;
            if (t != null && (t2 = (T) find(t.getBId())) == null) {
                throw new IllegalArgumentException("group don't contains object");
            }
            if (this.checked != null) {
                T t3 = this.checked;
                this.checked = null;
                if (t3 != null && t3.isChecked()) {
                    t3.setChecked(false);
                }
            }
            this.checked = t2;
            if (this.listener != null) {
                this.listener.onChanged(t2);
            }
            if (t2 != null && !t2.isChecked()) {
                t2.setChecked(true);
            }
        }
    }

    public void clear() {
        for (int i = 0; i < this.buttons.size; i++) {
            this.buttons.get(i).setGroup(null);
        }
        this.buttons.clear();
        this.bId = 0;
        this.checked = null;
    }

    @Override // mobi.sr.game.ui.IAbstractGroupButton
    public void setListener(UIUtils.ChangeListener<T> listener) {
        this.listener = listener;
    }

    @Override // mobi.sr.game.ui.IAbstractGroupButton
    public UIUtils.ChangeListener<T> getListener() {
        return this.listener;
    }

    public boolean isEmpty() {
        return this.buttons.size == 0;
    }
}
