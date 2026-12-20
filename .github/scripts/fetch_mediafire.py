#!/usr/bin/env python3
"""Download a public MediaFire file (no login required) to a local path.

Usage: python fetch_mediafire.py <file-page-url> <output-path>
"""
import os
import re
import sys

import requests

UA = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/120.0 Safari/537.36"
)


def direct_link(url: str) -> str:
    session = requests.Session()
    session.headers.update({"User-Agent": UA})
    html = session.get(url, timeout=60).text

    patterns = [
        r'id="downloadButton"[^>]*href="([^"]+)"',
        r'id="downloadButton"[^>]*?href=\'([^\']+)\'',
        r'href="(https://download[0-9]*\.mediafire\.com/[^"]+)"',
        r'"(https://download[0-9]*\.mediafire\.com/[^"]+)"',
    ]
    for pattern in patterns:
        match = re.search(pattern, html)
        if match:
            return match.group(1)

    raise SystemExit("Could not find the MediaFire download link on the page")


def main() -> int:
    if len(sys.argv) != 3:
        raise SystemExit(__doc__)
    page_url, out_path = sys.argv[1], sys.argv[2]

    link = direct_link(page_url)
    print(f"direct link: {link}")

    with requests.get(link, headers={"User-Agent": UA}, stream=True, timeout=120) as resp:
        resp.raise_for_status()
        total = int(resp.headers.get("content-length") or 0)
        print(f"size: {total / 1024 / 1024:.2f} MiB")
        os.makedirs(os.path.dirname(os.path.abspath(out_path)), exist_ok=True)
        written = 0
        with open(out_path, "wb") as handle:
            for chunk in resp.iter_content(chunk_size=1 << 20):
                if not chunk:
                    continue
                handle.write(chunk)
                written += len(chunk)
                if total:
                    print(f"\r{100 * written / total:5.1f}%", end="", flush=True)
        print()

    print(f"saved {written} bytes to {out_path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
