package com.korebit.animation;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.korebit.state.EntityState;

public class Kula extends Actor {

    private final TextureAtlas textures;
    private final Animation<TextureRegion> idle;
    private final Animation<TextureRegion> walk;
    private final Animation<TextureRegion> breath;
    private final Animation<TextureRegion> edge;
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
                // Esperamos 3 segundos antes de caminar.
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

        batch.draw(
            currentFrame,
            getX(),
            getY(),
            currentFrame.getRegionWidth() * 2f,
            currentFrame.getRegionHeight() * 2f
        );
    }

    private void changeState(EntityState newState) {
        if (entityState == newState) return;

        entityState = newState;
        walkTimer = 0;
        stateTime = 0;
    }

    public void dispose() {
        textures.dispose();
    }
}
