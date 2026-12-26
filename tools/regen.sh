#!/bin/bash
# 重新產生材質、資料、任務，然後做兩項檢查
set -o pipefail
cd "$(dirname "$0")" && python3 gen_textures.py >/dev/null && python3 gen_object_textures.py >/dev/null && python3 gen_quest_art.py && python3 gen_data.py | tail -1 && python3 gen_quests.py | tail -1 && python3 check_blocks.py && python3 check_exits.py
