package topit.arcade.chamber;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

final class Chamber {
    static final int LEFT = 54, RIGHT = 746, BOTTOM = 85, TOP = 455;
    static final float WALK_SPEED = 205, PATROL_SPEED = 28, WARNING = 0.65f;
    static final float ROLL_TIME = 0.26f, ROLL_COOLDOWN = 0.85f;
    static final List<Rectangle> PILLARS = List.of(
            new Rectangle(235, 230, 46, 44), new Rectangle(519, 230, 46, 44));
    private static final float PLAYER_RADIUS = 9, ENEMY_RADIUS = 13;

    static final class Keeper {
        final Vector2 pos, aim = new Vector2();
        final float homeX;
        float wait, patrol = 1, flash;
        int health = 3;
        Keeper(float x, float y, float delay) {
            pos = new Vector2(x, y);
            homeX = x;
            wait = delay;
        }
        boolean warning() { return wait <= WARNING; }
    }

    record Orb(Vector2 pos, Vector2 velocity, boolean friendly) {}

    final Vector2 player = new Vector2(400, 155), aim = new Vector2(0, 1);
    final Vector2 rollDir = new Vector2(0, 1);
    final List<Keeper> keepers = new ArrayList<>(List.of(
            new Keeper(155, 360, 1.65f), new Keeper(400, 410, 2.45f), new Keeper(645, 360, 3.25f)));
    final List<Orb> orbs = new ArrayList<>();
    int health = 3;
    float rollTime, cooldown, hurtTime, reload;
    boolean finished() { return health == 0 || keepers.isEmpty(); }

    void update(float seconds, int dx, int dy, Vector2 target, boolean firing, boolean roll) {
        if (finished()) return;
        if (roll && cooldown <= 0) {
            if (dx != 0 || dy != 0) rollDir.set(dx, dy).nor();
            else rollDir.set(target).sub(player).nor();
            if (rollDir.isZero()) rollDir.set(aim);
            rollTime = ROLL_TIME;
            cooldown = ROLL_COOLDOWN;
        }
        float left = Math.min(seconds, 0.1f);
        while (left > 0 && !finished()) {
            float dt = Math.min(left, 1f / 120);
            advance(dt, dx, dy, target, firing);
            left -= dt;
        }
    }

    private void advance(float dt, int dx, int dy, Vector2 target, boolean firing) {
        float speed = dx != 0 && dy != 0 ? WALK_SPEED * 0.707107f : WALK_SPEED;
        boolean rolling = rollTime > 0;
        move(dt * (rolling ? 390 * rollDir.x : dx * speed), dt * (rolling ? 390 * rollDir.y : dy * speed));
        if (!target.epsilonEquals(player, 0.01f)) aim.set(target).sub(player).nor();
        reload -= dt;
        if (firing && !rolling && reload <= 0) {
            fire(player, aim, true);
            reload = 0.19f;
        }
        for (Keeper enemy : keepers) {
            enemy.flash = Math.max(0, enemy.flash - dt);
            if (!enemy.warning()) {
                enemy.pos.x += enemy.patrol * PATROL_SPEED * dt;
                if (Math.abs(enemy.pos.x - enemy.homeX) >= 38) enemy.patrol = enemy.pos.x > enemy.homeX ? -1 : 1;
                enemy.aim.set(player).sub(enemy.pos).nor();
            }
            enemy.wait -= dt;
            if (enemy.wait <= 0) {
                fire(enemy.pos, enemy.aim, false);
                enemy.wait = 2.65f;
            }
        }
        for (int i = orbs.size() - 1; i >= 0; i--) {
            Orb orb = orbs.get(i);
            orb.pos.mulAdd(orb.velocity, dt);
            if (!open(orb.pos.x, orb.pos.y, 3) || impact(orb, rolling)) orbs.remove(i);
        }
        rollTime = Math.max(0, rollTime - dt);
        cooldown = Math.max(0, cooldown - dt);
        hurtTime = Math.max(0, hurtTime - dt);
    }

    private void fire(Vector2 from, Vector2 direction, boolean friendly) {
        orbs.add(new Orb(from.cpy(), direction.cpy().scl(friendly ? 520 : 120), friendly));
    }

    private boolean impact(Orb orb, boolean rolling) {
        if (orb.friendly) {
            for (int i = 0; i < keepers.size(); i++) {
                Keeper enemy = keepers.get(i);
                if (orb.pos.dst2(enemy.pos) <= (ENEMY_RADIUS + 3) * (ENEMY_RADIUS + 3)) {
                    enemy.flash = 0.13f;
                    if (--enemy.health == 0) keepers.remove(i);
                    return true;
                }
            }
        } else if (orb.pos.dst2(player) <= (PLAYER_RADIUS + 3) * (PLAYER_RADIUS + 3)) {
            if (!rolling && hurtTime <= 0) {
                health--;
                hurtTime = 0.9f;
            }
            return true;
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
        if (x-r < LEFT || x+r > RIGHT || y-r < BOTTOM || y+r > TOP) return false;
        for (Rectangle pillar : PILLARS) {
            float nearestX = MathUtils.clamp(x, pillar.x, pillar.x + pillar.width);
            float nearestY = MathUtils.clamp(y, pillar.y, pillar.y + pillar.height);
            if (Vector2.dst2(x, y, nearestX, nearestY) < r*r) return false;
        }
        return true;
    }
}
