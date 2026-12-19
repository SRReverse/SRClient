package mobi.sr.game.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.ui.frame.ToolsFrame;
import mobi.sr.logic.items.base.BaseTools;
import mobi.sr.logic.items.wrappers.Tools;

/* JADX INFO: loaded from: classes3.dex */
public class ToolsFrameDescription extends Table {
    private ToolsFrame frame;
    private ToolsFrameDescriptionListener listener;
    private Table tableFrame = new Table();
    private ToolsDescriptionWidget toolsDescriptionWidget = ToolsDescriptionWidget.newInstance();

    public interface ToolsFrameDescriptionListener {
        void changed(ToolsFrameDescription toolsFrameDescription);
    }

    public ToolsFrameDescription(boolean flip) {
        if (flip) {
            add(this.toolsDescriptionWidget).padRight(24.0f).grow();
            add(this.tableFrame);
        } else {
            add(this.tableFrame);
            add(this.toolsDescriptionWidget).padLeft(24.0f).grow();
        }
        this.frame = ToolsFrame.newInstance();
        this.frame.setVisibleStroke(true);
        this.tableFrame.add(this.frame).size(300.0f).row();
        addListeners();
    }

    private void addListeners() {
        this.frame.setListener(new ToolsFrame.ToolsFrameListener() { // from class: mobi.sr.game.ui.ToolsFrameDescription.1
            @Override // mobi.sr.game.ui.frame.ToolsFrame.ToolsFrameListener
            public void changed(ToolsFrame sender) {
                ToolsFrameDescription.this.updateWidget();
                if (ToolsFrameDescription.this.listener != null) {
                    ToolsFrameDescription.this.listener.changed(ToolsFrameDescription.this);
                }
            }
        });
    }

    public static ToolsFrameDescription newInstance() {
        return newInstance(false);
    }

    public static ToolsFrameDescription newInstance(boolean flip) {
        ToolsFrameDescription instance = new ToolsFrameDescription(flip);
        instance.setWidth(780.0f);
        instance.setHeight(instance.getPrefHeight());
        return instance;
    }

    public void updateWidget() {
        BaseTools baseTools = this.frame.getBaseTools();
        this.toolsDescriptionWidget.setBaseTools(baseTools);
        this.toolsDescriptionWidget.updateWidget();
    }

    public BaseTools getBaseTools() {
        return this.frame.getBaseTools();
    }

    public Tools getTools() {
        return this.frame.getTools();
    }

    public ToolsWidget getToolsWidget() {
        return this.frame.getToolsWidget();
    }

    public void setToolsWidget(ToolsWidget widget) {
        this.frame.setToolsWidget(widget);
    }

    public ToolsFrame getFrame() {
        return this.frame;
    }

    public void setListener(ToolsFrameDescriptionListener listener) {
        this.listener = listener;
    }
}
