"""Draws the README star chart as two SVGs, one for each GitHub theme.

Usage: GITHUB_TOKEN=... python .github/star-chart/star_chart.py RabehX/Securify docs/readme
"""

import json
import os
import sys
import urllib.request
from collections import Counter
from datetime import datetime, timezone
from pathlib import Path

WIDTH, HEIGHT = 720, 260
TOP, BOTTOM = 14, 34
THEMES = {
    "light": {"line": "#8a4fd8", "text": "#59636e", "strong": "#1f2328", "grid": "#d1d9e0", "surface": "#ffffff"},
    "dark": {"line": "#a77be8", "text": "#9198a1", "strong": "#f0f6fc", "grid": "#2f353d", "surface": "#0d1117"},
}
FONT = "-apple-system,BlinkMacSystemFont,'Segoe UI','Noto Sans',Helvetica,Arial,sans-serif"


def fetch_stars(repo: str, token: str) -> list[datetime]:
    """Returns the time of every current star, oldest first."""
    stars, page = [], 1
    while True:
        request = urllib.request.Request(
            f"https://api.github.com/repos/{repo}/stargazers?per_page=100&page={page}",
            headers={
                "Accept": "application/vnd.github.star+json",
                "Authorization": f"Bearer {token}",
                "User-Agent": "star-chart",
            },
        )
        with urllib.request.urlopen(request, timeout=30) as response:
            batch = json.load(response)
        stars += [datetime.fromisoformat(item["starred_at"].replace("Z", "+00:00")) for item in batch]
        if len(batch) < 100:
            return sorted(stars)
        page += 1


def tick_step(total: int) -> int:
    """Returns the smallest round step that needs at most four gridlines."""
    scale = 1
    while True:
        for base in (1, 2, 5):
            if total / (base * scale) <= 4:
                return base * scale
        scale *= 10


def draw(stars: list[datetime], now: datetime, theme: dict[str, str]) -> str:
    total, start = len(stars), stars[0]
    span = (now - start).total_seconds() or 1
    base = HEIGHT - BOTTOM
    label_width = 9 * len(f"{total:,}")
    left, right = label_width + 12, WIDTH - label_width - 14

    def x_of(moment: datetime) -> float:
        return left + (moment - start).total_seconds() / span * (right - left)

    def y_of(count: int) -> float:
        return base - count / total * (base - TOP)

    parts = []
    step = tick_step(total)
    for value in range(0, total + 1, step):
        y = round(y_of(value)) + 0.5
        parts.append(f'<path d="M{left} {y}H{right}" stroke="{theme["grid"]}"/>')
        parts.append(f'<text x="{left - 10}" y="{y + 5}" text-anchor="end">{value:,}</text>')
    for year in range(start.year, now.year + 1):
        x = max(x_of(datetime(year, 1, 1, tzinfo=timezone.utc)), left)
        next_x = x_of(datetime(year + 1, 1, 1, tzinfo=timezone.utc))
        if min(next_x, right) - x >= 40:
            parts.append(f'<text x="{x:.0f}" y="{HEIGHT - 8}">{year}</text>')

    # One step per day: the line shows real jumps instead of a smoothed curve.
    path, count = f"M{left} {y_of(0):.1f}", 0
    for day, gained in sorted(Counter(star.date() for star in stars).items()):
        count += gained
        moment = max(datetime(day.year, day.month, day.day, tzinfo=timezone.utc), start)
        path += f"H{x_of(moment):.1f}V{y_of(count):.1f}"
    end = y_of(total)
    parts.append(f'<path d="{path}H{right}" fill="none" stroke="{theme["line"]}" stroke-width="2" stroke-linejoin="round"/>')
    parts.append(f'<circle cx="{right}" cy="{end:.1f}" r="4.5" fill="{theme["line"]}" stroke="{theme["surface"]}" stroke-width="2"/>')
    parts.append(f'<text x="{right + 11}" y="{end + 5:.1f}" font-weight="600" style="fill:{theme["strong"]}">{total:,}</text>')

    body = "\n".join(parts)
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {WIDTH} {HEIGHT}" role="img" '
        f'aria-label="{total} GitHub stars" font-family="{FONT}" font-size="14" fill="{theme["text"]}">\n{body}\n</svg>\n'
    )


def main() -> None:
    repo, output = sys.argv[1], Path(sys.argv[2])
    stars = fetch_stars(repo, os.environ["GITHUB_TOKEN"])
    if not stars:
        sys.exit("No stars returned; keeping the current chart.")
    now = datetime.now(timezone.utc)
    for name, theme in THEMES.items():
        (output / f"stars-{name}.svg").write_text(draw(stars, now, theme), encoding="utf-8")
    print(f"Drew {len(stars)} stars in {output}")


if __name__ == "__main__":
    main()
