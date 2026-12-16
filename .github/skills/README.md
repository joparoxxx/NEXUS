# NEXUS Copilot Skill System

Original project-specific Agent Skills for GitHub Copilot and other compatible coding agents.

| Skill | Use for |
|---|---|
| nexus-master | Planning, repository audit, coordination and handoff |
| emulator-core | PCSX2-derived core integration, lifecycle and compatibility |
| cpp-jni | Kotlin/C++ boundary, JNI, native memory and threading |
| graphics-rendering | Vulkan/OpenGL, surfaces, shaders and renderer diagnostics |
| performance-profiling | Perfetto, CPU/GPU profiling, frame pacing and thermal analysis |
| compose-ui | Jetpack Compose, state, accessibility and responsive design |
| save-input-audio | Save states, memory cards, controllers, touch input and audio |
| android-qa-release | Gradle, tests, CI, APK inspection and release readiness |
| security-privacy | Permissions, user data, dependencies and licenses |

## External references
These are references, not bundled or copied skill content:
- Google Android Skills: https://github.com/android/skills — Apache-2.0.
- Android Skills documentation: https://developer.android.com/tools/agents/android-skills
- Chris Banes Kotlin/Compose skills: https://github.com/chrisbanes/skills — MIT.
- GuillemRoca Android Agent Skills: https://github.com/GuillemRoca/agent-skills-android — MIT.

Review each external skill's current contents, license, relevance and dependencies before adopting it. Do not bulk-copy third-party skills. Avoid skills that assume libraries or architecture absent from NEXUS.

## Usage
Ask Copilot to read .github/copilot-instructions.md and the relevant skill. Compatible agents may automatically select skills from this directory. If automatic discovery does not happen, reference the exact SKILL.md path in the task prompt.
