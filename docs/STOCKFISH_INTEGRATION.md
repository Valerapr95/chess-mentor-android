# Stockfish integration status

The Android application includes a UCI protocol parser, a bounded-time process session, three difficulty presets and an Android executable locator. **No Stockfish binary is currently packaged.** The user interface must not claim that computer play is available.

## Packaging contract

An audited Android-compatible executable should be packaged for each supported ABI at `app/src/main/jniLibs/<abi>/libstockfish.so`. The executable name is used only for Android's native library extraction; it is launched as a process, not loaded with JNI. Verify Android API compatibility, executable permissions, ABI, PIE requirements, runtime launch and UCI handshake on physical devices. The build must not silently substitute an arbitrary third-party executable.

## Required release evidence

- Official upstream Stockfish source tag and exact commit.
- Source URL, complete corresponding source and build scripts for the exact shipped binary.
- Compiler, NDK, ABI, build flags, NNUE network provenance and binary SHA-256.
- GPLv3 license and copyright notices; review license compatibility of the distributed application.
- CI tests and physical-device launch tests for every supported ABI.
- Offline test: `uci` -> `uciok`, `isready` -> `readyok`, legal `bestmove`, timeout, cancellation, and new-game reset.

Official source: https://github.com/official-stockfish/Stockfish
Official build documentation: https://official-stockfish.github.io/docs/stockfish-wiki/Compiling-from-source.html

The `AndroidStockfish` locator fails explicitly when the binary is absent. Do not advertise offline computer play until the actual APK has passed device testing.
