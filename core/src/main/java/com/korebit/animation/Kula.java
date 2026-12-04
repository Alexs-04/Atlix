package com.korebit.animation;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Array;
import com.korebit.state.EntityState;

public class Kula extends Actor {

    private final TextureAtlas textures;
    private final Animation<TextureRegion> idle;
    private final Animation<TextureRegion> walk;
    private final Animation<TextureRegion> breath;
    private final Animation<TextureRegion> edge;
    private final Animation<TextureRegion> edgeEffect;
    private final Animation<TextureRegion> breathEffect;
    private final Array<Sound> sounds;
    private TextureRegion currentFrame;
    private EntityState entityState;
    private float stateTime = 0;
    private float walkTimer = 0;
    private float velocity;

    public Kula() {
        textures = new TextureAtlas("sprites/kula/kula.atlas");

        idle = new Animation<>(0.1f, textures.findRegions("idle"), Animation.PlayMode.LOOP);
        walk = new Animation<>(0.1f, textures.findRegions("walk"), Animation.PlayMode.LOOP);
        breath = new Animation<>(0.1f, textures.findRegions("breath"), Animation.PlayMode.NORMAL);
        edge = new Animation<>(0.1f, textures.findRegions("edge"), Animation.PlayMode.NORMAL);
        breathEffect = new Animation<>(0.1f, textures.findRegions("breath_effect"), Animation.PlayMode.NORMAL);
        edgeEffect = new Animation<>(0.1f, textures.findRegions("edge_effect"), Animation.PlayMode.NORMAL);

        sounds = new Array<>();
        sounds.add(Gdx.audio.newSound(Gdx.files.internal("audio/ogg/kula/p24_00001.ogg")));
        sounds.add(Gdx.audio.newSound(Gdx.files.internal("audio/ogg/kula/p24_00005.ogg")));
        sounds.add(Gdx.audio.newSound(Gdx.files.internal("audio/ogg/kula/p24_00051.ogg")));
        sounds.add(Gdx.audio.newSound(Gdx.files.internal("audio/ogg/kula/p24_00053.ogg")));
        sounds.add(Gdx.audio.newSound(Gdx.files.internal("audio/ogg/kula/p24_00056.ogg")));

        currentFrame = idle.getKeyFrame(0);
        entityState = EntityState.IDLE;
        setBounds(20, 200, currentFrame.getRegionWidth(), currentFrame.getRegionHeight());
        velocity = 0;
    }

    @Override
    public void act(float delta) {
        super.act(delta);

        stateTime += delta;

        switch (entityState) {
            case IDLE -> {
                walkTimer += delta;

                if (walkTimer >= 3f) {
                    walkTimer = 0;
                    changeState(EntityState.WALK);
                }
            }

            case WALK -> {
                velocity = 50;
                moveBy(velocity * delta, 0);

                if (walkTimer >= 3f) {
                    velocity = 0;
                    changeState(EntityState.SHOT_FIRE);
                }

                walkTimer += delta;
            }

            case SHOT_FIRE -> {
                if (breath.isAnimationFinished(stateTime)) {
                    changeState(EntityState.JUMP);
                }
            }

            case JUMP -> {
                if (edge.isAnimationFinished(stateTime)) {
                    changeState(EntityState.IDLE);
                }
            }
        }
    }

    @Override
    public void draw(Batch batch, float parentAlfa) {
        currentFrame = switch (entityState) {
            case IDLE -> idle.getKeyFrame(stateTime, true);
            case WALK -> walk.getKeyFrame(stateTime, true);
            case SHOT_FIRE -> breath.getKeyFrame(stateTime, false);
            case JUMP -> edge.getKeyFrame(stateTime, false);
            default -> null;
        };

        if (entityState == EntityState.SHOT_FIRE) {
            var effect = breathEffect.getKeyFrame(stateTime, false);
            batch.draw(effect, getX() + 70, getY() + 30, effect.getRegionWidth() * 3f, effect.getRegionHeight() * 3);
        }

        if (entityState == EntityState.JUMP) {
            var effect = edgeEffect.getKeyFrame(stateTime, false);
            batch.draw(effect, getX() + 100, getY(), effect.getRegionWidth() * 3f, effect.getRegionHeight() * 3);
        }

        batch.draw(
            currentFrame,
            getX(),
            getY(),
            currentFrame.getRegionWidth() * 3f,
            currentFrame.getRegionHeight() * 3f
        );
    }

    private void changeState(EntityState newState) {
        if (entityState == newState) return;

        entityState = newState;
        walkTimer = 0;
        stateTime = 0;
        selectSound(newState);
    }

    private void selectSound(EntityState entityState) {
        if (entityState == EntityState.SHOT_FIRE) {
            sounds.get(0).play(0.8f);
            sounds.get(2).play(0.9f);
        }

        if (entityState == EntityState.JUMP) {
            sounds.get(1).play(0.8f);
            sounds.get(3).play(0.9f);
        }
    }

    public void dispose() {
        textures.dispose();
        sounds.forEach(Sound::dispose);
    }
}
