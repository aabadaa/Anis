"""Builds app/src/main/assets/adhkar.json from the Morning-And-Evening-Adhkar-DB files.

Source: https://github.com/Seen-Arabic/Morning-And-Evening-Adhkar-DB (MIT, Seen Arabic).
Usage: python3 scripts/build_adhkar_asset.py <path/to/ar.json> <path/to/en.json> <output.json>
"""
import json
import sys

PERIOD = {0: "BOTH", 1: "MORNING", 2: "EVENING"}


def main(ar_path: str, en_path: str, out_path: str) -> None:
    with open(ar_path, encoding="utf-8") as f:
        ar = json.load(f)
    with open(en_path, encoding="utf-8") as f:
        en = {item["order"]: item for item in json.load(f)}

    items = []
    for item in sorted(ar, key=lambda i: int(i["order"])):
        order = int(item["order"])
        english = en.get(order, {})
        items.append(
            {
                "id": order,
                "text": item["content"].strip(),
                "count": max(1, int(item["count"])),
                "period": PERIOD[int(item["type"])],
                "virtue": item.get("fadl", "").strip(),
                "translation": english.get("translation", "").strip(),
            }
        )

    with open(out_path, "w", encoding="utf-8") as f:
        json.dump(items, f, ensure_ascii=False, indent=1)
    print(f"wrote {len(items)} adhkar to {out_path}")


if __name__ == "__main__":
    if len(sys.argv) != 4:
        sys.exit(__doc__)
    main(*sys.argv[1:])
