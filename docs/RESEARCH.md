# VHS SIGNAL RESEARCH


## 2. VHS / Hi8 consumer camcorder look

### 2.1 Bandwidth and resolution

**Sourced figures:**
- **VHS luma:** "up to 3 MHz baseband video bandwidth". Resolution is 240 TVL (VHS), 250 (VHS HQ), ~230 (LP), lower at EP.
- **VHS chroma:** "300 kHz baseband chroma bandwidth".
- **Pixel equivalents:** ~333x480 / ~333x576 for luma and ~40x480 / ~40x576 for chroma.
- **S-VHS:** >5 MHz, 400–420 TVL, ~560 px.
- **VHS tape mechanics:** SP 3.335 cm/s (NTSC); drum at 1798.2 rpm (NTSC) or 1500 rpm (PAL); two heads at ±6° azimuth; one field per track.
  Source: https://en.wikipedia.org/wiki/VHS
- **Color-under:** around 629 kHz (NTSC) with sidebands of about ±500 kHz. Forum figures put chroma at 500–800 kHz and luma at 3–4 MHz; luma FM is centered near 4.3 MHz.
  Source: https://forum.videohelp.com/showthread.php?p=2383170 , https://www.vogons.org/viewtopic.php?p=1150403
- **Hi8:** rated 400 lines of luma. The luma FM carrier is 5.7–7.7 MHz (Video8: 4.2–5.4 MHz). Chroma is unchanged from Video8.
  - Video8 is commonly ~240–280 lines **[E]**. Wikipedia gives no number.
  - Note: Wikipedia's "1.2 / 2.0 MHz" figures are FM deviation, not video bandwidth.
  Source: https://en.wikipedia.org/wiki/Hi8

**Derivation [D].** NTSC active line ≈ 52.6 µs.
- Luma samples ≈ 2 x 3 MHz x 52.6 µs ≈ **316 px**. Dividing by 4/3 gives ≈ 237 TVL (lines per picture height), which matches 240.
- Chroma ≈ 2 x (0.3–0.5 MHz) x 52.6 µs ≈ **32–53 px**, so **~40 px**. That is 1/8 of luma.

**Recommended working sizes:**

| Look | Luma | Chroma |
|---|---|---|
| VHS SP | 320 px wide (blur to ~3 MHz equivalent) | 40 px wide |
| VHS LP/EP | ~280–300 px | 30–40 px |
| Hi8 / S-VHS | ~520–560 px | still ~40 px |

- **Vertical:** 480 active lines (NTSC) or 576 (PAL), interlaced. Each field is 240 or 288 lines.
- **Simplification:** process at 240 lines per field and line-double, or 480 with field-alternating jitter.
- **Vertical chroma:** NTSC VHS comb or PAL delay-line averaging roughly halves vertical chroma resolution. Average chroma over 2 lines **[E]**.

### 2.2 Artifacts, with suggested parameters

The ntsc-rs defaults below are useful calibrated starting points. Source: https://mltframework.org/plugins/FilterOpenfx-wtf-vala^ntscrs/ ; https://korben.info/en/ntsc-rs-open-source-vhs-effect-real-signal.html

| Artifact | Physics | Parameters |
|---|---|---|
| **Luma blur** | 3 MHz low-pass | Horizontal-only low-pass to ~316 px equivalent. ntsc-rs "luma smear" default 0.5. |
| **Chroma blur and bleed** | ~0.3–0.5 MHz | Horizontal low-pass of U/V to ~40 px, then upsample. Colours bleed ~4–8 px (at 320 wide) past edges **[D]**. |
| **Y/C delay** | Chroma path latency | Measured −296 ns on one deck, "≈4 px at 74 ns/px". This gives a ghost to the right on bright edges. Use **+1 to +3 px at 320 wide**. ntsc-rs range ±40, default 0. Sources: https://forum.videohelp.com/showthread.php?p=2761582 , https://www.analog.com/en/design-notes/visual-impact-of-video-parameters-in-video-systemspart-2.html |
| **Edge enhancement / ringing** | Camcorder and VCR "sharpness" peaking | Unsharp mask on luma only. Overshoot 10–30% with a 1–2 px halo **[E]**. ntsc-rs sharpen 0.25 (frequency 1.0); ringing frequency 0.45, power 4, scale 4. |
| **Luma noise** | Tape and head noise | ntsc-rs intensity 0.01, frequency 0.5. Use horizontally correlated noise (stretched about 2–4 px in x) **[E]**. |
| **Chroma noise** | Color-under phase noise | ntsc-rs intensity 0.1, frequency 0.05, detail 2. Chroma phase noise 0.001. Low-frequency blotches in U/V that change every frame. |
| **Snow** | RF dropout specks | ntsc-rs snow 0.00025 per pixel, anisotropy 0.5. These are short white horizontal streaks. |
| **Dropouts** | Oxide loss or debris; brief RF loss | White or black horizontal streak, ~5–50 px long and 1 line high **[E]**. A deck with a dropout compensator (DOC) **repeats the previous line** instead. Several adjacent dropouts show as visibly repeated lines. Source: https://avartifactatlas.com/artifacts/video_dropout.html |
| **Head-switching noise** | Switch between the A and B heads just before vertical sync | Band at the **bottom** of the frame; it bounces on bad tapes. ntsc-rs: height **8 lines**, offset 3 (off-screen), horizontal shift **72** (of ±100), starts mid-line at 0.95 with jitter 0.03. Commonly placed ~6.5 lines before vsync **[E]**. Source: https://avartifactatlas.com/artifacts/head_switching_noise.html |
| **Top-of-frame flagging / skew** | Tape tension or skew error | Top ~10–20 lines bend sideways progressively **[E]**. Source: https://forum.videohelp.com/showthread.php?p=2460878 |
| **Tracking error** | Head off the track | Band of noise and horizontal displacement that moves vertically. ntsc-rs tracking noise: height 12 lines, wave 15, snow 0.025, noise 0.25. |
| **Time-base error / jitter** | Mechanical speed variation, no TBC | Per-line horizontal offset. Use 0.5–2 px at 320 wide, low-passed across lines **[E]**. ntsc-rs "edge wave": intensity 0.5, speed 4, frequency 0.05, detail 2. |
| **Interlace combing** | Fields 1/60 s apart | Odd and even lines from different times show combing on motion. |
| **Crushed blacks / clipped highlights** | Limited headroom plus camcorder knee | Soft knee above ~90–95% IRE, lift or crush below ~7.5 IRE (NTSC setup) **[E]**. |
| **Saturation** | Chroma AGC; LP loses chroma | Slightly oversaturated reds that bleed; desaturated LP/EP. "Chroma loss" (whole lines lose colour) at 2.5e-5 per line by default in ntsc-rs. |
| **Generation loss** | Each dub repeats the chain | Apply the chain again: more blur, noise, chroma delay and ringing. Each generation reduces effective luma by about 10–20% **[E]**. |

### 2.3 Camcorder sensor look

- **Sensors:**
  - 1992 Hi8 consumer models: Canon UC25Hi used a 1/3" 410,000-pixel CCD; Canon UC30Hi used 470,000 total / 440,000 effective pixels; a Canon 1/4" model had ~470k/440k. Source: https://global.canon/en/c-museum/product/8mmvc357.html , https://global.canon/en/c-museum/product/8mmvc358.html
  - Prosumer 3-CCD Sony CCD-VX3: 410,000 pixels, >530 lines. Source: https://wiki.riteme.site/wiki/VX3
  - Cheaper and late-90s 1/4" units are commonly ~270k–320k (NTSC) **[E]**, not verified.
- **Vertical smear:** interline-transfer CCDs leak light into the shielded vertical register, so a bright point becomes a **vertical bright column** through the whole frame height. It is worse at fast shutter speeds and with near-IR light. CMOS sensors don't do this. Source: https://flir.com/support-center/iis/machine-vision/knowledge-base/vertical-bleeding-or-smearing-from-a-saturated-portion-of-an-image , https://www.adimec.com/ccd-versus-cmos-blooming-and-smear-performance/
  - Model: for each column, add k x (sum of the column's clipped excess) along the whole column, with k ~0.01–0.05 **[E]**.
- **AGC in low light:** gain rises (the GB Camera's comparable sensor goes from 14 to 57.5 dB, for scale). Noise rises with it, chroma noise grows, and the image goes slightly green/magenta. Use up to +18 dB, i.e. 8x gain **[E]**.
- **Auto white balance drift:** slow drift (time constant 1–3 s **[E]**) toward the scene average. Tungsten scenes stay orange.

### 2.4 Viewfinder / OSD overlay

The RCA PRO807 manual (1992) lists these indicators (https://manualsdump.com/en/manuals/rca-pro807/203621/26):
- **Status:** `REC`; `PAUSE` (flashes); `FF`, `REW`, `STOP`, `PLAY`.
- **Tape speed:** `LP`.
- **Warnings:** battery warning; `DEW`; `TAPE` (about 5 min left); `TAPE END`.
- **Program modes:** Sports, High-Speed Shutter, Close-up, Low-Light.
- **Focus:** `MF`.
- **Cassette:** cassette icon.
- **Counter:** with memory, shown as **`M 1:00:00`**.
- **Time and date:** **`AM 10:30:15`** and **`1.1.1992`**.

Status indicators are *not* recorded to tape; the date/time can be superimposed on the recording.

Other details:
- **JVC GR-DV1:** "RECORD/STANDBY" when the camera is ready; date/time is shown on TV in record/standby. https://manualslib.mx/manual/118025/Jvc-Gr-Dv1.html?page=30
- **Sony CCD-FX510:** DATE and TIME buttons superimpose the date or time in recording or standby. https://www.manualsdir.com/manuals/629655/sony-ccd-fx510.html

**Typical layout [E]** (consistent with the manuals above but not verified pixel-exact):

| Position | Contents |
|---|---|
| Top-left | `REC ●` (red dot) / `STBY` / `PAUSE` |
| Top-right | `SP` / `LP` / `EP`, battery icon, tape counter `0:12:34` |
| Middle-top, while zooming | Zoom bar `W ▮▮▮▯▯▯ T` |
| Bottom-left | Time, e.g. `12:00:00 AM` (US) |
| Bottom-right | Date, `JAN. 1 1998` (US Sony/JVC) or `1.1.1998` / `1. 1.1998` (EU) |

- **Font:** blocky character-generator glyphs, roughly 5x7 or 7x9 in a cell **[E]**, white with a black outline/shadow.
- **Style:** the date stamp is recorded into the video, so it gets the same chroma bleed and blur. Render it before the VHS chain.

---

