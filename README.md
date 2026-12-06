# Truth — ASCII Horror

An ASCII animation in Java: a seated figure in black and white, with hands slowly emerging from behind it and multiplying across the screen while the eye on its belly opens. Each frame is rendered live from character layers.

> Fan art inspired by *Fullmetal Alchemist*. This project is not affiliated with or endorsed by the creators or rights holders of the series.

## Features

- **Pure ASCII rendering.** Every frame is drawn with the characters ` .,:;+=*#%@` in shades of gray on a black background.
- **14-second sequence:**
  - the eye starts closed, a slit appears and it slowly opens;
  - the hands grow out from behind the figure in waves until they surround it;
  - the hands keep swaying and curling around the center.
- **Layered artwork.** The scene is split into five layers (`body`, `closed`, `eye`, `shadow`, `time`), stored as text in the `ascii-assets` library.
- **Standard library only.** Plain Java (Swing/AWT), no external dependencies.

## Project structure

```
truth.java                         # animation and window
lib/ascii-assets.jar               # compiled asset library
biblioteca/ascii/assets/
├── AsciiAssets.java               # loader for the text layers
└── data/                          # the five layers, 192 × 151 characters each
```

## Requirements

- Java 17 or newer

## Running

**Windows (PowerShell / CMD):**

```bash
javac -cp lib/ascii-assets.jar truth.java
java -cp "lib/ascii-assets.jar;." truth
```

**Linux / macOS:**

```bash
javac -cp lib/ascii-assets.jar truth.java
java -cp "lib/ascii-assets.jar:." truth
```

## Controls

| Key     | Action                       |
|---------|------------------------------|
| `R`     | Restart the animation        |
| `Space` | Pause / resume               |
| `F`     | Toggle fullscreen            |
| `ESC`   | Quit                         |

## Extra modes

```bash
# Save a single frame (time in seconds) as PNG
java -cp "lib/ascii-assets.jar;." truth --frame 8 frame.png

# Export the full sequence as a video with ffmpeg (60 fps, 768 × 1006)
java -cp "lib/ascii-assets.jar;." truth --video | ffmpeg -f rawvideo -pix_fmt bgr24 -s 768x1006 -r 60 -i - truth.mp4
```

## Rebuilding the asset library

If you edit the layers in `biblioteca/ascii/assets/data/` or the loader, rebuild the jar:

```bash
cd biblioteca
javac -d ../build ascii/assets/AsciiAssets.java
cp -r ascii/assets/data ../build/ascii/assets/
jar cf ../lib/ascii-assets.jar -C ../build .
```

## Tuning

| Constant   | Default | What it does                             |
|------------|---------|------------------------------------------|
| `DURATION` | `14`    | Length of the sequence in seconds        |
| `SWAY`     | `6.0`   | How far the hands swing                  |
| `SPEED`    | `1.0`   | Speed of the hands' movement             |
| `FPS`      | `60`    | Frames per second in the window          |
