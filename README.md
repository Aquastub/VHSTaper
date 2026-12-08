# VHSTaper

An Android camcorder app focused on tape-era video looks. The camera preview and saved captures use a real-time VHS-style signal pipeline, with REC/date overlays and video recording with microphone audio.

## Looks inspired by Tapee

The Looks panel adds original, adjustable presets inspired by the camera-era categories visible in Tapee: VHS SP/EP/PAL, Generation, Generation Loss, CRT TV, Skyline, Super 8, Video8, MiniDV, MiniDV Interlaced, NightShot, and a clean digital look. These are recreated with this project's own Kotlin image processing; Tapee's APK code, LUT images, branding, and proprietary assets are not copied.

## VHS controls

- Camera quality: Toy cam 160 / VHS EP 240 / VHS SP 320 / Hi8 480 / Sharp 640.
- Wear, colour bleed, softness, and glow.
- REC/date overlay, with an option to burn it into photos and videos.

## Camera controls

- Tap to focus.
- Drag up/down for exposure.
- Pinch to zoom.
- Double-tap to flip camera.
- Swipe left/right for VIDEO/PHOTO.
- Hold the shutter in PHOTO mode to record a clip.
- Volume buttons take the shot.
- Clean view hides controls for screen sharing or OBS capture.

Photos are saved as PNG in `Pictures/CircuitBender`; videos are saved as MP4 in `Movies/CircuitBender`. Android 10+ required.

## Build

```sh
./gradlew :core:test
./gradlew :app:assembleDebug
```

`core/` contains the platform-independent VHS signal processing. `app/` contains the Android camera, UI, and media capture code.
e
