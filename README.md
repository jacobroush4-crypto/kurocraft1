# Kuroonist Mobs (unofficial fan mod)
NeoForge, Minecraft 26.3. Source project: it has not been compiled or tested in game.

## Build without installing tools
1. Make a free GitHub account and a new repository.
2. Upload everything inside this folder, including the hidden `.github` folder. Leave `textures.zip` zipped.
   If it is missing, use "Add file > Create new file", name it `.github/workflows/build.yml`, and paste that file's contents.
3. Open the Actions tab, wait for "Build", then download `kuroonist-mobs-jar`.
4. Unzip it and put the .jar in your `mods` folder.

## Build on your computer
Install Java 25, then run `./gradlew build` (Windows: `gradlew.bat build`). The jar is in `build/libs`.

If the build fails, copy the red error text back to the chat.
