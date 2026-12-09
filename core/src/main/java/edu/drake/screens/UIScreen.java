package edu.drake.screens;

import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import edu.drake.Main;

public abstract class UIScreen extends BaseScreen {
    protected Skin uiSkin;
    protected Table uiRoot;
    protected Stage overlayStage;
    protected Table overlayRoot;
    protected boolean viewingOverlay;

    public Skin getUiSkin() {
        return uiSkin;
    }

    @Override
    public InputProcessor getInput() {
        if (viewingOverlay) {
            return overlayStage;
        }
        return stage;
    }

    public UIScreen(Main game) {
        super(game);
        viewingOverlay = false;
        uiSkin = game.getManager().get("sprites/ui.json", Skin.class);
        uiRoot = new Table(uiSkin);
        uiRoot.setFillParent(true);
        overlayStage = new Stage(new ScreenViewport(game.getCamera()), game.getBatch());
        overlayRoot = new Table(uiSkin);
        overlayRoot.setFillParent(true);
        initializeInput();
    }

    @Override
    public void dispose() {
        super.dispose();
        uiSkin.dispose();
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        if (!viewingOverlay) {
            stage.act(delta);
        }
        stage.draw();
        if (viewingOverlay) {
            overlayStage.act(delta);
            overlayStage.draw();
        }
    }

    @Override
    public void show() {
        initUI(uiRoot);
        stage.addActor(uiRoot);
        overlayStage.addActor(overlayRoot);
    }

    public abstract void initUI(Table root);

    public void showOverlay(Table ui) {
        viewingOverlay = true;
        initializeInput();
        overlayRoot.clear();
        overlayRoot.add(ui).expand().fill().center();
    }

    public void hideOverlay() {
        if (viewingOverlay) {
            viewingOverlay = false;
            initializeInput();
            overlayRoot.clear();
        }
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        if (width <= 0 || height <= 0) return;
        overlayStage.getViewport().update(width, height, true);
    }
}
