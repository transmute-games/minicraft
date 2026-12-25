# Minicraft brand

The logo and banner shown at the top of the project's README.

## License

The banner and logo are pictures made from the game's own art, so they are licensed under the GNU General Public License v3.0, the same as the game. See [`../LICENSE`](../LICENSE). Minicraft+ names no other terms for its pictures, so the same terms apply here.

The scripts in [`source/`](source/) are also GPL-3.0.

## Credits

Original game by Markus "Notch" Persson. The art and the game code come from Minicraft+. Its maintainers, as [`../Credits.md`](../Credits.md) names them:

- Former maintainers: David.b, Dillyg10, Chris J, afyber and Makkkkus
- Current maintainer: Litorom1
- Art contributions: TheBigEye, JamesTDG and Geek_Joystick

The full list of contributors is in [`../Credits.md`](../Credits.md).

## What changed in the art

- The logo is the player sprite from the game, enlarged on a 22 by 22 grid and drawn as a crisp SVG.
- The banner is made from real frames of the unchanged game, recorded while scripted key presses play it. The title is cropped from the game's own title art, which reads "Minicraft+"; the crop leaves off the plus, so the banner reads "Minicraft".
- The banner plays eight parts in turn, beside a menu of the eight features: explore, chop, craft, farm, fish, mine, fight and boss. Each part is a short recording of that feature.
- Each part's scene was set up by script before recording: the player is placed at a fixed spot, with animals, monsters, crops, furniture, an ore tunnel and tools put in place or grown, so each part shows its feature clearly.
- Tutorial hints, quests and sound are turned off in the capture settings, so they do not appear in the frames.

## Colors

The README's badges use the banner's second color, with the banner's dark blue on the label side.

| Item | Color |
|------|-------|
| Badge label side | `#0F0F5A` |
| Banner first color | `#FFFF7A` |
| Banner second color | `#C9CFF2` |

## Files

- `logo.svg`: the logo shown beside the name in the README.
- `banner.png`: the still banner. The README shows it to people who ask for less motion.
- `banner.gif`: the moving banner. The README shows it by default.
- `source/`: the capture and drawing scripts, and the recorded frames (`frames.tgz`).

## Drawing the files again

You need Python 3 with Pillow, ffmpeg, a Java 17 JDK, and the project's Gradle setup. Run these from the repository root, on a clone where the game builds.

1. Unpack the recorded frames. This creates `brand/source/cap/`, one folder per part:

   ```bash
   tar xzf brand/source/frames.tgz -C brand/source
   ```

2. Draw the banner. The still and the moving version are written to `brand/source/res/`:

   ```bash
   python3 brand/source/draw/b.py still move
   cp brand/source/res/b.png brand/banner.png
   cp brand/source/res/b.gif brand/banner.gif
   ```

3. Draw the logo. It is written to `brand/source/res/logo.svg`:

   ```bash
   python3 brand/source/draw/logo.py
   cp brand/source/res/logo.svg brand/logo.svg
   ```

The drawing scripts read the game's art from `client/src/main/resources`. Set `MINICRAFT_RESOURCES` if the art is somewhere else.

To record the frames again, the capture scripts need the game's compiled classes. Set `MINICRAFT_CAPTURE_DIR` to a folder for the build output (it defaults to `build/capture`). The recording writes into `brand/source/cap/`, which the drawing script reads.

```bash
export MINICRAFT_CAPTURE_DIR="$PWD/build/capture"
./gradlew -I brand/source/capture/init.gradle :client:printCp
brand/source/capture/run.sh build
for part in explore gather craft farm fish mine fight boss; do
  brand/source/capture/run.sh Scenes "$part-home" brand/source/cap "$part"
done
```

Each part runs in its own game session, so one part cannot change the world another part starts from. Each part's check prints `PASS` or `FAIL` after its run. A re-recording is not byte-for-byte the shipped frames. The shipped frames are the ones in `frames.tgz`; redrawing from them reproduces the shipped banner exactly.
