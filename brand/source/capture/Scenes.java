package games.transmute.minicraft;
import static games.transmute.minicraft.Stage.*;
import java.awt.event.KeyEvent;
import java.util.*;
import minicraft.core.*; import minicraft.entity.*; import minicraft.entity.furniture.*; import minicraft.entity.mob.*;
import minicraft.item.*; import minicraft.level.*; import minicraft.level.tile.*; import minicraft.screen.*;
public class Scenes {
  public static void main(String[] a) throws Exception {
    boot(288, 192, a[0]);
    for (int i = 1; i < a.length; i++) { try { run(a[i]); } catch (Throwable e) { System.out.println("FAIL " + a[i] + " threw " + e); e.printStackTrace(System.out); } }
    System.exit(0);
  }
  static void bag(String... items) { for (String s : items) { String[] kv = s.split("\\*"); Item it = Items.get(kv[0]).copy(); if (it instanceof StackableItem) ((StackableItem) it).count = kv.length > 1 ? Integer.parseInt(kv[1]) : 1; p().getInventory().add(it); } }
  static void run(String s) {
    switch (s) {
      case "explore": { world(1225, "survival"); noon(); go(3, 846, 1282, Direction.RIGHT); put(new Cow(), 905, 1255); put(new Sheep(), 930, 1310); int x0 = p().x;
        start(s); hold(KeyEvent.VK_D, 130); stop(); ok("walk the world", p().x > x0 + 60, x0 + " -> " + p().x); break; }
      case "gather": { world(7, "survival"); noon(); int tx = 58, ty = 43; for (int x = tx - 2; x <= tx + 4; x++) for (int y = ty - 1; y <= ty + 1; y++) tile(x, y, "Grass");
        tile(tx + 1, ty, "Tree"); tile(tx + 2, ty - 1, "Tree"); tile(tx + 3, ty + 1, "Tree"); tile(tx - 2, ty + 1, "Tree"); go(3, tx * 16 + 8, ty * 16 + 8, Direction.RIGHT); hand("Iron Axe"); int w0 = count("Wood");
        start(s); step(10); for (int i = 0; i < 9; i++) { tap(KeyEvent.VK_C); step(9); } hold(KeyEvent.VK_D, 22); hold(KeyEvent.VK_S, 14); hold(KeyEvent.VK_A, 34); hold(KeyEvent.VK_W, 24); hold(KeyEvent.VK_D, 30); step(4); stop();
        int lying = 0; for (Entity e : lv().getEntityArray()) if (e instanceof ItemEntity && e.toString().contains("[Wood-Item")) lying++;
        ok("chop a tree and pick up wood", count("Wood") + lying > w0, "carried " + w0 + " -> " + count("Wood") + ", more on the ground " + lying); break; }
      case "craft": { world(7, "survival"); noon(); go(3, 58 * 16 + 8, 43 * 16 + 4, Direction.UP); put(new Crafter(Crafter.Type.Workbench), 58 * 16 + 8, 43 * 16 - 10); put(new Crafter(Crafter.Type.Furnace), 58 * 16 + 28, 43 * 16 - 10); put(new Chest(), 58 * 16 - 12, 43 * 16 - 10);
        bag("Wood*30", "Stone*30", "Iron*12", "String*6", "Gem*60", "Coal*12", "Gold*12", "Plank*20", "Glass*8", "Slime*4", "Cloth*9"); h.step(2); face(Direction.UP);
        start(s); step(12); tap(KeyEvent.VK_X); step(14); boolean open = Game.getDisplay() instanceof CraftingDisplay;
        int before = p().getInventory().invSize(); String[] made = {""}; Map<String,Integer> b4 = inv();
        for (int i = 0; i < 4; i++) { tap(KeyEvent.VK_DOWN); step(9); } tap(KeyEvent.VK_ENTER); step(24); Map<String,Integer> af = inv(); stop();
        for (String k : af.keySet()) if (af.get(k) > b4.getOrDefault(k, 0)) made[0] = k; tap(KeyEvent.VK_X); step(3);
        ok("open the workbench and craft", open && !made[0].isEmpty(), "made " + made[0]); break; }
      case "farm": { world(7, "survival"); noon(); int tx = 58, ty = 44; for (int x = tx - 3; x <= tx + 9; x++) for (int y = ty - 3; y <= ty + 3; y++) tile(x, y, "Grass");
        for (int x = tx + 1; x <= tx + 6; x++) for (int y = ty - 2; y <= ty + 1; y++) { Tile w = Tiles.get(y < ty ? "Wheat" : y == ty ? "Wheat" : "Tomato"); int age = 7; lv().setTile(x, y, w, (age << 3) | 7); }
        for (int x = tx + 1; x <= tx + 6; x++) tile(x, ty - 3, "Water"); 
        go(3, tx * 16 + 6, ty * 16 + 8, Direction.RIGHT); put(new Pig(), tx * 16 - 18, ty * 16 - 20); put(new Cow(), tx * 16 - 34, ty * 16 + 30); int w0 = count("Wheat");
        start(s); step(6); for (int i = 0; i < 4; i++) { tap(KeyEvent.VK_C); step(6); hold(KeyEvent.VK_D, 16); step(2); } step(6); stop(); ok("harvest ripe wheat", count("Wheat") > w0, "wheat " + w0 + " -> " + count("Wheat")); break; }
      case "fish": { world(7, "survival"); noon(); go(3, 58 * 16 + 8, 53 * 16 + 2, Direction.DOWN); int k = 0; while (lv().getTile(p().x >> 4, (p().y >> 4) + 1) != Tiles.get("Water") && k++ < 12) p().y += 16; while (lv().getTile(p().x >> 4, p().y >> 4) == Tiles.get("Water")) p().y -= 16; p().y = (p().y >> 4) * 16 + 10; hand("Iron Fishing Rod"); put(new Sheep(), p().x - 50, p().y - 30); int n0 = total(); String got = "";
        start(s); step(10); tap(KeyEvent.VK_C); boolean cast = p().isFishing; step(130); stop(); int g = 0; while (total() == n0 && g++ < 80) { step(60); if (!p().isFishing) tap(KeyEvent.VK_C); if (!lv().getEntitiesInTiles(p().x >> 4, p().y >> 4, 3).stream().noneMatch(e -> e instanceof ItemEntity)) { got = lv().getEntitiesInTiles(p().x >> 4, p().y >> 4, 3).stream().filter(e -> e instanceof ItemEntity).findFirst().get().toString(); break; } }
        ok("cast a rod and catch something", cast && !got.isEmpty(), got); break; }
      case "mine": { world(7, "survival"); Level l = Game.levels[2]; int[] at = null; int bestc = 0; Tile ore = Tiles.get("Iron Ore"); for (int y = 20; y < 108; y++) for (int x = 20; x < 108; x++) if (l.getTile(x, y) == ore && true) { int c = 0; for (int yy = -4; yy < 5; yy++) for (int xx = -4; xx < 8; xx++) { Tile q = l.getTile(x + xx, y + yy); if (q == ore || q == Tiles.get("Lapis")) c++; } if (c > bestc) { bestc = c; at = new int[] {x, y}; } }
        if (at == null) { ok("mine", false, "no ore spot"); break; } for (int d = 1; d < 5; d++) for (int e = -1; e < 2; e++) l.setTile(at[0] - d, at[1] + e, Tiles.get("Dirt")); go(2, (at[0] - 1) * 16 + 8, at[1] * 16 + 8, Direction.RIGHT); put(new Lantern(Lantern.Type.IRON), at[0] * 16 - 24, at[1] * 16 - 8); hand("Gem Pickaxe"); int o0 = count("Iron Ore");
        start(s); step(8); for (int i = 0; i < 6; i++) { tap(KeyEvent.VK_C); step(8); } hold(KeyEvent.VK_D, 14); for (int i = 0; i < 5; i++) { tap(KeyEvent.VK_C); step(8); } step(6); stop(); int lying = 0; for (Entity e : lv().getEntityArray()) if (e instanceof ItemEntity && e.toString().contains("Iron Ore")) lying++;
        ok("mine iron ore in a cave", count("Iron Ore") + lying > o0, "carried " + o0 + " -> " + count("Iron Ore") + ", more on the ground " + lying); break; }
      case "fight": { world(7, "survival"); night(); go(3, 60 * 16 + 8, 44 * 16 + 8, Direction.RIGHT); night(); put(new Lantern(Lantern.Type.IRON), 60 * 16 - 20, 44 * 16 - 14); hand("Gem Sword"); p().curArmor = null;
        Zombie z = new Zombie(1), z2 = new Zombie(2), z3 = new Zombie(1); put(z, p().x + 44, p().y + 2); put(z2, p().x + 74, p().y - 22); put(z3, p().x - 66, p().y + 26); put(new Creeper(1), p().x + 96, p().y + 34); int hp = z.health + z2.health + z3.health;
        start(s); for (int i = 0; i < 16; i++) { aim(); if (near() < 26) tap(KeyEvent.VK_C); else step(2); step(9); } stop(); int hp2 = Math.max(0, z.health) + Math.max(0, z2.health) + Math.max(0, z3.health); ok("fight zombies at night", hp2 < hp && p().health > 0, "zombie health " + hp + " -> " + hp2 + ", player " + p().health); break; }
      case "boss": { world(7, "survival"); int[] c = sky(); go(4, c[0] * 16 + 8, c[1] * 16 + 8, Direction.RIGHT); clear(); h.step(1); AirWizard w = new AirWizard(); put(w, p().x + 58, p().y); hand("Gem Bow"); bag("Arrow*60"); p().health = 10; int hp = w.health;
        step(4); start(s); for (int i = 0; i < 12; i++) { aim(); tap(KeyEvent.VK_C); step(13); } stop(); ok("fight the Air Wizard in the sky", w.health < hp, "boss health " + hp + " -> " + w.health); break; }
    }
  }
  static void aim() { Mob best = null; int bd = 1 << 30; for (Entity e : lv().getEntityArray()) if (e instanceof EnemyMob || e instanceof AirWizard) { int d = (e.x - p().x) * (e.x - p().x) + (e.y - p().y) * (e.y - p().y); if (d < bd) { bd = d; best = (Mob) e; } } if (best == null) return; int dx = best.x - p().x, dy = best.y - p().y; face(Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? Direction.RIGHT : Direction.LEFT) : (dy > 0 ? Direction.DOWN : Direction.UP)); }
  static double near() { double b = 1e9; for (Entity e : lv().getEntityArray()) if (e instanceof EnemyMob) b = Math.min(b, Math.hypot(e.x - p().x, e.y - p().y)); return b; }
  static int[] sky() { Level l = Game.levels[4]; Tile c = Tiles.get("Cloud"); for (int y = 40; y < 100; y++) for (int x = 40; x < 100; x++) { boolean all = true; for (int yy = -3; yy <= 3 && all; yy++) for (int xx = -5; xx <= 6; xx++) if (l.getTile(x + xx, y + yy) != c) { all = false; break; } if (all) return new int[] {x, y}; } return new int[] {64, 64}; }
  static int total() { int n = 0; for (int v : inv().values()) n += v; return n; }
  static Map<String,Integer> inv() { Map<String,Integer> m = new TreeMap<>(); for (Item i : p().getInventory().getItems()) m.merge(i.getName(), i instanceof StackableItem ? ((StackableItem) i).count : 1, Integer::sum); return m; }
}
