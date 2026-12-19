package mobi.sr.game.utils.observer;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class Observable implements IObservable {
    private List<IObserver> observers = new ArrayList();

    @Override // mobi.sr.game.utils.observer.IObservable
    public void addObserver(IObserver observer) {
        this.observers.add(observer);
    }

    @Override // mobi.sr.game.utils.observer.IObservable
    public void removeObserver(IObserver observer) {
        this.observers.remove(observer);
    }

    public void notifyEvent(Object sender) {
        notifyEvent(sender, 0);
    }

    @Override // mobi.sr.game.utils.observer.IObservable
    public void notifyEvent(Object sender, int event, Object... params) {
        for (IObserver observer : this.observers) {
            observer.onEvent(sender, event, params);
        }
    }

    public void notifyEvent(Object sender, int event) {
        for (IObserver observer : this.observers) {
            observer.onEvent(sender, event, new Object[0]);
        }
    }

    public void removeAllObservers() {
        this.observers.clear();
    }

    public static String findEventName(Class<?> clazz, int event) {
        String name = null;
        if (clazz != null) {
            for (Field field : clazz.getFields()) {
                try {
                    field.setAccessible(true);
                    if (field.isAccessible() && Modifier.isStatic(field.getModifiers()) && Modifier.isFinal(field.getModifiers()) && field.getType() == Integer.TYPE && field.getName().startsWith("EVENT_") && field.getInt(null) == event) {
                        name = field.getName();
                        break;
                    }
                } catch (IllegalAccessException e) {
                } catch (IllegalArgumentException e2) {
                }
            }
        }
        return name;
    }
}
