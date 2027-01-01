<!-- markdownlint-disable MD013 --><!-- Tables cannot be split up over lines, hence will break 80 characters per line -->

# Requirements

These are the requirements of Lonelier Pong.
The status of a requirement is 'Done' or 'To do'.
Its proof links to the proof that it is done, or to its GitHub issue.

## 1. Requirements

The requirements of these requirements.

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R1.1 | All requirements are kept in `docs/requirements.md`, in a table for each section | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L169) |
| R1.1.1 | A table of requirements has the columns 'ID' (such as `R1.1`), 'Requirement' (its text), 'Status' and 'Proof' | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L177) |
| R1.1.2 | The status of a requirement is 'Done' or 'To do' | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L187) |
| R1.1.3 | The 'Proof' column links to one or more pieces of proof that the requirement is done: a test in the code, a screenshot or a GitHub issue that has been closed with success | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L197) |
| R1.1.4 | The pieces of proof are numbered, e.g. '1, 2, 3' | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L216) |
| R1.1.5 | The proof for a requirement with the 'To do' status always links to a GitHub issue | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L230) |
| R1.2 | Each requirement has a number, `Ra.b`, where `a` is its section and `b` its place in the section (and `Ra.b.c` for a part of a requirement) | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L240) |
| R1.2.1 | Each requirement that is done, and can be tested by code, is tested by one minimal test, of which the documentation says which requirement it tests, such as `/// Tests R1.2: ...` | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L250) |
| R1.3 | The section headings are numbered successively, starting at 1, such as '1. Requirements'. The requirements of a section start with the number of their section, such as `R1.`, and are numbered successively, as are their parts | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L266) |
| R1.4 | When a requirement mentions another section, such as [the screen](#4-screen) or [the website](#8-website), it links to that section | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L290) |

## 2. Game

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R2.1 | Lonelier Pong is a pong game for one player, who is both the left and the right player | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L309) |
| R2.2 | The goal is to keep the ball in the game | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L325) |
| R2.3 | The game is played with the left and right arrow keys | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L332) |
| R2.4 | The goal of the game is to be simple and fun and not too serious | Done | [1](screenshots/LonelierPong_1_2.png) |
| R2.5 | The name and gameplay are inspired by Thijs van Beers' LonelyPong. Lonelier Pong tries to top the loneliness and sadness of the original. [The FAQ](faq.md) describes this | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L350) |

## 3. Rules

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R3.1 | The ball starts in the middle and moves to the right, at a constant speed and in a straight line | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L361) |
| R3.2 | The left arrow key puts the paddle at the left, the right arrow key puts it at the right. It starts at the right | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L377) |
| R3.3 | The ball bounces when the paddle is at the side the ball arrives at | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L391) |
| R3.4 | When the paddle is at the other side, the ball starts in the middle again and moves in the same direction. The paddle is put at that side, so that the player can always continue | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L408) |

## 4. Screen

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R4.1 | The game is 600 x 100 pixels | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L430) |
| R4.2 | The ball is a white circle with a black edge, that is as high as the screen | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L447), [2](screenshots/LonelierPong_1_2.png) |
| R4.3 | The paddle is a black line, that is as high as the screen | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L465), [2](screenshots/LonelierPong_1_2.png) |
| R4.4 | All that can be seen is drawn by the game itself | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L476) |

## 5. Technical

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R5.1 | The code is at <https://github.com/richelbilderbeek/lonelier_pong> | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L484) |
| R5.2 | Written in Processing 4 | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L491) |
| R5.3 | The browser version is the same code, run by Processing.js | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L499) |
| R5.4 | The game is free software, with the GPL 3.0 license | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L507) |
| R5.5 | Lonelier Pong has a 100% code coverage | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L514) |
| R5.6 | Each requirement that can be tested by code, must be tested by code. Such requirements provide proof by a direct link to the test with which the requirement is tested | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L528) |

## 6. Platforms and release

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R6.1 | The game is cross-platform: it runs on Linux and Windows | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L542) |
| R6.2 | The Windows version can be downloaded and runs without installing Java or Processing | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L549) |
| R6.3 | The game can be played in a web browser | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L557) |
| R6.4 | The game can be played on [itch.io](https://richelbilderbeek.itch.io/lonelier-pong) | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L565) |
| R6.5 | Every change to the game is uploaded to itch.io automatically | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L572) |
| R6.6 | The game can be downloaded as a Debian package, for Debian 13 and Ubuntu 24.04 or newer | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L579) |

## 7. Continuous integration

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R7.1 | A CI script checks that the game builds and that its tests pass | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L588) |
| R7.2 | A CI script checks that the code coverage is 100% | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L596) |
| R7.3 | A CI script checks that the desktop versions start and keep running | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L603) |
| R7.4 | A CI script checks that the browser version works, by playing it in a browser | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L611) |
| R7.5 | A CI script checks the style of all Markdown files | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L618) |
| R7.6 | A CI script checks the spelling of all Markdown files | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L625) |
| R7.7 | A CI script checks for broken links | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L632) |
| R7.8 | A CI script checks that the Debian package installs, runs and uninstalls on clean Debian and Ubuntu systems | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L639) |
| R7.9 | The game's code coverage is displayed as a badge in the root `README.md` file | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L647) |

## 8. Website

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R8.1 | There is a Zensical website about the game, that is updated by a CI script | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L656) |
| R8.2 | The 'Play' page has the game, playable in the browser | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L663) |
| R8.3 | The 'Devlog' page has the posts of the devlog on itch.io, newest first | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L671) |
| R8.4 | The visitors of each page are counted with GoatCounter, without using cookies | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L682) |
| R8.5 | The website has a page called 'Screenshots', which shows screenshots of new features in later releases | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L690), [2](screenshots/LonelierPong_1_2.png) |
| R8.6 | The website of the game matches the theme of the game and uses in-game sprites as elements of that theme | Done | [1](https://github.com/richelbilderbeek/lonelier_pong/blob/main/tests/lonelier_pong_test.java#L708), [2](screenshots/website.png) |
| R8.7 | Upon a new release, the devlog post is posted to LinkedIn | To do | [1](https://github.com/richelbilderbeek/lonelier_pong/issues/3) |

<!-- markdownlint-enable MD013 -->
