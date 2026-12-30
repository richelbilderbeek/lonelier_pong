# Lonelier Pong

Lonelier Pong is a pong game for one player
and one of [Richèl Bilderbeek's games](https://richelbilderbeek.github.io/games).
You are both the left and the right player.

![Lonelier Pong, version 1.2](screenshots/LonelierPong_1_2.png)

- [Play it in your browser](play.md)
  or at [itch.io](https://richelbilderbeek.itch.io/lonelier-pong)
- [Download the Windows version](https://richelbilderbeek.github.io/lonelier_pong/lonelier_pong_windows.zip): unzip it and run `lonelier_pong.exe`
- [Download the Debian package](https://richelbilderbeek.github.io/lonelier_pong/lonelier_pong.deb), for Debian 13 and Ubuntu 24.04 or newer:
  see [how to install it](#install-on-debian-and-ubuntu)

Lonelier Pong is written in Processing.

The name and gameplay of Lonelier Pong are inspired by
[Thijs van Beers](https://github.com/thijsvb)'
smash hit
[LonelyPong](https://github.com/thijsvb/thijsvb.github.io/tree/master/LonelyPong).

## How to play

Keep the ball in the game:

- Left arrow key: put the paddle at the left
- Right arrow key: put the paddle at the right
- Escape: quit, in the desktop version

## Install on Debian and Ubuntu

Download and install the package:

```bash
wget https://richelbilderbeek.github.io/lonelier_pong/lonelier_pong.deb
sudo apt install ./lonelier_pong.deb
```

Then start Lonelier Pong from the menu, or run `lonelier_pong`.
To remove it again, run `sudo apt remove lonelier-pong`.
