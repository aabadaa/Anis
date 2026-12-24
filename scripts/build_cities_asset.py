#!/usr/bin/env python3
"""Builds app/src/main/assets/cities.tsv, the cities offered for the prayer times.

The source is Miqat/Resources/cities.json from https://github.com/HamzaSamirAmmar/miqat
(MIT licence), whose data comes from GeoNames (https://www.geonames.org, CC BY 4.0).

Usage: python3 scripts/build_cities_asset.py path/to/cities.json app/src/main/assets/cities.tsv

To keep the file small for a watch, countries with a Muslim majority keep every city and the
others keep their largest ones, plus the largest few of each time zone, so a watch's location
never snaps to a city with a different clock for want of a nearer one.

The first line lists the time zones, separated by tabs. Every other line is a city:
country, name, Arabic name (may be empty), latitude, longitude, index of its time zone.
Cities are grouped by country, the largest first.
"""

import json
import sys
from collections import defaultdict

ALL_CITIES = set(
    "AE AF AL AZ BA BD BH BN DJ DZ EG GM GN ID IQ IR JO KG KM KW KZ LB LY MA ML MR MV MY "
    "NE OM PK PS QA SA SD SN SO SY TD TJ TM TN TR UZ XK YE".split()
)
PER_COUNTRY = 40
PER_ZONE = 10


def trim(country, cities):
    if country in ALL_CITIES:
        return cities
    in_zone = defaultdict(int)
    kept = []
    for index, city in enumerate(cities):
        in_zone[city["tz"]] += 1
        if index < PER_COUNTRY or in_zone[city["tz"]] <= PER_ZONE:
            kept.append(city)
    return kept


def main(source, target):
    with open(source, encoding="utf-8") as file:
        cities = json.load(file)
    by_country = defaultdict(list)
    for city in cities:
        by_country[city["c"]].append(city)
    rows = []
    for country in sorted(by_country):
        largest_first = sorted(by_country[country], key=lambda city: (-city["p"], city["n"]))
        rows += trim(country, largest_first)
    zones = sorted({city["tz"] for city in rows})
    index = {zone: i for i, zone in enumerate(zones)}
    with open(target, "w", encoding="utf-8", newline="\n") as file:
        file.write("\t".join(zones) + "\n")
        for city in rows:
            fields = [
                city["c"],
                city["n"],
                city.get("a", ""),
                f'{city["la"]:.4f}',
                f'{city["lo"]:.4f}',
                str(index[city["tz"]]),
            ]
            assert not any("\t" in field or "\n" in field for field in fields), city
            file.write("\t".join(fields) + "\n")
    print(f"{len(rows)} cities, {len(by_country)} countries, {len(zones)} time zones")


if __name__ == "__main__":
    main(*sys.argv[1:])
