package games.transmute.minicraft;
import TransmuteCore.input.SimulatedInput;
import TransmuteCore.util.verify.GameHarness;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage; import java.io.File; import java.util.function.*; import javax.imageio.ImageIO;
import minicraft.core.*; import minicraft.core.io.Settings; import minicraft.entity.*; import minicraft.entity.furniture.*; import minicraft.entity.mob.*;
import minicraft.item.*; import minicraft.level.Level; import minicraft.level.tile.*; import minicraft.screen.*;
/** Plays the unmodified game through simulated key presses and records what it draws. */
public class Stage {
  static GameHarness h; static SimulatedInput in; static String out; static String clip; static int frame, every = 5, t; static boolean rec;
  static void boot(int w, int hgt, String o) { Renderer.WIDTH = w; Renderer.HEIGHT = hgt; out = o;
    h = GameHarness.of(() -> new MinicraftGame(MinicraftGame.config(true))); h.step(1); in = (SimulatedInput) h.game().getManager().getInputHandler(); 
    Settings.set("sound", false); Settings.set("tutorials", false); Settings.set("quests", false); Settings.set("autosave", false); }
  static void world(long seed, String mode) {
    Settings.set("size", 128); Settings.set("mode", "minicraft.settings.mode." + mode);
    WorldSelectDisplay.setWorldName("s" + seed + mode, false); WorldGenDisplay.setSeedInput("" + seed);
    World.initWorld(); Game.setDisplay(null); for (int i = 0; i < 3; i++) Updater.tick(); Game.setDisplay(null); Updater.tick(); TutorialDisplayHandler.reset(false); Renderer.readyToRenderGameplay = true; }
  static Player p() { return Game.player; }
  static Level lv() { return Game.levels[Game.currentLevel]; }
  static void go(int level, int px, int py, Direction d) { lv().remove(p()); Game.currentLevel = level; p().x = px; p().y = py; p().dir = d; lv().add(p()); clear(); h.step(2); p().dir = d; }
  static void clear() { for (Level l : Game.levels) if (l != null) for (Entity e : l.getEntityArray()) if (!(e instanceof Player)) l.remove(e); }
  static void noon() { Updater.setTime(Updater.dayLength / 4 + 2000); } static void night() { Updater.setTime(Updater.dayLength * 3 / 4 + 6000); }
  static void start(String c) { clip = c; frame = 0; t = 0; rec = true; new File(out + "/" + c).mkdirs(); for (File f : new File(out + "/" + c).listFiles()) f.delete(); }
  static void stop() { rec = false; }
  static void step(int n) { for (int i = 0; i < n; i++) { Game.notifications.clear(); h.step(1); if (rec && t++ % every == 0) snap(); } }
  static void snap() { try { int w = Renderer.WIDTH, hh = Renderer.HEIGHT; BufferedImage im = new BufferedImage(w, hh, BufferedImage.TYPE_INT_RGB);
      im.setRGB(0, 0, w, hh, Renderer.pixelBuffer(), 0, w); ImageIO.write(im, "png", new File(String.format("%s/%s/%03d.png", out, clip, frame++))); } catch (Exception e) { throw new RuntimeException(e); } }
  static void tap(int key) { in.pressKey(key); step(1); in.releaseKey(key); step(1); }
  static void hold(int key, int n) { in.holdKey(key); step(n); in.releaseKey(key); }
  static void face(Direction d) { p().dir = d; }
  static void hand(String item) { p().activeItem = Items.get(item).copy(); }
  static void put(Entity e, int px, int py) { lv().add(e, px, py); }
  static void tile(int tx, int ty, String n) { lv().setTile(tx, ty, Tiles.get(n)); }
  static int count(String n) { return p().getInventory().count(Items.get(n)); }
  static void ok(String what, boolean pass, Object detail) { System.out.println((pass ? "PASS " : "FAIL ") + what + "  [" + detail + "]"); }
}
