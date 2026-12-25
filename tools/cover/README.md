# 封面

自己寫的小型光線追蹤器，材質直接讀模組的方塊貼圖。需要 g++、numpy、opencv、node 的 playwright，以及 npm 的 @fontsource/barlow-condensed（解壓成 `字型/barlow`）和 @fontsource/noto-sans-tc（解壓成 `字型/tc`）。

    python3 scene.py wide.png 1920 1080 90
    python3 scene.py square.png 1024 1024 60 square
    python3 compose.py wide.png.npy square.png.npy 字型
