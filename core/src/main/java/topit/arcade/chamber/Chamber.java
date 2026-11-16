package topit.arcade.chamber;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class Chamber {
    static final int LEFT = 54;
    static final int RIGHT = 746;
    static final int BOTTOM = 85;
    static final int TOP = 455;
    static final float WALK_SPEED = 205f;
    static final float PATROL_SPEED = 28f;
    static final float WARNING = 0.65f;
    static final float ROLL_TIME = 0.26f;
    static final float ROLL_COOLDOWN = 0.85f;
    static final float ROLL_SPEED = 390f;
    static final int PLAYER_MAX_HEALTH = 3;
    static final int KEEPER_MAX_HEALTH = 3;
    static final int INITIAL_KEEPER_COUNT = 3;
    static final float PLAYER_RELOAD_SECONDS = 0.19f;
    static final float ENEMY_ORB_SPEED = 120f;
    static final List<Rectangle> PILLARS = Collections.unmodifiableList(Arrays.asList(
            new Rectangle(235, 230, 46, 44), new Rectangle(519, 230, 46, 44)));

    private static final float DIAGONAL_FACTOR = (float) (1.0 / Math.sqrt(2.0));
    private static final float PLAYER_RADIUS = 9f;
    private static final float ENEMY_RADIUS = 13f;
    private static final float ORB_RADIUS = 3f;
    private static final float PLAYER_START_X = 400f;
    private static final float PLAYER_START_Y = 155f;
    private static final float LEFT_KEEPER_X = 155f;
    private static final float CENTER_KEEPER_X = 400f;
    private static final float RIGHT_KEEPER_X = 645f;
    private static final float SIDE_KEEPER_Y = 360f;
    private static final float CENTER_KEEPER_Y = 410f;
    private static final float FIRST_KEEPER_DELAY = 1.65f;
    private static final float KEEPER_DELAY_STEP = 0.80f;
    private static final float PATROL_RANGE = 38f;
    private static final float KEEPER_FIRE_INTERVAL = 2.65f;
    private static final float PLAYER_ORB_SPEED = 520f;
    private static final float HIT_FLASH_SECONDS = 0.13f;
    private static final float HURT_INVULNERABILITY_SECONDS = 0.9f;
    private static final float AIM_EPSILON = 0.01f;
    private static final float MAX_UPDATE_SECONDS = 0.1f;
    private static final float MAX_STEP_SECONDS = 1f / 120f;
    private static final int POINTS_PER_KEEPER = 100;
    private static final int POINTS_PER_REMAINING_HEALTH = 50;

    static final class Keeper {
        final Vector2 pos, aim = new Vector2();
        final float homeX;
        float wait, patrol = 1, flash;
        int health = KEEPER_MAX_HEALTH;
        Keeper(float x, float y, float delay) {
            pos = new Vector2(x, y);
            homeX = x;
            wait = delay;
        }
        boolean warning() { return wait <= WARNING; }
    }

    static final class Orb {
        private final Vector2 pos;
        private final Vector2 velocity;
        private final boolean friendly;

        Orb(Vector2 pos, Vector2 velocity, boolean friendly) {
            this.pos = pos;
            this.velocity = velocity;
            this.friendly = friendly;
        }

        Vector2 pos() { return pos; }
        Vector2 velocity() { return velocity; }
        boolean friendly() { return friendly; }
    }

    final Vector2 player = new Vector2(PLAYER_START_X, PLAYER_START_Y), aim = new Vector2(0, 1);
    final Vector2 rollDir = new Vector2(0, 1);
    final List<Keeper> keepers = new ArrayList<>(Arrays.asList(
            new Keeper(LEFT_KEEPER_X, SIDE_KEEPER_Y, FIRST_KEEPER_DELAY),
            new Keeper(CENTER_KEEPER_X, CENTER_KEEPER_Y, FIRST_KEEPER_DELAY + KEEPER_DELAY_STEP),
            new Keeper(RIGHT_KEEPER_X, SIDE_KEEPER_Y, FIRST_KEEPER_DELAY + KEEPER_DELAY_STEP * 2)));
    final List<Orb> orbs = new ArrayList<>();
    int health = PLAYER_MAX_HEALTH;
    float rollTime, cooldown, hurtTime, reload;

    boolean finished() { return health == 0 || keepers.isEmpty(); }
    int defeatedKeepers() { return INITIAL_KEEPER_COUNT - keepers.size(); }

    int score() {
        int base = defeatedKeepers() * POINTS_PER_KEEPER;
        return keepers.isEmpty() ? base + health * POINTS_PER_REMAINING_HEALTH : base;
    }

    void update(float seconds, int dx, int dy, Vector2 target, boolean firing, boolean roll) {
        if (finished()) return;
        if (roll && cooldown <= 0) {
            if (dx != 0 || dy != 0) rollDir.set(dx, dy).nor();
            else rollDir.set(target).sub(player).nor();
            if (rollDir.isZero()) rollDir.set(aim);
            rollTime = ROLL_TIME;
            cooldown = ROLL_COOLDOWN;
        }
        float left = Math.min(seconds, MAX_UPDATE_SECONDS);
        while (left > 0 && !finished()) {
            float dt = Math.min(left, MAX_STEP_SECONDS);
            advance(dt, dx, dy, target, firing);
            left -= dt;
        }
    }

    private void advance(float dt, int dx, int dy, Vector2 target, boolean firing) {
        float speed = dx != 0 && dy != 0 ? WALK_SPEED * DIAGONAL_FACTOR : WALK_SPEED;
        boolean rolling = rollTime > 0;
        move(
            dt * (rolling ? ROLL_SPEED * rollDir.x : dx * speed),
            dt * (rolling ? ROLL_SPEED * rollDir.y : dy * speed)
        );
        if (!target.epsilonEquals(player, AIM_EPSILON)) aim.set(target).sub(player).nor();
        reload -= dt;
        if (firing && !rolling && reload <= 0) {
            fire(player, aim, true);
            reload = PLAYER_RELOAD_SECONDS;
        }
        for (Keeper enemy : keepers) {
            enemy.flash = Math.max(0, enemy.flash - dt);
            if (!enemy.warning()) {
                enemy.pos.x += enemy.patrol * PATROL_SPEED * dt;
                if (Math.abs(enemy.pos.x - enemy.homeX) >= PATROL_RANGE) enemy.patrol = enemy.pos.x > enemy.homeX ? -1 : 1;
                enemy.aim.set(player).sub(enemy.pos).nor();
            }
            enemy.wait -= dt;
            if (enemy.wait <= 0) {
                fire(enemy.pos, enemy.aim, false);
                enemy.wait = KEEPER_FIRE_INTERVAL;
            }
        }
        for (int i = orbs.size() - 1; i >= 0; i--) {
            Orb orb = orbs.get(i);
            orb.pos.mulAdd(orb.velocity, dt);
            if (!open(orb.pos.x, orb.pos.y, ORB_RADIUS) || impact(orb, rolling)) orbs.remove(i);
        }
        rollTime = Math.max(0, rollTime - dt);
        cooldown = Math.max(0, cooldown - dt);
        hurtTime = Math.max(0, hurtTime - dt);
    }

    private void fire(Vector2 from, Vector2 direction, boolean friendly) {
        float speed = friendly ? PLAYER_ORB_SPEED : ENEMY_ORB_SPEED;
        orbs.add(new Orb(from.cpy(), direction.cpy().scl(speed), friendly));
    }

    private boolean impact(Orb orb, boolean rolling) {
        if (orb.friendly) {
            float hitDistance = ENEMY_RADIUS + ORB_RADIUS;
            for (int i = 0; i < keepers.size(); i++) {
                Keeper enemy = keepers.get(i);
                if (orb.pos.dst2(enemy.pos) <= hitDistance * hitDistance) {
                    enemy.flash = HIT_FLASH_SECONDS;
                    if (--enemy.health == 0) keepers.remove(i);
                    return true;
                }
            }
        } else {
            float hitDistance = PLAYER_RADIUS + ORB_RADIUS;
            if (orb.pos.dst2(player) <= hitDistance * hitDistance) {
                if (!rolling && hurtTime <= 0) {
                    health--;
                    hurtTime = HURT_INVULNERABILITY_SECONDS;
                }
                return true;
            }
        }
        return false;
    }

    private void move(float dx, float dy) {
        float x = MathUtils.clamp(player.x + dx, LEFT + PLAYER_RADIUS, RIGHT - PLAYER_RADIUS);
        if (open(x, player.y, PLAYER_RADIUS)) player.x = x;
        float y = MathUtils.clamp(player.y + dy, BOTTOM + PLAYER_RADIUS, TOP - PLAYER_RADIUS);
        if (open(player.x, y, PLAYER_RADIUS)) player.y = y;
    }

    private static boolean open(float x, float y, float r) {
        if (x - r < LEFT || x + r > RIGHT || y - r < BOTTOM || y + r > TOP) return false;
        for (Rectangle pillar : PILLARS) {
            float nearestX = MathUtils.clamp(x, pillar.x, pillar.x + pillar.width);
            float nearestY = MathUtils.clamp(y, pillar.y, pillar.y + pillar.height);
            if (Vector2.dst2(x, y, nearestX, nearestY) < r * r) return false;
        }
        return true;
    }
}
