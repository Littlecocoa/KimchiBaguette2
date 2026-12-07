# KimchiBaguette2 — Space Invaders: Retro Polish + Pause

[![CI](https://github.com/Littlecocoa/KimchiBaguette2/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Littlecocoa/KimchiBaguette2/actions/workflows/ci.yml)
[![Release](https://img.shields.io/badge/release-v1.0-blue)](https://github.com/Littlecocoa/KimchiBaguette2/releases/tag/v1.0)

> Software Development Practices (CSE2024) · 2026-2 · Section 24592 · Team 9 **KimchiBaguette**
> Final release **`v1.0`** = commit `328d16e` (2026-12-05) · Jira project `KAN`

The course's Java Space Invaders (based on [RobertoIA/Invaders](https://github.com/RobertoIA/Invaders)) felt **too retro: dated and not immersive**. In three weeks (11/17–12/6), two sub-teams fixed that:

- **Team 1, Retro Polish** (5 members): boss dialogue, screen shake, fullscreen.
- **Team 2, Pause** (4 members): a real pause.

We treated the **process** as part of the deliverable: requirements → Jira → branch → PR → review → CI → acceptance test → release.

---

## At a glance

| | |
| --- | --- |
| **73** Jira issues up to `v1.0`, all done | **35** merged PRs, every one linked to a `KAN` key |
| **25 / 35** PRs with review or discussion comments (21 with a formal GitHub review) | **111** CI runs (Ubuntu + Windows, Java 17), `main` never red |
| **517** JUnit tests, 0 failures · line coverage 72.5%, branch 64.9%¹ | **2** bugs found in testing, both fixed and re-tested · **3** sprints |
| **3.9 h** median PR open → merge (midterm project: 4.5 h) | **1.38×** test vs. product lines added (+3,816 / +2,769, Sprint 0 → `v1.0`) |

<sub>Jira, PR and CI counts as of 2026-12-07. ¹ From the CI report (JaCoCo, Linux) of the `v1.0` commit `328d16e`.</sub>

### Where to find the evidence

| What | Where |
| --- | --- |
| Requirements and acceptance criteria | [Retro Polish PRD](docs/KimchiBaguette_Retro_Polish_PRD.md) · [Pause PRD](docs/KimchiBaguette_Pause_PRD.md) |
| Team rules (branches, PRs, review, issues, release) | [Team Rules](docs/KimchiBaguette_Team_Rules.md) · [Git Workflow](docs/KimchiBaguette_Git_Workflow.md) |
| Issues, sprints, WBS / Gantt, test results | Jira `KAN` (KAN-63–73: test plan · KAN-67: sprint review and retrospective) |
| Pull requests and reviews | [Closed PRs](https://github.com/Littlecocoa/KimchiBaguette2/pulls?q=is%3Apr+is%3Aclosed) |
| Bug reports | [Issues #34, #35](https://github.com/Littlecocoa/KimchiBaguette2/issues?q=is%3Aissue) |
| CI | [GitHub Actions](https://github.com/Littlecocoa/KimchiBaguette2/actions) · [ci.yml](.github/workflows/ci.yml) |
| Release | [v1.0](https://github.com/Littlecocoa/KimchiBaguette2/releases/tag/v1.0) |

---

## Features

| | Feature | What the player sees | Jira |
| --- | --- | --- | --- |
| F1 | **Boss dialogue** | The boss speaks in a speech bubble on entrance, phase change, special attack and defeat. Each line shows for 2.5 s, and the defeat line always wins. The bubble wraps, stays on screen, and flips below the HUD. | KAN-12 |
| F2 | **Screen shake + accessibility** | The screen shakes on hits, explosions and boss events. Strength can be set to **Off / Low / Normal** in *Settings → Gameplay*, with keyboard or mouse. | KAN-13 |
| F3 | **Fullscreen, whole-number scaling** | The game is drawn at the largest whole-number scale and centred with black letterboxes. The mouse still hits the right place. | KAN-14 |
| P | **Pause** (Team 2) | **ESC** freezes the game clock, timers, bullets and music. The menu offers Resume / Settings / Abandon run. | KAN-15 |

| Key | Action |
| --- | --- |
| `ESC` | Pause / resume |
| `F11` | Fullscreen on/off (macOS: `fn`+`F11` or the green window button) |
| `F9` | Window scale 1x → 2x → 3x |

---

## Quick start

Requires **JDK 17, 21 or 25** (the build targets Java 17; CI runs on JDK 17).

```bash
sh ./gradlew run        # play   (Windows: .\gradlew.bat run)
sh ./gradlew check      # all tests, format check, coverage report
```

Reports: `build/reports/tests/test/index.html` (JUnit), `build/reports/jacoco/test/html/index.html` (coverage). More: [docs/BUILDING.md](docs/BUILDING.md).

---

## How we worked

| Practice | What we did |
| --- | --- |
| **Requirements** | One PRD per feature with acceptance criteria. Each feature got a dedicated owner for its new files, so parallel work rarely conflicted. |
| **Process (Scrum)** | Sprint 0 setup → Sprint 1 development → Sprint 2 testing, with a WBS / Gantt baseline in Jira. |
| **Contracts first** | Empty stubs for shake, dialogue and game clock were merged first (KAN-57), so five people could build in parallel. |
| **Configuration management** | GitHub Flow: `feature/kan-<n>-name` → PR titled `KAN-<n> …` → review → CI ("Java 17 Gradle build" on Ubuntu + Windows) → squash merge. Merging a PR moves its Jira issue to Done automatically. |
| **Testing** | V-model mapping (KAN-65), cyclomatic complexity (KAN-69), basis path (KAN-72), boundary values / equivalence classes (KAN-73), unit tests (KAN-66), and acceptance tests run by a non-author (KAN-71). |
| **Defect tracking** | A bug found in review or testing becomes a Jira **Bug** plus a GitHub Issue, then one `fix/` branch and PR with a regression test: KAN-77 (#35 → #36), KAN-76 (#34 → #38). |

### What did not go well, and what we changed

| Problem | What we changed | Result |
| --- | --- | --- |
| Sprint 1 closed 4 days late (planned 11/29, closed 12/3) | Cut Sprint 2 to a minimal test plan (KAN-63–73) | `v1.0` shipped on time (12/5) |
| Reviews checked one feature at a time and missed a shake × fullscreen bug | A non-author integration acceptance test across features | Bug KAN-77 found, fixed and re-tested the same day |
| Decisions lived only in chat and meetings | Issue-management rule: Jira Bug + GitHub Issue, evidence in issue comments | Jira comments 5 → 42, bugs 0 → 2 (both fixed) |

---

## Team and contributions

Each member is described the same way: what they **built** and what they **found and fixed**. Team 1's process contributions are listed below its table.

### Team 1 — Retro Polish

| Member | Role | Built | Found & fixed |
| --- | --- | --- | --- |
| **Yongwon Kim**<br>[@YitWub](https://github.com/YitWub) | Coordinator · F3 | Whole-number scaling, fullscreen, letterbox, mouse mapping (KAN-32–36, KAN-53, KAN-62); shared M0 contracts (KAN-57) | Fill path at 36 ms/frame, fixed before merge (#21); 1x drawing on Windows (#18) |
| **Chaemin Oh**<br>[@Littlecocoa](https://github.com/Littlecocoa) | Repo & Jira admin · F2-A | Trauma-based screen shake engine (KAN-25, KAN-26) | Stacked explosion trauma (KAN-61); Bug KAN-76, fixed test-first (#38) |
| **Junah Noh**<br>[@noh1216](https://github.com/noh1216) | Jira baseline · F1-A | Dialogue lines, event filter, timing, queue, defeat priority (KAN-18–21) | Spawn line hidden by the countdown; misread trigger reworked after review (#11) |
| **Yoon-ah Ji**<br>[@jiyoonah](https://github.com/jiyoonah) | F1-B | Speech bubble: rendering, wrapping, clamping, HUD flip (KAN-22–24) | Defeat line vanishing after 0.5 s; Bug KAN-77, shake in the letterbox (#36) |
| **Jiye Kwon**<br>[@kwon-jiye](https://github.com/kwon-jiye) | F2-B | Shake triggers on 14 events, Gameplay Settings with shake strength (KAN-28–31) | First-frame decay bug; settings screen closing on click |

**Process contributions**
- **Yongwon Kim:** wrote the Retro Polish and Pause PRDs and the minimal test plan; tagged `v1.0` (KAN-63).
- **Chaemin Oh:** proposed and wrote the Team Rules and issue-management rule (KAN-74, KAN-75); ran Jira sprints and automation; led the Sprint 2 review and retro (KAN-67); proposed this README.
- **Junah Noh:** built the 50-issue backlog baseline before Sprint 1 (KAN-10); boundary-value tests (KAN-73); reviewed the bug fix (KAN-70).
- **Yoon-ah Ji:** found integration bugs in reviews (#20, #25); basis path analysis (KAN-72).
- **Jiye Kwon:** V-model mapping (KAN-65) and V&V acceptance summary (KAN-71).

### Team 2 — Pause

| Member | Built | Found & fixed / Tests |
| --- | --- | --- |
| **Julie Znaor**<br>[@JulieZnaor](https://github.com/JulieZnaor) | Clock contract and `GameClock`, so timers and buffs freeze (KAN-37, KAN-38, KAN-46) | Timers missing from the plan; a shot fired on Resume (KAN-44); regression suite (KAN-52) |
| **Félicie Pene**<br>[@feliciepene](https://github.com/feliciepene) | Pause state, ESC toggle, freeze and music pause (KAN-39, KAN-40) | CI build failure fixed before merge (#16) |
| **Lena Matejic**<br>[@Lenamtj](https://github.com/Lenamtj) | Pause menu and Settings from pause (KAN-41, KAN-43) | Held keys and clicks leaking between screens |
| **Édouard Brami**<br>[@EdouardBrami](https://github.com/EdouardBrami) | Abandon run with confirmation (KAN-42) | Pause tests (KAN-45); Team 2 acceptance result (KAN-15) |

---

## Project structure

| Path | Feature | What it does |
| --- | --- | --- |
| `src/boss/dialogue/` | F1 | Dialogue lines, event filter, timing and queue |
| `src/vfx/ScreenShake.java` | F2 | Trauma-based shake engine |
| `src/screen/GameplaySettingsScreen.java` | F2 | Difficulty and shake strength settings |
| `src/engine/Frame.java`, `DisplayConfig.java` | F3 | Whole-number scaling, fullscreen, mouse mapping |
| `src/engine/DrawManager.java` | F1 · F3 | Speech bubble drawing, render pipeline |
| `src/engine/GameClock.java` | Pause | Game time that stops while paused |
| `src/screen/GameScreen.java`, `InfiniteGameScreen.java` | F2 · Pause | Shake triggers, pause state and pause menu |
| `test/` | all | JUnit 5 and registered standalone tests (`boss/`, `engine/`, `screen/`, `entity/`, `vfx/`) |
| `docs/` | — | PRDs, team rules, Git workflow, clock contract, build guide |
| `.github/workflows/ci.yml` | — | CI on Ubuntu + Windows |

---

## Attribution and Licensing

This course project is based on [RobertoIA/Invaders](https://github.com/RobertoIA/Invaders). The upstream repository does not currently declare an open-source license. This repository therefore does not assert a new open-source license over the upstream code or third-party assets. Any permission or licensing terms confirmed by the relevant rights holders should be documented here before redistribution beyond the permissions provided through GitHub.

The bundled `res/font.ttf` is **Space Invaders** by [kylemaoin](https://fontstruct.com/fontstructions/show/282751/space_invaders_9) (© 2010), shared under [Creative Commons Attribution-ShareAlike 3.0](https://creativecommons.org/licenses/by-sa/3.0/). It came from the [official FontStruct download](https://fontstruct.com/fontstructions/download/282751); its font data is unchanged, and its filename was changed from `space-invaders.ttf` to `font.ttf` to match the game's resource lookup. The accompanying [license](res/font-license/license.txt) and [readme](res/font-license/readme.txt) are included as required by that download. This license applies to the font, not to the upstream game code or other assets. Verify those assets' licenses separately before redistributing them.
