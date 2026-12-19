package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

/* JADX INFO: loaded from: classes3.dex */
public class PatchFrame extends Container {
    private Image bottom;
    protected final Container container;
    private Image left;
    private Image leftBottom;
    private Image right;
    private Image rightBottom;
    private Image rightTop;
    private Table root;
    private Image top;
    private Image leftTop = new Image();

    public PatchFrame(TextureRegion leftTop, TextureRegion leftBottom, TextureRegion rightTop, TextureRegion rightBottom, TextureRegion left, TextureRegion right, TextureRegion top, TextureRegion bottom) {
        this.leftTop.setRegion(leftTop);
        this.leftBottom = new Image();
        this.leftBottom.setRegion(leftBottom);
        this.rightTop = new Image();
        this.rightTop.setRegion(rightTop);
        this.rightBottom = new Image();
        this.rightBottom.setRegion(rightBottom);
        this.left = new Image();
        this.left.setRegion(left);
        this.right = new Image();
        this.right.setRegion(right);
        this.top = new Image();
        this.top.setRegion(top);
        this.bottom = new Image();
        this.bottom.setRegion(bottom);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.container = new Container();
        Table t = this.root;
        t.add(this.leftTop).size(this.leftTop.getPrefWidth(), this.leftTop.getPrefHeight());
        t.add(this.top).top().growX();
        t.add(this.rightTop).size(this.rightTop.getPrefWidth(), this.rightTop.getPrefHeight()).row();
        t.add(this.left).left().growY();
        t.add(this.container).grow();
        t.add(this.right).right().growY().row();
        t.add(this.leftBottom).size(this.leftBottom.getPrefWidth(), this.leftBottom.getPrefHeight());
        t.add(this.bottom).bottom().growX();
        t.add(this.rightBottom).size(this.rightBottom.getPrefWidth(), this.rightBottom.getPrefHeight()).row();
    }

    public static PatchFrame newInstance(TextureRegion leftTop, TextureRegion leftBottom, TextureRegion rightTop, TextureRegion rightBottom, TextureRegion left, TextureRegion right, TextureRegion top, TextureRegion bottom) {
        PatchFrame instance = new PatchFrame(leftTop, leftBottom, rightTop, rightBottom, left, right, top, bottom);
        return instance;
    }

    public void addToContainer(Actor actor) {
        this.container.addActor(actor);
    }

    public Container getContainer() {
        return this.container;
    }
}
