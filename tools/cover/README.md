# 封面

自己寫的小型光線追蹤器，材質直接讀模組的方塊貼圖。需要 g++、numpy、opencv、node 的 playwright，以及 npm 的 @fontsource/barlow-condensed（解壓成 `字型/barlow`）。

    export COVER_TMP=工作資料夾                    # 字型放在 工作資料夾/字型
    python3 scene.py $COVER_TMP/wide.png 1920 1080 90
    python3 scene.py $COVER_TMP/square.png 1024 1024 60 square
    for k in 0 1 2 3 4 5; do python3 scene.py $COVER_TMP/p$k.png 512 512 48 pano$k; done
    python3 logo.py $COVER_TMP/logo.png 1500 90      # LIMINAL DESCENT 字標
    python3 compose.py $COVER_TMP/wide.png.npy $COVER_TMP/square.png.npy $COVER_TMP/字型      # 封面、圖示
    python3 menu.py $COVER_TMP/wide.png.npy $COVER_TMP/p $COVER_TMP/字型                      # 按鈕、全景、主選單版面、載入畫面

`menu.py` 會蓋掉 `pack/config/fancymenu` 的版面。在遊戲裡用編輯器改過的話，不要再跑它。
