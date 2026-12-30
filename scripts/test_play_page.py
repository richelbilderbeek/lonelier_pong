#!/usr/bin/env python3
"""Play the browser version of the game on the 'Play' page of a built website.

Usage: test_play_page.py <URL of the play page>

The ball must move and bounce when the paddle is at its side.
The paddle must follow the arrow keys.
"""
import sys
import time

import cv2
import numpy
from playwright.sync_api import sync_playwright

TIMEOUT_SECS = 60
HEIGHT = 100


def main():
    url = sys.argv[1]
    errors = []
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch()
        page = browser.new_page(viewport={"width": 1280, "height": 900})
        page.on("pageerror", lambda error: errors.append(str(error)))
        page.goto(url)
        frame = page.locator("iframe")

        def look():
            """Get the place of the paddle, 'left' or 'right', and the ball."""
            data = numpy.frombuffer(frame.screenshot(), numpy.uint8)
            gray = cv2.imdecode(data, cv2.IMREAD_GRAYSCALE)
            is_dark = gray < 128
            # Ignore the border around the game
            is_dark[:, :2] = is_dark[:, -1:] = False
            lines = numpy.flatnonzero(is_dark[2:-2].mean(axis=0) > 0.95)
            if len(lines) == 0 or len(lines) > 10:
                return None, None
            paddle = "left" if lines[0] < 300 else "right"
            # Halfway its height, the ball has a left and a right edge
            row = is_dark[HEIGHT // 2].copy()
            row[lines.min() - 1:lines.max() + 2] = False
            edges = numpy.flatnonzero(row)
            if len(edges) == 0:
                return paddle, None
            return paddle, (int(edges[0]) + int(edges[-1])) // 2

        def wait_for(what, is_good):
            print(f"Waiting for {what}")
            deadline = time.time() + TIMEOUT_SECS
            state = look()
            while time.time() < deadline:
                if None not in state and is_good(*state):
                    print(f"The paddle is at the {state[0]}, "
                          f"the ball at {state[1]}")
                    return
                time.sleep(0.05)
                state = look()
            raise AssertionError(f"No {what}, but {state}")

        wait_for("the game", lambda paddle, ball: paddle == "right")
        frame.click()
        page.keyboard.press("ArrowLeft")
        wait_for("the paddle at the left", lambda paddle, _: paddle == "left")
        page.keyboard.press("ArrowRight")
        wait_for("the paddle at the right",
                 lambda paddle, _: paddle == "right")
        wait_for("the ball near the paddle", lambda _, ball: ball > 500)
        page.keyboard.press("ArrowRight")
        # Without a bounce, the ball would start in the middle again
        wait_for("the ball to come back", lambda _, ball: 400 < ball < 480)
        page.keyboard.press("ArrowLeft")
        wait_for("the ball at the left", lambda _, ball: ball < 100)
        wait_for("the ball to come back", lambda _, ball: 120 < ball < 200)
        assert not errors, errors
        browser.close()
    print("OK: the game can be played")


if __name__ == "__main__":
    main()
