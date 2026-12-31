"""언어별 스토어 등록정보. 실행하면 글자 수 제한을 검사한다. 한국어 원문은 listing-ko.md."""

import re
from pathlib import Path

TITLE_LIMIT, SHORT_LIMIT, FULL_LIMIT = 30, 80, 4000
STORE = Path(__file__).parent


def read(locale: str) -> tuple[str, str, str]:
    """첫 줄은 이름, 둘째 줄은 간단한 설명, 빈 줄 다음은 자세한 설명."""
    if locale == "ko-KR":
        text = (STORE / "listing-ko.md").read_text(encoding="utf-8")
        title, short, full = re.findall(r"^## (?:앱 이름|간단한 설명|자세한 설명).*?\n\n(.*?)\n\n(?=## )", text, re.S | re.M)
        return title, short, full
    head, full = (STORE / "listings" / f"{locale}.txt").read_text(encoding="utf-8").strip().split("\n\n", 1)
    title, short = head.split("\n")
    return title, short, full


LOCALES = ["ko-KR", *sorted(path.stem for path in (STORE / "listings").glob("*.txt"))]

if __name__ == "__main__":
    for locale in LOCALES:
        lengths = [len(part) for part in read(locale)]
        fits = all(n <= limit for n, limit in zip(lengths, (TITLE_LIMIT, SHORT_LIMIT, FULL_LIMIT)))
        print(locale, *lengths, "통과" if fits else "초과")
