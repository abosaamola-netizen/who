# Who Hacked the Campus? — Android (Java)

Cybersecurity investigation game, 14 screens, 4 levels. Java + XML, no third-party libraries
(only AndroidX AppCompat and RecyclerView).

## How to run
1. Android Studio -> File -> Open -> choose the `WhoHackedTheCampus` folder.
2. Wait for Gradle Sync (it downloads Gradle 8.7 and SDK 34 automatically if missing; needs internet once).
3. Press Run on an emulator or a phone (Android 7.0+).

## Screens -> files
| # | Screen | File |
|---|--------|------|
| 1 | Splash | SplashActivity |
| 2 | Enter name | NameActivity |
| 3 | Mission brief | MissionBriefActivity |
| 4 | Mission flow | MissionFlowActivity |
| 5 | Level 1 - Phishing Trap | Level1Activity |
| 6, 8, 10, 12 | Result / clue screens | ResultActivity (one activity, 4 types) |
| 7 | Level 2 - AI Imposter | Level2Activity |
| 9 | Level 3 - Crack the Code | Level3Activity |
| 11 | Level 4 - Stop the Hacker | Level4Activity |
| 13 | Mission complete | MissionCompleteActivity |
| 14 | Leaderboard | LeaderboardActivity |

Support classes: `GameState` (name, score, timer, Caesar cipher), `LeaderboardStore`
(saves results with SharedPreferences/JSON), `BaseActivity` (timer, locked back button, selectable rows).

## Game rules
* Answers: Level 1 = sender domain + urgent threat + link. Level 2 = password + verification code.
  Level 3 = `LAB-4` (ODE-4 shifted 3 letters backward). Level 4 = server `LAB-4` and the order
  Isolate -> Block IP -> Scan -> Restore.
* Score: 25 points per level, -5 for every wrong attempt in that level (minimum 10). Perfect run = 100.
* Timer: starts when Level 1 starts, stops when Level 4 is finished (minutes : seconds).
* Leaderboard: higher score first; equal score -> faster time ranks higher.

## Easy edits
* University name / fake e-mail domain: `res/values/strings.xml` (search for `LU` and `lu-`).
* Splash photo: `res/drawable-nodpi/splash_bg.jpg`.
* Colors: `res/values/colors.xml`.
