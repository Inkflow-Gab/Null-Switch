<div align="center">

<img src="https://capsule-render.vercel.app/api?width=100%25&height=220&text=STORM%20SWITCH&fontSize=70&fontAlignY=35&fontColor=ffffff&animation=fadeIn&color=gradient&customColorList=0%2C102%2C255%2C0%2C204%2C255%2C128%2C0%2C255%2C255%2C0%2C128" alt="STORM SWITCH"/>

<br/>

<img src="dist/app_icon.png" width="120" alt="STORM SWITCH Icon"/>

<br/>

<a href="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=22&pause=1000&color=00CCFF&center=true&vCenter=true&width=900&height=50&lines=High-Performance+Nintendo+Switch+%26+Switch+2+Emulator;Vulkan+Optimized+for+Desktop+%26+Mobile;On-the-Fly+NSZ+%2F+NCZ+%2F+XCZ+Streaming;STORM+AURORA+FLUID+Design+System" alt="Typing animation">
  <img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=22&pause=1000&color=00CCFF&center=true&vCenter=true&width=900&height=50&lines=High-Performance+Nintendo+Switch+%26+Switch+2+Emulator;Vulkan+Optimized+for+Desktop+%26+Mobile;On-the-Fly+NSZ+%2F+NCZ+%2F+XCZ+Streaming;STORM+AURORA+FLUID+Design+System" alt="STORM SWITCH"/>
</a>

<br/>

![Release](https://img.shields.io/badge/Release-17.5.0-00CCFF?style=for-the-badge)
![License](https://img.shields.io/badge/License-GPLv3-green?style=for-the-badge)
![Platform](https://img.shields.io/badge/Platform-Windows%20%7C%20Android-orange?style=for-the-badge)
![Language](https://img.shields.io/badge/Language-C%2B%2B20-blue?style=for-the-badge)
![Graphics](https://img.shields.io/badge/Graphics-Vulkan-red?style=for-the-badge)

</div>

---

## 📑 Table of Contents

- [About the Project](#-about-the-project)
- [Origins & Forks](#-origins--forks)
- [Tech Stack](#-tech-stack)
- [Key Features](#-key-features)
- [Supported Platforms & Formats](#-supported-platforms--formats)
- [Download](#-download)
- [Credits & Acknowledgments](#-credits--acknowledgments)
- [License](#-license)

---

## 🌩️ About the Project

**STORM SWITCH** is a high-performance, cross-platform emulator for the hybrid **Nintendo Switch** and **Nintendo Switch 2** consoles, targeting **Windows PC** and **Android**. The project focuses on maximum performance, JIT compiler and NCE optimizations, universal stability of the Vulkan pipeline across all desktop and mobile GPUs, streaming support for compressed game containers (`NSZ / NCZ / XCZ` on the fly), native support for next-generation packages (`.nup`), Tegra T239 (Ampere) architecture, NPLN network services, **STORM SAVE SYNC** cloud save synchronization, the extended **GameFix Database** auto-profile base, and the signature **STORM AURORA FLUID** visual system.

---

## 🍴 Origins & Forks

**STORM SWITCH** is a high-performance fork of the **Eden** emulator, combining and advancing the engineering work of **Yuzu**, **Citron**, **Sudachi**, **Ryujinx**, **Lemon-Project**, **Skyline / Strato**, as well as cutting-edge next-generation architecture research projects **Eglantine**, **Orchid**, **BananaNative**, **Lichii**, **playDB-CNT**, **Pound**, and **Oboromi**.

---

## ⚙️ Tech Stack

- **Programming Languages**: C++20, C, Kotlin, Java, CMake
- **Graphics Stack**: Vulkan (Desktop & Mobile), Qualcomm Adreno Turnip / Freedreno Extensions, ARM Mali / PanVK Optimizations, SPIRV-Cross, Sirit, Shader Recompiler, AMD FidelityFX (FSR / CAS), DLSS Active Rectangles, scalar decomposition of unaligned SSBOs into SPIR-V, Ampere microcode translator
- **Switch 2 Architecture**: Tegra T239 HLE/LLE, multi-queue isolation of `nvhost_tsg_gpu` VEID, GPFIFO snapshot synchronization, Switch 2 Font Service (`pl:u`)
- **Code Compilation & CPU**: Dynarmic (ARM64/ARM32 JIT Recompiler), Native Code Execution (NCE) for Android ARM64, ARMv8-A / ARMv8.5-A PAC and BTI instruction support, hardware dispatching of Windows hybrid processor P-cores
- **Memory & Virtualization**: Sparse VMM address space (4 / 6 / 8 / 12 GiB) with lazy page allocation and non-blocking GPU page tracking (`Nx2MayBeGpuWritten`)
- **Audio**: Cubeb, SDL Audio, OpenSL ES / Oboe
- **Decompression & Formats**: `.nup` containers (Nintendo Switch 2 Package), Zstandard (block and solid streaming decoding of `NSZ / NCZ / XCZ` with a ring LRU cache), `hactool`, LZ4
- **Multimedia & Video**: Hardware and software decoding of H.264 / VP9 / AV1 video streams (FFmpeg)
- **Network & Ecosystem**: Local multiplayer, NPLN protocol (`playDB-CNT`), **STORM GAMES WORLD** catalog, **STORM SAVE SYNC** cloud, **GameBanana Mods** integration, **TitleDB**, and **AmiiboAPI**
- **User Interface**: Qt (Windows), Material / Native Android UI (Android), **STORM AURORA FLUID** design system

---

## ✨ Key Features

- **Direct streaming of compressed archives (`NSZ / NCZ / XCZ`)**: Instant launch of compressed dumps and merged containers (`Base + Update + DLC`) on the fly, without prior unpacking to disk, with a Zstandard ring LRU cache.
- **Extended auto-profile database (`GameFix Database`)**: Over 450 verified profiles for automatic tuning of memory, CPU compiler accuracy, synchronous/asynchronous shaders, Vulkan feedback barriers, and ASTC textures for specific commercial games and ports (*Super Mario Bros. Wonder*, *The Legend of Zelda: Tears of the Kingdom*, *Breath of the Wild*, *Diablo II: Resurrected*, *Castlevania: Belmont's Curse*, *Red Dead Redemption*, *Metroid Dread*, and more).
- **Universal Vulkan optimization & shader pre-warming**: Multi-threaded compilation of the Vulkan pipeline disk cache, compute shader barriers, and specialized profiles for Qualcomm Adreno (Turnip / Proprietary), ARM Mali (Bifrost / Valhall / Immortals), Samsung Xclipse, Imagination PowerVR, NVIDIA GeForce, AMD Radeon, and Intel Arc / Iris Xe.
- **Fast `Zstd` saves & in-game sidebar**: Instant Quick Save / Quick Load with sparse memory page encoding, plus quick access to the settings and telemetry panel right during gameplay (`F10` on PC and a side panel on Android).
- **Unified catalog & mods hub**: Built-in **STORM GAMES WORLD** and **STORM SAVE SYNC** modules (three-way save conflict resolution between PC and Android), **Cheat Manager**, **Amiibo Manager**, and **GameBanana / LayeredFS mods**.
- **Nintendo Switch 2 architecture support (Tegra T239 / Ampere)**: VEID queue isolation, lowering of Ampere shader instructions (`IMAD.HI`, `OUT`, `LEPC`, `MUFU`), vertex buffer alignment `69B -> 72B`, `.nup` containers, Switch 1 DLC inheritance, DLSS upscale regions, Sparse Tile Mapping, and NPLN redirect.

---

## 🎮 Supported Platforms & Formats

- **Operating Systems**: Windows 10 x64, Windows 11 x64, Android (ARM64-v8a: Snapdragon / MediaTek Dimensity / Exynos / Tensor)
- **Supported Consoles**: Nintendo Switch, Nintendo Switch 2 (Horizon OS / NX2)
- **Game Formats**: `NUP`, `NSP`, `NSZ`, `XCI`, `XCZ`, `NRO`, `NSO`
- **Compatible Ecosystem**: STORM SWITCH, Eden, Citron, Sudachi, Yuzu, Suyu, Torzu, Lemon-Project, Ryujinx

---

## ⬇️ Download

Grab the latest build from the [Releases](https://github.com/Inkflow-Gab/Null-Switch/releases) page.

---

## 🙏 Credits & Acknowledgments

**STORM SWITCH** exists thanks to the years of work, open research, and engineering skill of developers from the worldwide emulation and free software community. We express our deepest gratitude and respect to all authors, teams, and contributors:

### 1. Base Emulators & Architecture Foundation

- **The Eden Emulator Team (Camille LaVey, Crueter, and all Eden contributors)** — for the open codebase, independent core development, advanced compiler optimizations, graphics stack, and system services.
- **The Yuzu & Citra Team (Bunnei, Lioncache, Subv, BreadFish64, Blinkhawk, Morph, Rodrigo, MerryMage, byte[], FearlessTobi, ogniK, german77, toastUnlimited, and contributors)** — for creating the fundamental open architecture of Nintendo Switch and Nintendo 3DS emulation that laid the foundation for the entire modern scene.
- **The Ryujinx & Ryubing Team (gdkchan, Ac_K, Mary, riperiperi, Thog, LotP1, GreemDev, and contributors)** — for reference emulation accuracy, fundamental research into the Horizon OS, HLE system services, audio subsystem, and the Maxwell GPU.
- **jarrodnorwell and the Sudachi project** — for key compatibility fixes for modern games, system applets, HLE services, and current firmware revisions.
- **The Citron Emulator Team (zephyron, BignBooty, EmuGamer)** — for developing the mobile and desktop platform, improving shader dispatching, and stability on Android.
- **Ghael-V and the Lemon-Project Team** — for research into streaming decompression of compressed `NSZ` and `XCZ` formats, Vulkan synchronization barriers, and sparse quick saves.
- **The Suyu, Torzu, Uzuy, and Sumi Teams** — for preserving, auditing, and developing independent open branches of emulation in the community.

### 2. Nintendo Switch 2 Architecture & Next-Gen Research

- **The Eglantine Team** — for pioneering research into low-level mechanisms, system calls, and architectural principles of the next-generation console.
- **MythosOfs and the Orchid project** — for deep research into the Tegra T239 (Ampere) architecture, shader microcode translation, HLE services, and next-generation graphics interfaces.
- **zortos293 and the Lichii project** — for innovative research into kernel structures, the `pl:u` system font service, NACP metadata, and the `.nup` container format.
- **moceure (BananaNative & eden-nx2-android)** — for outstanding achievements in adapting Native Code Execution (NCE), virtual memory, and mobile emulation of the NX2 architecture on Android.
- **sikoGD and the playDB-CNT project** — for developing the NPLN network protocol infrastructure and stand-in local multiplayer servers.
- **The Pound Team (pound-emu)** — for open research, decompilation, and analysis of graphics pipeline algorithms, DLSS active regions, and next-generation tiled memory.
- **0xNikilite and the Oboromi project** — for invaluable contributions to reverse engineering and analysis of NX2 OS subsystems.

### 3. Graphics Drivers, CPU Compilers & Low-Level Core

- **Rob Clark, Danylo Piliaiev, Connor Abbott, Samuel Iglesias Gonsálvez, and the Mesa 3D / Turnip / Freedreno developers** — for the open mobile Vulkan driver for Qualcomm Adreno GPUs.
- **Alyssa Rosenzweig, Boris Brezillon, Erik Faye-Lund, the Collabora team, and the PanVK / Panfrost developers** — for open drivers and shader compilers for ARM Mali graphics architectures (Bifrost, Valhall, Immortals).
- **bylaws (Billy Laws)** — for creating the `libadrenotools` library, which enabled dynamic loading of custom GPU drivers on Android without root access.
- **K11MCH1, MrPurple666, Weab-chan, whitebelyash, and the Turnip / Qualcomm build maintainers** — for regular building, patching, profiling, and testing of mobile video drivers for the community.
- **MerryMage (merryhime) and the Dynarmic contributors** — for the high-speed, reference dynamic JIT compiler for ARM64 and ARM32 architectures.
- **The Skyline & Strato Teams (Mark, Billy Laws, Lynx, and contributors)** — for pioneering work on direct execution of guest ARM64 code via NCE (Native Code Execution) on Android.
- **Mitsunari Shigeo (herumi / xbyak) and the Oak authors** — for high-performance real-time `x86_64` and `AArch64` machine code generators.
- **SciresM, TuxSH, fincs, hexkyz, mtheall, and the Atmosphère & Switchbrew teams** — for fundamental documentation of the hardware platform, Mesosphere kernel specifications, NCA cryptography, and the `hactool` / `libnx` tooling.

### 4. Data Formats, Graphics Technologies, Audio & System Libraries

- **nicoboss and the NSZ project contributors** — for creating the specification and algorithms for streaming-compatible compression of `NSZ / NCZ / XCZ` game containers.
- **Yann Collet and the Zstandard (Meta) & LZ4 teams** — for reference ultra-fast real-time data compression and decompression algorithms.
- **The Khronos Group** — for developing the Vulkan graphics standard specification, SPIR-V bytecode, `Vulkan-Headers`, `glslang`, and the `SPIRV-Cross` shader translator.
- **The AMD GPUOpen Team (FidelityFX & Vulkan Memory Allocator)** — for open image upscaling technologies `FidelityFX Super Resolution (FSR)` / `CAS` and the `VMA` video memory management library.
- **The Sirit Team (Rodrigo and contributors)** — for the compact, fast library for dynamic SPIR-V module generation.
- **The Qt Company and the Qt project contributors** — for the cross-platform desktop interface framework.
- **Sam Lantinga and the Simple DirectMedia Layer (SDL) team, Mozilla (Cubeb), and Google Oboe / OpenAL** — for the reliable cross-platform stack of gamepad input, motion sensors, HD-Rumble vibration, and low-latency audio output.
- **The FFmpeg, VideoLAN (`dav1d`), and Xiph (`Opus`) teams** — for high-performance decoding of multimedia video streams (`H.264 / VP9 / AV1`) and multichannel audio.
- **The authors and maintainers of Boost, `fmt` (Victor Zverovich), `nlohmann/json`, OpenSSL, MbedTLS, `libusb`, `enet`, and Inno Setup (Jordan Russell)** — for the reliable foundation of system programming, network exchange, and the installer system.

### 5. Mods, Metadata Databases, Ecosystem & Community

- **The GameBanana platform and community mod authors** — for the open API and the largest catalog of user mods, graphics enhancements, and localizations.
- **blawar and the TitleDB contributors, as well as N3evin and the AmiiboAPI project** — for open databases of game identifiers, covers, updates, and Amiibo figure metadata.
- **The authors of technical 60 FPS, Dynamic FPS, and Ultrawide patches (ChanseyIsTheBest, StevensND, Fl4sh, KeatonTheBot, boy181, and others)** — for developing performance and compatibility patches for the Switch game library.
- **The STORM TEAM & the STORM GAMES WORLD portal** — for engineering development of the emulator, **STORM SAVE SYNC** cloud synchronization, the **GameFix Database** auto-profile base, the **STORM AURORA FLUID** visual system, and ecosystem infrastructure.
- **Community members, bug reporters, and testers from 4PDA, GitHub, Discord, and specialized forums** — for testing hundreds of games on the most diverse PC and smartphone configurations, detailed reports, logs, and invaluable feedback.

---

## 📜 License

This project is licensed under the **GNU General Public License v3.0** — see the [LICENSE.txt](LICENSE.txt) file for details.

---

<div align="center">

<img src="https://capsule-render.vercel.app/api?width=100%25&height=120&text=STORM%20SWITCH&fontSize=40&fontAlignY=60&fontColor=ffffff&animation=fadeIn&color=gradient&customColorList=255%2C0%2C128%2C128%2C0%2C255%2C0%2C204%2C255%2C0%2C102%2C255" alt="Footer"/>

**STORM SWITCH** — High-Performance Nintendo Switch & Switch 2 Emulation

</div>
