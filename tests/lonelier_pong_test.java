import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.Test;

import processing.awt.PGraphicsJava2D;
import processing.core.PApplet;
import processing.core.PConstants;
import processing.core.PImage;

/// The test of each requirement of Lonelier Pong, see docs/requirements.md
public class lonelier_pong_test
{
  private static final String TEST_FILE = "tests/lonelier_pong_test.java";
  private static final String REPO_URL = "https://github.com/richelbilderbeek/lonelier_pong";

  /// The requirements that cannot be tested by code, for example because these are
  /// a matter of taste. These have another kind of proof, such as a screenshot
  private static final Set<String> UNTESTABLE_REQUIREMENTS = Set.of("R2.4");

  /// A row in a table of requirements
  private record requirement(String id, String text, String status, String proof) {}

  // Reading files

  private static String read(final String filename) throws IOException
  {
    return Files.readString(Path.of(filename));
  }

  /// All first captures of a regular expression in a text
  private static List<String> find_all(final String text, final String pattern)
  {
    final List<String> found = new ArrayList<>();
    final Matcher matcher = Pattern.compile(pattern, Pattern.MULTILINE).matcher(text);
    while (matcher.find()) found.add(matcher.group(1));
    return found;
  }

  private static List<requirement> read_requirements() throws IOException
  {
    final List<requirement> requirements = new ArrayList<>();
    final Matcher row = Pattern.compile(
      "^\\| (R\\d\\S*) \\| (.*) \\| ([^|]*) \\| ([^|]*) \\|$", Pattern.MULTILINE
    ).matcher(read("docs/requirements.md"));
    while (row.find())
    {
      requirements.add(new requirement(row.group(1), row.group(2), row.group(3), row.group(4)));
    }
    return requirements;
  }

  /// The section headings, without '## '
  private static List<String> read_headings() throws IOException
  {
    return find_all(read("docs/requirements.md"), "^## (.*)$");
  }

  /// The number of the line at which each requirement is tested.
  private static TreeMap<String, List<Integer>> find_requirement_tests() throws IOException
  {
    final TreeMap<String, List<Integer>> tests = new TreeMap<>();
    final Pattern documentation = Pattern.compile("^ */// Tests (R[\\d.]*\\d): .*");
    int line_number = 0;
    for (final String line: read(TEST_FILE).split("\n"))
    {
      ++line_number;
      final Matcher matcher = documentation.matcher(line);
      if (matcher.matches())
      {
        tests.computeIfAbsent(matcher.group(1), id -> new ArrayList<>()).add(line_number);
      }
    }
    return tests;
  }

  private static void assert_contains(final String filename, final String... texts) throws IOException
  {
    for (final String text: texts)
    {
      assertTrue("No '" + text + "' in " + filename, read(filename).contains(text));
    }
  }

  // Playing the game

  private static final int WIDTH = 600;
  private static final int HEIGHT = 100;
  private static final int BLACK = 0xff000000;
  private static final int WHITE = 0xffffffff;

  /// Start the game, without showing it on a screen
  private static lonelier_pong create_game()
  {
    final lonelier_pong g = new lonelier_pong();
    final PGraphicsJava2D screen = new PGraphicsJava2D();
    screen.setParent(g);
    screen.setPrimary(true);
    screen.setSize(WIDTH, HEIGHT);
    g.g = screen;
    g.width = WIDTH;
    g.height = HEIGHT;
    screen.beginDraw();
    g.setup();
    return g;
  }

  private static void press_arrow(final lonelier_pong g, final int key_code)
  {
    g.key = PConstants.CODED;
    g.keyCode = key_code;
    g.keyPressed();
  }

  private static boolean is_paddle_at_left(final lonelier_pong g) { return g.player_x < WIDTH / 2; }

  /// Wait until the ball changes direction or starts in the middle again.
  /// Get where it was before that
  private static int wait_for_arrival(final lonelier_pong g)
  {
    final int direction = g.ball_dx;
    while (true)
    {
      final int x = g.ball_x;
      g.draw();
      // A ball that goes to the middle, moves more than one pixel
      if (g.ball_dx != direction || Math.abs(g.ball_x - x) > 1) return x;
    }
  }

  private static PImage take_screenshot(final lonelier_pong g)
  {
    g.draw();
    return g.g.get();
  }

  /// Is this pixel at the edge of the ball? The pixels at an edge are smoothed
  private static boolean is_edge(final PImage image, final int x, final int y)
  {
    return (image.get(x, y) & 0xff) < 250;
  }

  /// Is there a black line, as high as the screen?
  private static boolean has_line(final PImage image, final int x)
  {
    for (int y = 0; y != HEIGHT; ++y)
    {
      if (image.get(x, y) != BLACK) return false;
    }
    return true;
  }

  // Tests

  /// Tests R1.1: All requirements are kept in `docs/requirements.md`, in a table for each section
  @Test
  public void requirements_are_in_a_table_per_section() throws IOException
  {
    assertFalse(read_requirements().isEmpty());
    assertEquals(read_headings().size(), find_all(read("docs/requirements.md"), "^(\\| ID \\|.*)$").size());
  }

  /// Tests R1.1.1: A table of requirements has the columns 'ID' (such as `R1.1`), 'Requirement' (its text), 'Status' and 'Proof'
  @Test
  public void requirements_tables_have_the_same_columns() throws IOException
  {
    for (final String header: find_all(read("docs/requirements.md"), "^(\\| ID \\|.*)$"))
    {
      assertEquals("| ID | Requirement | Status | Proof |", header);
    }
  }

  /// Tests R1.1.2: The status of a requirement is 'Done' or 'To do'
  @Test
  public void requirements_have_a_valid_status() throws IOException
  {
    for (final requirement r: read_requirements())
    {
      assertTrue(r.id(), Set.of("Done", "To do").contains(r.status()));
    }
  }

  /// Tests R1.1.3: The proof is a test, a screenshot or a GitHub issue
  @Test
  public void requirements_have_valid_proof() throws IOException
  {
    final Pattern valid = Pattern.compile(
      Pattern.quote(REPO_URL) + "/(blob/main/" + Pattern.quote(TEST_FILE) + "#L\\d+|issues/\\d+)|screenshots/\\w+\\.png"
    );
    for (final requirement r: read_requirements())
    {
      final List<String> links = find_all(r.proof(), "\\[\\d+\\]\\(([^)]*)\\)");
      assertFalse(r.id(), links.isEmpty());
      for (final String link: links)
      {
        assertTrue(r.id(), valid.matcher(link).matches());
        if (link.endsWith(".png")) assertTrue(link, Files.exists(Path.of("docs", link)));
      }
    }
  }

  /// Tests R1.1.4: The pieces of proof are numbered, e.g. '1, 2, 3'
  @Test
  public void requirements_proof_is_numbered() throws IOException
  {
    for (final requirement r: read_requirements())
    {
      int expected = 0;
      for (final String number: find_all(r.proof(), "\\[([^\\]]*)\\]"))
      {
        assertEquals(r.id(), String.valueOf(++expected), number);
      }
    }
  }

  /// Tests R1.1.5: The proof for a requirement with the 'To do' status always links to a GitHub issue
  @Test
  public void requirements_to_do_have_an_issue() throws IOException
  {
    for (final requirement r: read_requirements())
    {
      assertTrue(r.id(), r.status().equals("Done") || r.proof().contains("/issues/"));
    }
  }

  /// Tests R1.2: Each requirement has a number, `Ra.b` or `Ra.b.c`
  @Test
  public void requirements_have_a_number() throws IOException
  {
    for (final requirement r: read_requirements())
    {
      assertTrue(r.id(), r.id().matches("R\\d+\\.\\d+(\\.\\d+)?"));
    }
  }

  /// Tests R1.2.1: Each requirement that is done, and can be tested by code, is tested by one test
  @Test
  public void requirements_are_tested_by_one_test() throws IOException
  {
    final TreeMap<String, List<Integer>> tests = find_requirement_tests();
    final Set<String> ids = new HashSet<>();
    for (final requirement r: read_requirements())
    {
      ids.add(r.id());
      if (!r.status().equals("Done")) continue;
      final int n_tests = UNTESTABLE_REQUIREMENTS.contains(r.id()) ? 0 : 1;
      assertEquals(r.id(), n_tests, tests.getOrDefault(r.id(), List.of()).size());
    }
    for (final String id: tests.keySet()) assertTrue(id, ids.contains(id));
  }

  /// Tests R1.3: The sections, requirements and their parts are numbered successively
  @Test
  public void requirements_are_numbered_successively() throws IOException
  {
    int section = 0;
    int place = 0;
    int part = 0;
    for (final String line: read("docs/requirements.md").split("\n"))
    {
      if (line.startsWith("## "))
      {
        ++section;
        place = 0;
        assertTrue(line, line.startsWith("## " + section + ". "));
      }
      final List<String> ids = find_all(line, "^\\| (R\\d\\S*) \\|");
      if (ids.isEmpty()) continue;
      final boolean is_part = ids.get(0).chars().filter(c -> c == '.').count() == 2;
      part = is_part ? part + 1 : 0;
      if (!is_part) ++place;
      assertEquals("R" + section + "." + place + (is_part ? "." + part : ""), ids.get(0));
    }
  }

  /// Tests R1.4: When a requirement mentions another section, it links to that section
  @Test
  public void requirements_link_to_other_sections() throws IOException
  {
    final List<String> anchors = read_headings().stream()
      .map(h -> h.toLowerCase().replaceAll("[^a-z0-9 ]", "").replace(' ', '-'))
      .collect(Collectors.toList());
    for (final requirement r: read_requirements())
    {
      for (final String anchor: find_all(r.text(), "\\]\\(#([^)]*)\\)"))
      {
        assertTrue(r.id() + ": " + anchor, anchors.contains(anchor));
      }
      final String without_links = r.text().toLowerCase().replaceAll("\\[[^\\]]*\\]\\(#[^)]*\\)", "");
      assertTrue(r.id(), r.id().startsWith("R4.") || !without_links.contains("the screen"));
      assertTrue(r.id(), r.id().startsWith("R8.") || !without_links.contains("the website"));
    }
  }

  /// Tests R2.1: Lonelier Pong is a pong game for one player, who is both the left and the right player
  @Test
  public void player_plays_both_sides() throws IOException
  {
    final lonelier_pong g = create_game();
    // Keep the ball in the game, at both sides
    for (int i = 0; i != 10; ++i)
    {
      press_arrow(g, g.ball_dx > 0 ? PConstants.RIGHT : PConstants.LEFT);
      final int direction = g.ball_dx;
      wait_for_arrival(g);
      assertEquals(-direction, g.ball_dx);
    }
    assert_contains("docs/README.md", "Lonelier Pong is a pong game for one player");
  }

  /// Tests R2.2: The goal is to keep the ball in the game
  @Test
  public void goal_is_to_keep_the_ball_in_the_game() throws IOException
  {
    assert_contains("docs/play.md", "Keep the ball in the game");
  }

  /// Tests R2.3: The game is played with the left and right arrow keys
  @Test
  public void game_is_played_with_the_arrow_keys()
  {
    final lonelier_pong g = create_game();
    press_arrow(g, PConstants.LEFT);
    assertTrue(is_paddle_at_left(g));
    // Other keys do nothing
    press_arrow(g, PConstants.UP);
    assertTrue(is_paddle_at_left(g));
    g.key = 'd';
    g.keyCode = PConstants.RIGHT;
    g.keyPressed();
    assertTrue(is_paddle_at_left(g));
    press_arrow(g, PConstants.RIGHT);
    assertFalse(is_paddle_at_left(g));
  }

  /// Tests R2.5: The name and gameplay are inspired by Thijs van Beers' LonelyPong
  @Test
  public void inspiration_is_acknowledged() throws IOException
  {
    for (final String filename: List.of("docs/README.md", "docs/faq.md"))
    {
      assert_contains(filename, "[Thijs van Beers](https://github.com/thijsvb)", "[LonelyPong](https://github.com/thijsvb/");
    }
    assert_contains("docs/faq.md", "top the loneliness and sadness of the original");
  }

  /// Tests R3.1: The ball starts in the middle and moves to the right, at a constant speed and in a straight line
  @Test
  public void ball_moves_at_a_constant_speed()
  {
    final lonelier_pong g = create_game();
    for (int i = 0; i != 200; ++i)
    {
      assertEquals((WIDTH / 2) + i, g.ball_x);
      final PImage image = take_screenshot(g);
      // The left and right edge of the ball are halfway the height of the screen
      final int x = (WIDTH / 2) + i;
      assertTrue(is_edge(image, x - 49, HEIGHT / 2));
      assertTrue(is_edge(image, x + 48, HEIGHT / 2));
    }
  }

  /// Tests R3.2: The arrow keys put the paddle at the left or right. It starts at the right
  @Test
  public void arrow_keys_move_the_paddle()
  {
    final lonelier_pong g = create_game();
    assertTrue(has_line(take_screenshot(g), WIDTH - 2));
    press_arrow(g, PConstants.LEFT);
    assertTrue(has_line(take_screenshot(g), 2));
    assertFalse(has_line(take_screenshot(g), WIDTH - 2));
    press_arrow(g, PConstants.RIGHT);
    assertTrue(has_line(take_screenshot(g), WIDTH - 2));
    assertFalse(has_line(take_screenshot(g), 2));
  }

  /// Tests R3.3: The ball bounces when the paddle is at the side the ball arrives at
  @Test
  public void ball_bounces()
  {
    final lonelier_pong g = create_game();
    final int right = wait_for_arrival(g);
    assertEquals(-1, g.ball_dx);
    assertTrue(g.ball_x > right);
    press_arrow(g, PConstants.LEFT);
    final int left = wait_for_arrival(g);
    assertEquals(1, g.ball_dx);
    assertTrue(g.ball_x < left);
    // The ball bounces at the sides
    assertEquals(WIDTH - 50, right, 2.0);
    assertEquals(50, left, 2.0);
  }

  /// Tests R3.4: Else, the ball starts in the middle again and moves in the same direction, to the paddle
  @Test
  public void ball_starts_in_the_middle_again()
  {
    final lonelier_pong g = create_game();
    press_arrow(g, PConstants.LEFT);
    wait_for_arrival(g);
    assertEquals(WIDTH / 2, g.ball_x);
    assertEquals(1, g.ball_dx);
    assertFalse(is_paddle_at_left(g));
    // Now, the paddle is at the correct side
    wait_for_arrival(g);
    assertEquals(-1, g.ball_dx);
    // The same at the left
    wait_for_arrival(g);
    assertEquals(WIDTH / 2, g.ball_x);
    assertEquals(-1, g.ball_dx);
    assertTrue(is_paddle_at_left(g));
    wait_for_arrival(g);
    assertEquals(1, g.ball_dx);
  }

  /// Tests R4.1: The game is 600 x 100 pixels
  @Test
  public void game_has_a_fixed_size() throws Exception
  {
    // This shows the game on the screen
    final lonelier_pong g = new lonelier_pong();
    PApplet.runSketch(new String[] { "lonelier_pong" }, g);
    final long timeout = System.nanoTime() + 60_000_000_000L;
    while (g.frameCount < 5 && System.nanoTime() < timeout) Thread.sleep(1);
    g.noLoop();
    g.getSurface().setVisible(false);
    assertTrue(g.frameCount >= 5);
    assertEquals(WIDTH, g.width);
    assertEquals(HEIGHT, g.height);
    assert_contains("docs/play.md", "width=\"600\" height=\"100\"");
  }

  /// Tests R4.2: The ball is a white circle with a black edge, that is as high as the screen
  @Test
  public void ball_is_a_circle()
  {
    final PImage image = take_screenshot(create_game());
    assertEquals(WHITE, image.get(300, 50));
    for (int degrees = 0; degrees != 360; ++degrees)
    {
      final double angle = Math.toRadians(degrees);
      final int x = (int)Math.floor(300.0 + (49.0 * Math.cos(angle)));
      final int y = (int)Math.floor(50.0 + (49.0 * Math.sin(angle)));
      assertTrue(degrees + " degrees", is_edge(image, x, y));
      final int inside_x = (int)(300.0 + (46.0 * Math.cos(angle)));
      final int inside_y = (int)(50.0 + (46.0 * Math.sin(angle)));
      assertEquals(degrees + " degrees", WHITE, image.get(inside_x, inside_y));
    }
  }

  /// Tests R4.3: The paddle is a black line, that is as high as the screen
  @Test
  public void paddle_is_a_line()
  {
    final PImage image = take_screenshot(create_game());
    int n_lines = 0;
    for (int x = 0; x != WIDTH; ++x) if (has_line(image, x)) ++n_lines;
    assertTrue(n_lines > 1 && n_lines < 5);
    assertTrue(has_line(image, WIDTH - 2));
  }

  /// Tests R4.4: All that can be seen is drawn by the game itself
  @Test
  public void game_has_no_images() throws IOException
  {
    assertFalse(read("lonelier_pong.pde").contains("loadImage"));
    assertFalse(Files.exists(Path.of("data")));
  }

  /// Tests R5.1: The code is at <https://github.com/richelbilderbeek/lonelier_pong>
  @Test
  public void code_is_on_github() throws IOException
  {
    assert_contains("zensical.toml", "repo_url = \"" + REPO_URL + "\"");
  }

  /// Tests R5.2: Written in Processing 4
  @Test
  public void code_is_processing_4() throws IOException
  {
    assertTrue(PApplet.class.isAssignableFrom(lonelier_pong.class));
    assert_contains("build.sh", "./processing-4.3/processing-java", "lonelier_pong.pde");
  }

  /// Tests R5.3: The browser version is the same code, run by Processing.js
  @Test
  public void browser_version_is_the_same_code() throws IOException
  {
    assert_contains("docs/game/lonelier_pong.html", "processing.min.js", "data-processing-sources=\"lonelier_pong.pde\"");
    assert_contains(".github/workflows/create_zensical_website.yaml", "run: cp lonelier_pong.pde docs/game/");
  }

  /// Tests R5.4: The game is free software, with the GPL 3.0 license
  @Test
  public void license_is_gpl3() throws IOException
  {
    assert_contains("LICENSE", "GNU GENERAL PUBLIC LICENSE", "Version 3");
  }

  /// Tests R5.5: Lonelier Pong has a 100% code coverage
  @Test
  public void code_coverage_is_complete() throws IOException
  {
    // This fails if the code coverage is below 100%
    assert_contains("test.sh", "java -cp \"build/tests:${jacoco}\" coverage_report", "lonelier_pong.pde");
    assert_contains(".github/workflows/check_build.yaml", "./test.sh");
    // There is no other code to measure
    try (var files = Files.list(Path.of(".")))
    {
      assertEquals(1, files.filter(f -> f.toString().endsWith(".pde")).count());
    }
  }

  /// Tests R5.6: The proof of a requirement that is tested by code is a direct link to its test
  @Test
  public void requirements_link_to_their_test() throws IOException
  {
    final TreeMap<String, List<Integer>> tests = find_requirement_tests();
    for (final requirement r: read_requirements())
    {
      if (!r.status().equals("Done") || UNTESTABLE_REQUIREMENTS.contains(r.id())) continue;
      // If this fails, run 'scripts/update_requirements_proof.py'
      final String link = REPO_URL + "/blob/main/" + TEST_FILE + "#L" + tests.get(r.id()).get(0) + ")";
      assertTrue(r.id(), r.proof().contains(link));
    }
  }

  /// Tests R6.1: The game is cross-platform: it runs on Linux and Windows
  @Test
  public void game_runs_on_linux_and_windows() throws IOException
  {
    assert_contains(".github/workflows/build_game.yaml", "build_linux:", "build_windows:");
  }

  /// Tests R6.2: The Windows version can be downloaded and runs without installing Java or Processing
  @Test
  public void windows_version_is_self_contained() throws IOException
  {
    assert_contains("docs/README.md", "lonelier_pong_windows.zip");
    assert_contains(".github/workflows/build_game.yaml", "keep running without Java or Processing being installed");
  }

  /// Tests R6.3: The game can be played in a web browser
  @Test
  public void game_can_be_played_in_a_browser() throws IOException
  {
    assert_contains("docs/play.md", "<iframe src=\"game/lonelier_pong.html\"");
    assert_contains(".github/workflows/create_zensical_website.yaml", "run: cp lonelier_pong.pde docs/game/");
  }

  /// Tests R6.4: The game can be played on itch.io
  @Test
  public void game_is_on_itch() throws IOException
  {
    assert_contains("docs/README.md", "https://richelbilderbeek.itch.io/lonelier-pong");
  }

  /// Tests R6.5: Every change to the game is uploaded to itch.io automatically
  @Test
  public void game_is_uploaded_to_itch() throws IOException
  {
    assert_contains(".github/workflows/release_itch.yaml", "- lonelier_pong.pde", "- 'docs/game/**'", "butler push");
  }

  /// Tests R6.6: The game can be downloaded as a Debian package
  @Test
  public void game_is_a_debian_package() throws IOException
  {
    assert_contains("docs/README.md", "https://richelbilderbeek.github.io/lonelier_pong/lonelier_pong.deb");
    assert_contains("debian/control", "Package: lonelier-pong");
    assert_contains(".github/workflows/create_zensical_website.yaml", "name: lonelier_pong_debian");
  }

  /// Tests R7.1: A CI script checks that the game builds and that its tests pass
  @Test
  public void ci_builds_and_tests() throws IOException
  {
    assert_contains(".github/workflows/check_build.yaml", "run: ./test.sh");
    assert_contains("test.sh", "./build.sh", "org.junit.runner.JUnitCore lonelier_pong_test");
  }

  /// Tests R7.2: A CI script checks that the code coverage is 100%
  @Test
  public void ci_checks_coverage() throws IOException
  {
    assert_contains(".github/workflows/check_build.yaml", "fail if a test fails or if the code coverage is below 100%");
  }

  /// Tests R7.3: A CI script checks that the desktop versions start and keep running
  @Test
  public void ci_starts_the_desktop_versions() throws IOException
  {
    final String script = read(".github/workflows/build_game.yaml");
    assertEquals(2, find_all(script, "(The game must start and keep running)").size());
  }

  /// Tests R7.4: A CI script checks that the browser version works, by playing it in a browser
  @Test
  public void ci_plays_the_browser_version() throws IOException
  {
    assert_contains(".github/workflows/build_game.yaml", "python scripts/test_play_page.py");
  }

  /// Tests R7.5: A CI script checks the style of all Markdown files
  @Test
  public void ci_checks_markdown() throws IOException
  {
    assert_contains(".github/workflows/check_markdown.yaml", "markdownlint");
  }

  /// Tests R7.6: A CI script checks the spelling of all Markdown files
  @Test
  public void ci_checks_spelling() throws IOException
  {
    assert_contains(".github/workflows/check_spelling.yaml", "pyspelling");
  }

  /// Tests R7.7: A CI script checks for broken links
  @Test
  public void ci_checks_links() throws IOException
  {
    assert_contains(".github/workflows/check_links.yaml", "link-check");
  }

  /// Tests R7.8: A CI script checks that the Debian package installs, runs and uninstalls
  @Test
  public void ci_checks_the_debian_package() throws IOException
  {
    assert_contains(".github/workflows/build_game.yaml", "\"debian:13\"", "\"ubuntu:24.04\"",
      "The package must install", "The installed game must run on a screen", "The package must uninstall");
  }

  /// Tests R7.9: The game's code coverage is displayed as a badge in the root `README.md` file
  @Test
  public void readme_shows_code_coverage_badge() throws IOException
  {
    final String readme = read("README.md");
    assertTrue(readme.contains("codecov.io/gh/richelbilderbeek/"));
    assertTrue(readme.contains("badge.svg"));
  }

  /// Tests R8.1: There is a Zensical website about the game, that is updated by a CI script
  @Test
  public void website_is_updated_by_ci() throws IOException
  {
    assert_contains(".github/workflows/create_zensical_website.yaml", "zensical build", "actions/deploy-pages");
  }

  /// Tests R8.2: The 'Play' page has the game, playable in the browser
  @Test
  public void play_page_has_the_game() throws IOException
  {
    assert_contains("zensical.toml", "\"play.md\"");
    assert_contains("docs/play.md", "<iframe");
  }

  /// Tests R8.3: The 'Devlog' page has the posts of the devlog on itch.io, newest first
  @Test
  public void devlog_is_newest_first() throws IOException
  {
    final List<String> dates = find_all(read("docs/devlog.md"), "^(\\d{4}-\\d{2}-\\d{2})\\. ");
    assertFalse(dates.isEmpty());
    final List<String> sorted = new ArrayList<>(dates);
    sorted.sort(Collections.reverseOrder());
    assertEquals(sorted, dates);
  }

  /// Tests R8.4: The visitors of each page are counted with GoatCounter, without using cookies
  @Test
  public void visitors_are_counted() throws IOException
  {
    assert_contains("zensical.toml", "javascripts/goatcounter.js");
    assert_contains("docs/javascripts/goatcounter.js", "goatcounter.com");
  }

  /// Tests R8.5: The 'Screenshots' page shows screenshots of new features in later releases
  @Test
  public void screenshots_page_shows_new_features() throws IOException
  {
    assert_contains("zensical.toml", "{ \"Screenshots\" = \"screenshots.md\" }");
    final String page = read("docs/screenshots.md");
    assertTrue(find_all(page, "^## (Version \\d+\\.\\d+)$").size() > 1);
    // Each version says what is new and shows it
    final String[] sections = page.split("\n## ");
    for (int i = 1; i != sections.length; ++i)
    {
      assertTrue(sections[i], sections[i].contains("\nNew: "));
      final List<String> pictures = find_all(sections[i], "!\\[[^\\]]+\\]\\(([^)]+)\\)");
      assertFalse(sections[i], pictures.isEmpty());
      for (final String picture: pictures) assertTrue(picture, Files.exists(Path.of("docs", picture)));
    }
  }

  /// Tests R8.6: The website matches the theme of the game and uses in-game sprites
  @Test
  public void website_uses_in_game_sprites() throws IOException
  {
    assert_contains("zensical.toml", "\"stylesheets/lonelier_pong.css\"");
    assert_contains("docs/stylesheets/lonelier_pong.css", "url(\"../ball.svg\")");
    // The ball of the game: 98 pixels wide, with an edge of 2 pixels
    assert_contains("docs/ball.svg", "r=\"49\" fill=\"#fff\" stroke=\"#000\" stroke-width=\"2\"");
  }
}
