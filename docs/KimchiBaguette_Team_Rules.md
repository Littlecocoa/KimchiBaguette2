# KimchiBaguette: Team Rules (must-read)

> **Last updated 2026-12-01.** One page with every rule the team must follow for
> the rest of the final project. Details live in
> [`KimchiBaguette_Git_Workflow.md`](KimchiBaguette_Git_Workflow.md) and the test
> plans. **Where this page and an older document disagree, this page wins.**
> Items marked *(proposed)* need team agreement before they apply.

## 1. Where we work

| What | Where |
| --- | --- |
| Code | [`Littlecocoa/KimchiBaguette2`](https://github.com/Littlecocoa/KimchiBaguette2), branch `main` |
| Tasks | Jira project **KAN** (board, sprints, bugs) |
| Specs | `docs/KimchiBaguette_Retro_Polish_PRD.md` (F1–F3), `docs/KimchiBaguette_Pause_PRD.md` (Pause) |
| Meetings | Discord, Mon / Tue / Thu 15:00 KST (Korean team) |

**Never open a PR against the course repository** (`oh-gnues/Invaders-SDP-24592`).

## 2. Jira

1. **Issue first.** No work starts without a Jira issue. Jira gives the key (`KAN-<n>`); never invent one.
2. **Status flow:** To Do → In Progress → **In Review** (move it yourself when you open the PR) → **Done**.
3. **Done is automatic.** When a PR is merged, every `KAN-<n>` key in its **title** is moved to Done by a Jira automation rule.
   → Put **only the keys that PR actually finishes** in the title. A key mentioned "for reference" will be closed too.
4. **Talk in the issue.** Decisions and review outcomes go in the Jira issue as a comment, not only in chat.

### Definition of Done

| Issue type | Done when |
| --- | --- |
| Task / Subtask | Its PR is merged into `main` (CI green, reviewed) |
| Story | All its tasks are Done **and** a non-author has posted an acceptance result comment |
| Test issue (`min-test`) | The evidence it asks for is attached or written as a comment |
| Bug | Fix PR merged **with a test that catches the bug**; linked GitHub issue closed (§8) |

## 3. Branches and commits

| Kind | Branch | Commit / PR title |
| --- | --- | --- |
| Feature / task | `feature/kan-<n>-short-name` | `KAN-<n> Short description` |
| Bug fix | `fix/kan-<n>-short-name` | `KAN-<n> [Fix] Short description` |

- The `[Type]` tag (`[Feat]` `[Fix]` `[Test]` `[Docs]` …) is optional, **the `KAN-<n>` key is not**.
- Subject line: say what changed, imperative, about 50 characters. `KAN-3 fix stuff` is not acceptable.

## 4. Pull requests and merging

1. **No direct pushes to `main`.** Everything goes through a PR.
2. Before asking for review:
   - **CI is green** (GitHub Actions: `clean build` on Ubuntu and Windows, Java 17).
   - You **ran the game** and checked your feature and nearby features.
   - New JUnit 5 tests are picked up automatically. A new `main()`-style smoke test must be added to `smokeTestClasses` in `build.gradle`, or CI fails.
   - Your branch is up to date with `main`.
3. PR description: `### Changes` and `### Test` (one line each is fine for small PRs).
4. **Squash and Merge.** Delete the branch afterwards when convenient.
5. **Merge only green PRs.**

## 5. Review

1. **Gameplay code needs one approving review** from a teammate who is not the author. Docs-only and trivial changes may be self-merged.
2. **Submit the review formally**: *Files changed → Review changes → Approve / Request changes*. Comment-only reviews leave no record and do not count.
3. **The reviewer builds and runs it locally first.**
4. Tag comments **`[blocker]`** (must fix before merge) or **`[suggestion]`** (optional).
5. If someone requested changes, **that person re-checks** before the PR is merged.
6. **Team split:** the Korean team reviews F1–F3 PRs, the French team reviews Pause PRs. *(proposed)* A PR that touches both teams' code needs one reviewer from each team.

## 6. Conflicts

- The **author** resolves conflicts on their own branch, never on `main`.
- Never delete or overwrite someone else's code to make a conflict go away; resolve it together.
- **Run the game again after resolving**, and wait for CI.

## 7. Testing phase (Sprint 2)

1. Two test teams, same 11 steps: **Team 1 (Korea)** tests F1–F3 (KAN-63 to KAN-73), **Team 2 (France)** tests Pause (KAN-15). Each team assigns its own owners.
2. Labels: `min-test` + lecture label (`lecture-w01-02` … `lecture-w12`); Team 2 also adds `team2`.
3. **Every test record includes the commit hash** (`git rev-parse --short HEAD`), date, OS and screen size.
4. **Acceptance tests are run by someone who did not write the code.** Post the result on the Story:
   `description / requirement / expected / pass-fail / date / reason if failed`.
5. **Every failure is recorded as described in §8.** Severity: `blocker` (crash, cannot play) / `major` (an acceptance criterion fails) / `minor` (cosmetic).
6. Test count and line coverage must not drop below the baseline (466 tests, 69.1% on 2026-12-01; re-measured after each merge).

## 8. Issue management (bugs and review findings)

**Jira is where we manage the project.** Every problem gets **both** a Jira issue and a GitHub issue, linked to each other, including problems found in PR review that are fixed inside the same PR.

| Where the problem is found | What to do |
| --- | --- |
| Testing (unit, integration, acceptance, regression) | Jira Bug + GitHub issue |
| PR review | Review comment (`[blocker]` / `[suggestion]`) **+** Jira Bug **+** GitHub issue |

**Steps**

1. **Jira first.** Create a Bug in KAN and note its key (e.g. `KAN-80`): repro steps, environment (commit hash, OS, screen size), expected vs. actual, severity.
2. **GitHub issue.** Title `KAN-80 Short description`, label `bug`, body with the Jira link and repro steps.
3. **Link back.** Paste the GitHub issue link in the Jira Bug as a comment.
4. **Fix.**
   - Found in testing: branch `fix/kan-80-short-name`, PR title `KAN-80 [Fix] Short description`.
   - Found in review and fixed in the same PR: **add `KAN-80` to that PR's title** next to its own key.
   - In both cases, the PR body starts with `Closes #<GitHub issue number>`.
5. **Merge closes both.** GitHub closes the issue (`Closes #n`), and the Jira automation moves `KAN-80` to Done.
6. Fill in the cause and the regression test name in the Jira Bug before or right after the merge.

## 9. Freeze and release *(proposed dates)*

| When | Rule |
| --- | --- |
| **12/2 feature freeze** | All feature PRs merged. After this, only `fix/` PRs (one Bug = one PR) go into `main`. |
| **12/5 `v1.0`** | Once the exit criteria pass, one annotated tag `v1.0` is created and pushed (owner: KAN-63). Team 2 does not tag. |
| After `v1.0` | Only `blocker` fixes are merged. |
| **12/7 23:59** | Final team submission. |

## 10. Communication

- Anything that affects **both teams** is announced **in English in both team chats**.
- Work that crosses teams (e.g. KAN-44) must have **one owner and a due date** in Jira.
- If you cannot finish an assigned issue, say so in the issue before its due date.

## 11. Open decisions

- [ ] Who accepts/rejects the Pause story KAN-15: Team 1 (KAN-67) or Team 2 (T5)
- [ ] Keep old Sprint 2 issues KAN-47–56 as parents of KAN-63–73, or close them as duplicates
- [ ] Turn on branch protection for `main` (require PR + passing CI, no required approval count)
- [ ] Confirm the freeze (12/2) and `v1.0` (12/5) dates
