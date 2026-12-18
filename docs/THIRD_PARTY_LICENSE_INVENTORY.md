# NEXUS Third-Party License and Provenance Inventory

**Review date:** 2026-12-18  
**Branch:** `feature/nexus-premium-foundation`  
**Status:** Partial inventory; not a legal opinion or completed redistribution audit.

## Identified license markers

| Component / content | Repository evidence | License marker | Notes |
|---|---|---|---|
| NEXUS / inherited PCSX2-derived project | Root `LICENSE`; `app/src/main/cpp/pcsx2/COPYING.GPLv3` | GPL-3.0 | Confirm exact covered source set, modifications, corresponding-source offer, and binary distribution obligations for every shipped ABI. |
| Qualcomm SGSR | Root `LICENSE.SGSR` | BSD-3-Clause | Copyright notice identifies Qualcomm Innovation Center, Inc. (2023). |
| Arm astc-encoder | `app/src/main/cpp/ARM_ANDROID/third_party/astc-encoder/VERSION.txt`; `LICENSE.txt` | Apache-2.0 | Version marker: 5.7.0, upstream commit `baff485`. Preserve NOTICE/attribution requirements where applicable. |
| Capstone | `app/src/main/cpp/ARM_ANDROID/third_party/capstone/LICENSE.TXT` | BSD-style 3-clause | Copyright notice identifies COSEINC (2013). |
| Lora font | `app/src/main/assets/licenses/OFL-Lora.txt` | SIL Open Font License | Include font copyright and OFL text with distribution. |
| Oswald font | `app/src/main/assets/licenses/OFL-Oswald.txt` | SIL Open Font License | Include font copyright and OFL text with distribution. |
| Press Start 2P font | `app/src/main/assets/licenses/OFL-PressStart2P.txt` | SIL Open Font License | Include font copyright and OFL text with distribution. |
| Space Mono font | `app/src/main/assets/licenses/OFL-SpaceMono.txt` | SIL Open Font License | Include font copyright and OFL text with distribution. |

## Additional vendored license files found

The repository tree contains license/copyright markers for the following vendored projects. Each exact license text and the shipped/compiled source subset still requires review:

- `app/src/main/cpp/ARM_ANDROID/third_party/libadrenotools/LICENSE`
- `app/src/main/cpp/ARM_ANDROID/third_party/libadrenotools/lib/linkernsbypass/LICENSE`
- `app/src/main/cpp/ARM_ANDROID/third_party/oaknut/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/SDL3/LICENSE.txt`
- `app/src/main/cpp/pcsx2/3rdparty/SDL3/src/hidapi/LICENSE.txt`
- `app/src/main/cpp/pcsx2/3rdparty/SDL3/src/video/yuv2rgb/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/cpuinfo/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/cubeb/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/d3d12memalloc/LICENSE.txt`
- `app/src/main/cpp/pcsx2/3rdparty/discord-rpc/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/ffmpeg/COPYING.GPLv2`, `COPYING.GPLv3`, `COPYING.LGPLv2.1`, `COPYING.LGPLv3`, `LICENSE.md`
- `app/src/main/cpp/pcsx2/3rdparty/fmt/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/freetype/LICENSE.TXT`
- `app/src/main/cpp/pcsx2/3rdparty/googletest/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/harfbuzz/COPYING`
- `app/src/main/cpp/pcsx2/3rdparty/imgui/LICENSE.txt`
- `app/src/main/cpp/pcsx2/3rdparty/libchdr/LICENSE.txt`
- `app/src/main/cpp/pcsx2/3rdparty/libwebp/COPYING`
- `app/src/main/cpp/pcsx2/3rdparty/libzip/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/lz4/lz4/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/lzma/LICENSE.txt`
- `app/src/main/cpp/pcsx2/3rdparty/plutosvg1/LICENSE` and `plutovg/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/promptfont/LICENSE.txt`
- `app/src/main/cpp/pcsx2/3rdparty/rainterface/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/rapidjson/license.txt`
- `app/src/main/cpp/pcsx2/3rdparty/rcheevos/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/soundtouch/COPYING.TXT`
- `app/src/main/cpp/pcsx2/3rdparty/vulkan/LICENSE.md` and `vulkan/include/LICENSE.txt`
- `app/src/main/cpp/pcsx2/3rdparty/winwil/LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/xbyak/xbyak/COPYRIGHT`
- `app/src/main/cpp/pcsx2/3rdparty/zstd/zstd/COPYING` and `LICENSE`
- `app/src/main/cpp/pcsx2/3rdparty/zydis/LICENSE` and `zydis/dependencies/zycore/LICENSE`
- `app/src/main/cpp/pcsx2/bin/resources/upscale/raisr/LICENSE.Intel`

## Still unresolved

1. Classify every listed license and any nested notices; FFmpeg has multiple possible licensing modes and must be mapped to the exact enabled build configuration.
2. Map each vendored component to the source files and binaries actually compiled/shipped in each Android ABI.
3. Record upstream repository, immutable revision/tag, local patch set, copyright holder, SPDX identifier, and required attribution for every component.
4. Inspect Gradle/Maven dependencies and optional Discord SDK AAR/shared libraries for license and redistribution terms.
5. Verify the generated APK/AAB contains all required license texts and notices.
6. Confirm corresponding-source and offer-for-source obligations for the GPL-covered distribution.

**Exit criterion:** Do not mark the license gate complete until the per-component matrix and packaged notice audit are reviewed. This file records discovered markers; it does not claim every dependency is cleared.
