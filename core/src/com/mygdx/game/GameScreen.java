package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.game.managers.MemoryManager;
import com.mygdx.game.objects.BulletObject;
import com.mygdx.game.objects.ShipObject;
import com.mygdx.game.objects.TrashObject;
import com.mygdx.game.views.ImageView;
import com.mygdx.game.views.LiveView;
import com.mygdx.game.views.MovingBackgroundView;
import com.mygdx.game.views.RecordsListView;
import com.mygdx.game.views.TextView;

import java.util.ArrayList;

public class GameScreen extends ScreenAdapter {

    private final MyGdxGame myGdxGame;
    private ShipObject shipObject;
    private final ArrayList<TrashObject> trashArray;
    private final ArrayList<BulletObject> bulletArray;
    private final GameSession gameSession;
    private final MovingBackgroundView backgroundView;
    private final ImageView topBlackoutView;
    private final LiveView liveView;
    private final TextView scoreTextView;
    private final ButtonView pauseButton;

    private final ImageView fullBlackoutView;
    private final TextView pauseTextView;
    private final ButtonView homeButton;
    private final ButtonView continueButton;

    private final TextView recordsTextView;
    private final RecordsListView recordsListView;
    private final ButtonView homeButton2;

    public GameScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        gameSession = new GameSession();
        trashArray = new ArrayList<>();
        bulletArray = new ArrayList<>();

        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        topBlackoutView = new ImageView(0, 1180, GameResources.BLACKOUT_TOP_IMG_PATH);
        liveView = new LiveView(305, 1215);
        scoreTextView = new TextView(myGdxGame.commonWhiteFont, 50, 1215);
        pauseButton = new ButtonView(605, 1200, 46, 54, GameResources.PAUSE_IMG_PATH);

        fullBlackoutView = new ImageView(0, 0, GameResources.FULL_BLACKOUT_IMG_PATH);
        pauseTextView = new TextView(myGdxGame.largeWhiteFont, 300, 700, "Pause");
        homeButton = new ButtonView(200, 450, 140, 70, myGdxGame.commonWhiteFont, GameResources.BUTTON_SHORT_IMG_PATH, "Home");
        continueButton = new ButtonView(380, 450, 140, 70, myGdxGame.commonWhiteFont, GameResources.BUTTON_SHORT_IMG_PATH, "Continue");

        recordsTextView = new TextView(myGdxGame.largeWhiteFont, 296, 842, "Last records");
        recordsListView = new RecordsListView(myGdxGame.commonWhiteFont, 690);
        homeButton2 = new ButtonView(280, 365, 160, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Home");
    }

    @Override
    public void show() {
        restartGame();
    }

    private void restartGame() {
        for (int i = 0; i < trashArray.size(); i++) {
            myGdxGame.world.destroyBody(trashArray.get(i).body);
            trashArray.remove(i--);
        }

        if (shipObject != null) {
            myGdxGame.world.destroyBody(shipObject.body);
        }

        shipObject = new ShipObject(
                GameSettings.SCREEN_WIDTH / 2, 150,
                GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
                GameResources.SHIP_IMG_PATH,
                myGdxGame.world
        );

        bulletArray.clear();
        gameSession.startGame();
    }

    @Override
    public void render(float delta) {
        handleInput();

        if (gameSession.state == GameState.PLAYING) {
            if (gameSession.shouldSpawnTrash()) {
                if (Math.random() < 0.2) {
                    trashArray.add(new TrashObject(
                            GameSettings.ASTEROID_WIDTH, GameSettings.ASTEROID_HEIGHT,
                            GameResources.ASTEROID_IMG_PATH,
                            myGdxGame.world,
                            GameSettings.ASTEROID_LIVES,
                            GameSettings.ASTEROID_SCORE,
                            GameSettings.ASTEROID_VELOCITY
                    ));
                } else {
                    trashArray.add(new TrashObject(
                            GameSettings.TRASH_WIDTH, GameSettings.TRASH_HEIGHT,
                            GameResources.TRASH_IMG_PATH,
                            myGdxGame.world
                    ));
                }
            }

            if (shipObject.needToShoot()) {
                BulletObject laserBullet = new BulletObject(
                        shipObject.getX(), shipObject.getY() + GameSettings.SHIP_HEIGHT / 2,
                        GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT,
                        GameResources.BULLET_IMG_PATH,
                        myGdxGame.world
                );
                bulletArray.add(laserBullet);
                if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.shootSound.play();
            }

            if (!shipObject.isAlive()) {
                gameSession.endGame();
                recordsListView.setRecords(MemoryManager.loadRecordsTable());
            }

            updateTrash();
            updateBullets();
            backgroundView.move();

            gameSession.updateScore();
            scoreTextView.setText("Score: " + gameSession.getScore());
            liveView.setLeftLives(shipObject.getLivesLeft());

            myGdxGame.stepWorld();
        }

        draw();
    }

    private void handleInput() {
        if (Gdx.input.isTouched()) {
            myGdxGame.touch = myGdxGame.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            switch (gameSession.state) {
                case PLAYING:
                    if (pauseButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        gameSession.pauseGame();
                    } else {
                        shipObject.move(myGdxGame.touch);
                    }
                    break;
                case PAUSED:
                    if (continueButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        gameSession.resumeGame();
                    }
                    if (homeButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        myGdxGame.setScreen(myGdxGame.menuScreen);
                    }
                    break;
                case ENDED:
                    if (homeButton2.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        myGdxGame.setScreen(myGdxGame.menuScreen);
                    }
                    break;
            }
        } else {
            shipObject.stop();
        }
    }

    private void updateTrash() {
        for (int i = 0; i < trashArray.size(); i++) {
            boolean hasToBeDestroyed = !trashArray.get(i).isAlive() || !trashArray.get(i).isInFrame();

            if (!trashArray.get(i).isAlive()) {
                if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.explosionSound.play(0.2f);
                gameSession.destructionRegistration(trashArray.get(i).getScoreValue());
            }

            if (hasToBeDestroyed) {
                myGdxGame.world.destroyBody(trashArray.get(i).body);
                trashArray.remove(i--);
            }
        }
    }

    private void updateBullets() {
        for (int i = bulletArray.size() - 1; i >= 0; i--) {
            BulletObject bullet = bulletArray.get(i);
            if (bullet.hasToBeDestroyed()) {
                bullet.dispose();
                bulletArray.remove(i);
            }
        }
    }

    private void draw() {
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        myGdxGame.batch.begin();

        backgroundView.draw(myGdxGame.batch);

        for (TrashObject trash : trashArray) {
            trash.draw(myGdxGame.batch);
        }

        shipObject.draw(myGdxGame.batch);

        for (BulletObject bullet : bulletArray) {
            bullet.draw(myGdxGame.batch);
        }

        topBlackoutView.draw(myGdxGame.batch);
        scoreTextView.draw(myGdxGame.batch);
        liveView.draw(myGdxGame.batch);
        pauseButton.draw(myGdxGame.batch);

        if (gameSession.state == GameState.PAUSED) {
            fullBlackoutView.draw(myGdxGame.batch);
            pauseTextView.draw(myGdxGame.batch);
            homeButton.draw(myGdxGame.batch);
            continueButton.draw(myGdxGame.batch);
        } else if (gameSession.state == GameState.ENDED) {
            fullBlackoutView.draw(myGdxGame.batch);
            recordsTextView.draw(myGdxGame.batch);
            recordsListView.draw(myGdxGame.batch);
            homeButton2.draw(myGdxGame.batch);
        }

        myGdxGame.batch.end();
    }

    @Override
    public void dispose() {
        shipObject.dispose();
        backgroundView.dispose();
        topBlackoutView.dispose();
        liveView.dispose();
        scoreTextView.dispose();
        pauseButton.dispose();
        fullBlackoutView.dispose();
        pauseTextView.dispose();
        homeButton.dispose();
        continueButton.dispose();
        recordsTextView.dispose();
        recordsListView.dispose();
        homeButton2.dispose();
        for (TrashObject trash : trashArray) {
            trash.dispose();
        }
        for (BulletObject bullet : bulletArray) {
            bullet.dispose();
        }
    }
}