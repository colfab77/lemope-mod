#!/bin/bash
# Mesure temoin : un serveur Minecraft 1.16.5 sans aucun mod, avec un joueur robot en foret de chenes noirs (meme graine que l'essai du mod).
# Lance par essai-visuel.yml avec sorts=apparitions.
set -e
D=$(mktemp -d); cp "$(dirname "$0")/vanilla.js" "$D"; cd "$D"
curl -sSf https://piston-meta.mojang.com/mc/game/version_manifest_v2.json > m.json
V=$(python3 -c "import json;print([v['url'] for v in json.load(open('m.json'))['versions'] if v['id']=='1.16.5'][0])")
curl -sSf "$V" > v.json
curl -sSf -o server.jar "$(python3 -c "import json;print(json.load(open('v.json'))['downloads']['server']['url'])")"
echo eula=true > eula.txt
printf 'online-mode=false\nlevel-seed=1\nview-distance=6\nspawn-protection=0\nserver-port=25570\n' > server.properties
npm init -y > /dev/null; npm install --silent mineflayer@4 > /dev/null
timeout 1500 node vanilla.js
