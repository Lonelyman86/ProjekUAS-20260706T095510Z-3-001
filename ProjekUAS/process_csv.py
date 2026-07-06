import csv
import json
import os

csv_file = 'app/data_tsk.csv'
json_file = 'app/src/main/assets/tsk_data.json'

prefectures = [
    "Hokkaido", "Aomori", "Iwate", "Miyagi", "Akita", "Yamagata", "Fukushima",
    "Ibaraki", "Tochigi", "Gunma", "Saitama", "Chiba", "Tokyo", "Kanagawa",
    "Niigata", "Toyama", "Ishikawa", "Fukui", "Yamanashi", "Nagano", "Gifu",
    "Shizuoka", "Aichi", "Mie", "Shiga", "Kyoto", "Osaka", "Hyogo", "Nara",
    "Wakayama", "Tottori", "Shimane", "Okayama", "Hiroshima", "Yamaguchi",
    "Tokushima", "Kagawa", "Ehime", "Kochi", "Fukuoka", "Saga", "Nagasaki",
    "Kumamoto", "Oita", "Miyazaki", "Kagoshima", "Okinawa"
]

def get_prefecture(address):
    for pref in prefectures:
        if pref.lower() in address.lower():
            return pref
    return "Other"

tsks = []
region_counts = {}

with open(csv_file, mode='r', encoding='utf-8') as f:
    reader = csv.reader(f)
    # Skip the first 4 rows (as seen in the head)
    for _ in range(4):
        next(reader)

    for row in reader:
        if len(row) < 13:
            continue

        item = {
            "id": row[0],
            "name": row[2],
            "zip": row[3],
            "address": row[4],
            "phone": row[5],
            "rep": row[6],
            "type": row[10],
            "date": row[1],
            "langs": row[12]
        }
        tsks.append(item)

        pref = get_prefecture(item['address'])
        region_counts[pref] = region_counts.get(pref, 0) + 1

# Sort regions by count and take top 10
sorted_regions = sorted(region_counts.items(), key=lambda x: x[1], reverse=True)
top_10_regions = [{"name": name, "count": count, "analyzed": 0} for name, count in sorted_regions[:10]]

# Extract unique languages
all_langs = set()
for tsk in tsks:
    if tsk['langs']:
        parts = tsk['langs'].split('・')
        for p in parts:
            all_langs.add(p.strip())

output = {
    "totalTsk": len(tsks),
    "tsks": tsks,
    "regions": top_10_regions,
    "languages": sorted(list(all_langs))
}

with open(json_file, 'w', encoding='utf-8') as f:
    json.dump(output, f, ensure_ascii=False, indent=2)

print(f"Successfully processed {len(tsks)} records.")
