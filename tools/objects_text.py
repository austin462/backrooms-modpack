"""物品事件的訊息：鍵 | 繁中 | 英文。語言鍵是 backrooms.o.<鍵>。簡中由 OpenCC 轉換。"""
TEXT = """
variant|%1$s：%2$s|%1$s: %2$s
see_book|完整介紹在任務書「物品檔案」|Full entry: "Object Archive" in the quest book
hot|已加熱|Heated
frozen|冷凍過|Frozen
melted|融化了|Melted
no_battery|沒有電。需要一顆電池，或靠近電源插座。|No power. You need a battery, or a wall outlet nearby.
charged|充好電了。|Charged.
nullified|附近有現實清新劑，這件東西失去了作用。|A reality freshener is running nearby. This does nothing.
water.bad|這一層的杏仁水不乾淨。下次先煮過。|The almond water here is tainted. Boil it first next time.
red_water.much|八小時內喝了第二瓶紅色杏仁水。你的胃翻攪起來。|A second red almond water within eight hours. Your stomach turns.

key.unbound|還不知道它屬於哪一層|It is not yet clear which level this belongs to
key.bound|屬於：%s|Belongs to: %s
key.unknown|這把鑰匙沒有反應。它必須在後室裡才認得自己的層級。|The key does nothing. It only knows its level inside the Backrooms.
key.points|鑰匙懸在水面上，緩緩轉向：%s|The key hovers over the water and turns towards: %s
key.surface|你轉了三圈，牆面上浮現出一扇門。|You turn it three times, and a door surfaces from the wall.

smiler.flee|一小滴落下。黑暗裡的笑容潰散了。|One small drop falls. The smiles in the dark scatter.
smiler.none|一小滴落下。附近沒有笑魘。|One small drop falls. There are no Smilers nearby.

fuel|燃料：%s|Fuel: %s
deucl.empty|填料口是空的。副手拿鑽石（最好）、銅、史萊姆球、鐵或紙填進去。|The hopper is empty. Hold a diamond (best), copper, slimeball, iron or paper in your off hand.
deucl.fail|那裡沒有站得下的空間。|There is no room to stand there.
deucl.much|一天之內用太多次了。空間的摺痕留在你腦袋裡。|Too many folds in one day. The creases stay inside your head.

candy.0|銀舌頭：舌尖發涼。你覺得自己什麼都能談成。|Silver Tongue: your tongue goes cold. You feel you could talk anyone into anything.
candy.1|咀嚼子彈：你什麼都感覺不到了。包括痛。|Chewing Bullets: you cannot feel anything. Pain included.
candy.2|槍糖：你的手變成一把巧克力槍。|Gun Candy: your hand turns into a chocolate gun.
candy.3|紙片人斯坦利：你變成了一張紙。變回來之前，離開縫隙。|Paper Stanley: you are flat. Be out of the gap before it wears off.
candy.4|危害廢料：唾液燒穿了你的舌頭。|Hazardous Waste: your own spit burns your tongue.
candy.5|天才糖：你突然明白了一切！……大概吧。|Genius Candy: you suddenly understand everything! ...Probably.
candy.6|杏仁薄荷糖：口氣清新。|Almond Mint: fresh breath.
candy.crave|你想再吃一顆。再一顆就好。|You want another. Just one more.
candy.squashed|效果結束時，你還在縫裡。|It wore off while you were still in the gap.

mirror.look|一面兩米多寬的鏡子。上面掛著綠色的逃生標識。看著它一會兒。|A mirror over two metres wide, under a green exit sign. Look into it for a while.
mirror.see.0|鏡子裡的你慢了半拍。|Your reflection is half a beat late.
mirror.see.1|鏡子裡不是走廊。是你家的客廳，燈還亮著。|It is not the hallway in there. It is your living room, with the light still on.
mirror.see.2|有人在鏡子裡背對著你做飯。你認得那個背影。|Someone in the mirror is cooking with their back to you. You know that back.
mirror.see.3|鏡子裡是一個普通的下午。陽光照在你的床上。|An ordinary afternoon in the mirror. Sunlight on your bed.
mirror.see.4|鏡子裡的人回頭對你笑了一下，招了招手。|The person in the mirror looks back, smiles, and waves.
mirror.see.end|影像消失了。只剩你自己，和牆上的「出口」兩個字。|The image fades. Only you are left, and the word EXIT on the wall.
mirror.hit|鏡子裡的你先出手了。|Your reflection hits first.

jar.empty|空的記憶罐打不開。得有人在你附近死去。|An empty jar cannot be opened. Someone has to die near you.
jar.filled.0|記憶罐亮起粉色的光：一段快樂的記憶。|The jar glows pink: a happy memory.
jar.filled.1|記憶罐亮起藍色的光：一段悲傷的記憶。|The jar glows blue: a sad memory.
jar.filled.2|記憶罐亮起紅色的光：一段暴力的記憶。|The jar glows red: a violent memory.
jar.filled.3|記憶罐亮起綠色的光：一段淡然的記憶。|The jar glows green: a calm memory.
jar.filled.4|記憶罐亮起紫色的光：一段膽怯的記憶。|The jar glows purple: a timid memory.
jar.filled.5|記憶罐亮起黃色的光：一段勇敢的記憶。|The jar glows yellow: a brave memory.
jar.filled.6|記憶罐變成一片漆黑：實體的記憶。|The jar turns pitch black: the memory of an entity.
jar.warn|罐子裡的光球不安地撞著玻璃。周圍有 %s 個威脅。|The orbs knock against the glass. Threats nearby: %s
jar.mem.0.0|一個女孩在生日派對上吹熄蠟燭。蛋糕上的名字你不認識。|A girl blows out birthday candles. You do not know the name on the cake.
jar.mem.0.1|下雨的週日早上，廚房裡有煎蛋的味道。|A rainy Sunday morning. Eggs frying in the kitchen.
jar.mem.1.0|有人在醫院走廊上奔跑，手裡握著一張照片。|Someone runs down a hospital corridor, holding a photograph.
jar.mem.1.1|一隻狗在門口，等著一個不會再回家的人。|A dog at the door, waiting for someone who will not come home.
jar.mem.2.0|一只酒瓶。一聲尖叫。後面什麼都沒有了。|A bottle. A scream. Then nothing.
jar.mem.2.1|他一直跑，一直跑，直到聽見自己的骨頭斷掉。|He ran and ran, until he heard his own bone break.
jar.mem.3.0|有人坐在走廊盡頭喝完最後一瓶杏仁水，不再找出口了。|Someone at the end of a hall finishes their last almond water. They have stopped looking for the exit.
jar.mem.3.1|海浪來了又走。沒有人說話。|Waves come and go. Nobody speaks.
jar.mem.4.0|躲在櫃子裡。外面的腳步停了下來。|Hiding in a cupboard. The footsteps outside have stopped.
jar.mem.4.1|他放開了同伴的手。|He let go of his friend's hand.
jar.mem.5.0|「你們先走。」他把門從裡面關上。|"Go on ahead." He shut the door from the inside.
jar.mem.5.1|她往黑暗裡走回去，因為還有人在裡面。|She walked back into the dark, because someone was still in there.
jar.mem.6.0|沒有畫面。只有飢餓，和你的氣味。|No picture. Only hunger, and your scent.
jar.mem.6.1|你從天花板上往下看。下面的那個人，是你。|You are looking down from the ceiling. The person below is you.

lamp.follow|小檯燈抖了抖燈罩，跳到你腳邊。|The little lamp shakes its shade and hops to your feet.
pet.follow.bird|機械鳥展開翅膀，發出開機的聲響。|The robot bird spreads its wings with a startup chime.
pet.follow.cat|機械貓伸了個懶腰。它的眼睛在黑暗裡發亮。|The robot cat stretches. Its eyes shine in the dark.
pet.follow.dog|機械狗搖著尾巴，開始嗅聞地板。|The robot dog wags its tail and starts sniffing the floor.
pet.follow.gecko|機械壁虎黏在你旁邊的牆上。貼著牆蹲下就能跟著爬。|The robot gecko sticks to the wall. Sneak against a wall to climb with it.
pet.follow.hamster|機械倉鼠在你腳邊轉圈。看著它讓人安心。|The robot hamster runs in circles. It is calming to watch.
pet.follow.rabbit|機械兔子跳了起來。|The robot rabbit hops.
pet.flat|你的機械寵物停了下來。它需要一顆電池。|Your robot pet has stopped. It needs a battery.
pet.bird|機械鳥的偵查回報：附近有 %s 個實體（已標示）|Bird scout report: %s entities nearby (marked)
pet.dog.foe|機械狗低吼：實體在 %s|The dog growls: entity at %s
pet.dog.item|機械狗聞到了物資：%s|The dog smells supplies: %s

gum.citrus|一股強烈的柑橘味。非常好吃。|A powerful citrus flavour. Delicious.
gum.burn|你的喉嚨開始灼痛。|Your throat begins to burn.
gum.limp|你的手腳不聽使喚了。|Your arms and legs stop obeying you.
gum.wake|你醒了過來。你不記得剛才發生了什麼，也不記得自己從哪裡來。|You come to. You do not remember what happened, or where you came from.

scarecrow.look|稻草人守著這片田。它腳下放著一個空盤子。|The scarecrow guards the field. There is an empty plate at its feet.
scarecrow.offer|你把食物放在它腳下。明天再回來看看。|You leave the food at its feet. Come back tomorrow.
scarecrow.wait|食物還在。它還沒有動。|The food is still there. Untouched.
scarecrow.eaten|盤子空了。你得到了在這片土地上居住的許可。|The plate is empty. You may live on this land.
scarecrow.permit|你是被允許留在這裡的人。|You are allowed to stay here.
scarecrow.anger|你不尊重這片土地。厄運跟上了你。|You have disrespected the land. Misfortune follows you.

ghostlight.look|一盞落地的鐵架燈。人形的東西不肯走進它的光裡。|A lamp on an iron stand. Nothing shaped like a person will step into its light.
ghostlight.burst|燈泡已經爆了。|The bulb has burst.
ghostlight.pop|光裡站了太多東西。燈泡爆裂了！|Too many of you in the light. The bulb bursts!
ghostlight.stage|你站在舞台上。台下坐滿了人，沒有一個人有臉。|You are on a stage. The house is full, and nobody in it has a face.

shard.death.0|裂片飛進你的眼睛。你看見自己躺在一條黃色的走廊裡，已經很久了。|The shards fly into your eyes. You see yourself lying in a yellow hallway. It has been a long time.
shard.death.1|裂片飛進你的眼睛。你看見自己的骨頭一根一根被壓碎。|The shards fly into your eyes. You watch your bones crushed, one by one.
shard.death.2|裂片飛進你的眼睛。你看見自己的臉上全是疤，頭裡是空的。|The shards fly into your eyes. Your face is scarred, and your head is hollow.
shard.death.3|裂片飛進你的眼睛。你看見門就在前面，而你沒有走到。|The shards fly into your eyes. The door was right there. You did not reach it.

scarab.whisper|你對著聖甲蟲低語。它展開翅膀，亮起藍光。|You whisper to the scarab. It opens its wings and shines blue.
scarab.thanks|「謝謝你。」牠收起翅膀，安靜下來。|"Thank you." It folds its wings and goes quiet.
scarab.end|一分鐘到了。聖甲蟲收起了翅膀。|One minute is up. The scarab folds its wings.
scarab.rest|聖甲蟲還在休息。|The scarab is still resting.
lost.look|一具失落一族的屍體。|The body of one of the Lost.
lost.scarab|屍體的手裡握著一隻金屬般的甲蟲。你把它拿了起來。|A metallic beetle is clasped in the dead hand. You take it.
lost.nothing|屍體上沒有甲蟲。|There is no scarab on the body.
lost.empty|已經有人翻過這具屍體了。|Someone has already searched this body.

royal.eat|一口。你完全飽了。從來沒有這麼滿足過。|One bite. You are completely full. You have never been this satisfied.
royal.crave|你還在想那個味道。|You are still thinking about that taste.
royal.cannot_resist|你忍不住了。你又吃了一塊皇家口糧。|You cannot help yourself. You eat another royal ration.
royal.bland|其他食物都沒有味道。|Nothing else tastes of anything.

silence.drink|你把寂靜喝了下去。你聽不見自己的尖叫。|You drink the silence. You cannot hear yourself scream.
silence.boom|電流通過寂靜汁液。所有存在裡面的聲音同時放了出來。|Current runs through the liquid silence. Every sound it held comes out at once.

phonograph.0|旋律很好聽。再聽一會兒吧。|What a lovely tune. Stay a little longer.
phonograph.1|你在這裡多久了？門好像打不開。|How long have you been here? The door will not open.
phonograph.2|沒關係。你可以留在這裡。|It is all right. You can stay.
phonograph.door|門打不開。留聲機還在播。|The door will not open. The phonograph is still playing.
phonograph.touch|唱針抬不起來。快離開這個房間。|The needle will not lift. Leave this room.

squirt.tank|%s，還能射 %s 次|%s, %s shots left
squirt.empty|水槍是空的。副手拿一瓶液體或一桶水來裝。|The tank is empty. Hold a bottle of liquid or a water bucket in your off hand.
squirt.loaded|裝入：%s|Loaded: %s
liquid.none|空的|Empty
liquid.water|水|Water
liquid.almond|杏仁水|Almond water
liquid.cashew|腰果水|Cashew water
liquid.repellent|驅笑劑|Smiler repellent
liquid.fire_oil|火油|Fire oil
liquid.pain|液態痛苦|Liquid pain
liquid.memory|記憶汁|Memory juice

wayback.broken|螢幕是黑的。這台回溯機器已經壞了。|The screen is dark. This Wayback Machine is broken.
wayback.idle|「請把物品放在 30 公分內。」右鍵：還原；蹲下右鍵：回到原材料。|"Place an object within 30 cm." Use: restore. Sneak + use: back to raw materials.
wayback.busy|機器還在處理上一件東西。|The machine is still working on the last item.
wayback.raw|你看著它一步一步退回還沒被做出來的時候。|You watch it go back, step by step, to before it was made.
wayback.restored|它回到了全新的那一天。|It is back to the day it was new.
wayback.history|螢幕播放著「%s」的歷史。沒有需要還原的地方。|The screen plays the history of "%s". There is nothing to restore.
wayback.norecord|查無這件物品的製造紀錄。|No record of how this was made.

clump.need_gun|爆團彈要用霰彈槍發射。|Clumpshot must be fired from a shotgun.
clump.no_ammo|沒有爆團彈。|You have no clumpshot.
mask.on|面具貼上了你的臉。它剛剛好。|The mask settles onto your face. A perfect fit.
mask.urge.0|他們都在看你。讓他們閉上眼睛。|They are all looking at you. Close their eyes.
mask.urge.1|手好癢。|Your hands itch.
mask.urge.2|舞會還缺一個人倒下。|The ball is missing one body on the floor.
mask.loose|杏仁水讓你清醒過來。面具鬆開了，現在可以摘掉它。|The almond water clears your head. The mask loosens. You can take it off now.
babel|嘴唇微微發亮。你聽得懂任何人說的話了。|Your lips glow faintly. You can understand anyone now.
ink.blank|你想不起自己寫了什麼。那裡是一片空白。|You cannot remember what you wrote. The space is blank.
ink.erased|墨水碰到的字消失了。|Whatever the ink touched is gone.
medal.get|你完成了某件事。口袋裡多了一枚獎章。|You have completed something. There is a medal in your pocket.
medal.0|背面刻著：「幹得好，孩子！享受你的勞動成果吧。」|On the back: "Good job, kid! Enjoy the fruits of your labour."
medal.1|背面刻著：「你做了你該做的。繼續前進吧。」|On the back: "You did what you had to. Keep going."
medal.2|背面刻著：「我為你驕傲。你一直有按下按鈕的天賦。」|On the back: "I am proud of you. You always had a gift for pressing buttons."
medal.3|背面刻著：「你永遠與我們同在。記住這一點。」|On the back: "You are always with us. Remember that."

gashapon.drop|喀啦。掉出一瓶冰涼的豆奶。不用錢。|Clunk. A cold bottle of soy milk. Free of charge.
gashapon.wait|扭蛋機還在轉。|The machine is still turning.
milk.heated|豆奶熱好了。|The soy milk is hot.
milk.lucky|熱的那瓶是運氣款。你今天會很走運。|It was the luck flavour, and it was hot. Today is your lucky day.
milk.unlucky|那不是香蕉口味。冷的運氣款會帶來厄運。|That was not banana. Cold luck milk brings misfortune.
milk.badluck|倒楣的事發生了。|Something unlucky happens.
glasses.stuck|眼鏡貼在你臉上。你從後面看著自己。|The glasses cling to your face. You watch yourself from behind.
marsh.raw|沒有融化的棉花糖像水泥一樣沉在胃裡。|Unmelted, it sits in your stomach like cement.
marsh.how|融化：對著火把或營火按右鍵|To melt: right-click a torch or a campfire
marsh.melt|棉花糖融化了，香味飄了出去。|The marshmallow melts. The smell drifts away down the hall.
marsh.ache|你吃太多了。頭痛、胃痛。|You have eaten too many. Your head and stomach ache.
marsh.skin|你的皮膚變得又白又鬆軟。|Your skin is turning white and fluffy.
marsh.turn|你變成了一大塊棉花糖。|You have become one large marshmallow.
ouija.hello|指針自己動了起來：「我 在 這 裡」|The planchette moves on its own: "I  A M  H E R E"
ouija.a.0|「你 瘦 了」|"Y O U  L O S T  W E I G H T"
ouija.a.1|「不 冷」|"N O T  C O L D"
ouija.a.2|「別 找 我」|"D O  N O T  L O O K  F O R  M E"
ouija.a.3|「是」|"Y E S"
ouija.a.4|「不」|"N O"
ouija.a.5|「記 得 那 天 的 海 嗎」|"R E M E M B E R  T H E  S E A"
ouija.a.6|「那 不 是 你 的 錯」|"I T  W A S  N O T  Y O U R  F A U L T"
ouija.a.7|「他 們 在 聽」|"T H E Y  A R E  L I S T E N I N G"
ouija.a.8|「往 前 走」|"K E E P  W A L K I N G"
ouija.a.9|指針停在月亮上，不動了。|The planchette stops on the moon and stays there.
ouija.bye|「再 見」指針停了下來。幾個小時內不會再有人回答。|"G O O D B Y E" The planchette stops. No one will answer for some hours.
ouija.rest|沒有人回答。|No one answers.
freshener|芒果的味道。現實安定了下來。|It smells of mango. Reality settles down.

tape.end|這一面播完了。|This side of the tape has ended.
musician.not_yet|音樂家看了看你：「你還撐得住。等你真的需要的時候再來。」|The musician looks you over. "You are holding up. Come back when you really need it."
musician.gift|音樂家把一台舊錄音機放進你手裡：「這能陪你走一段。」|The musician presses an old recorder into your hands. "This will keep you company."

vial.0|晶體是綠松石色。寒意退去，傷口開始收攏。|The crystal is turquoise. The chill leaves; your wounds begin to close.
vial.1|晶體是紫色的。你的內臟被撕開了。|The crystal is purple. It tears at your insides.
vial.2|晶體是寶石紅。體溫升高，力氣回來了。|The crystal is ruby. Your temperature climbs and your strength returns.
vial.3|晶體是瑪瑙黑。傷口全部癒合了……好得太快了。|The crystal is onyx. Every wound heals... far too quickly.
vial.4|晶體是深海軍藍。天旋地轉，但是感覺很好。|The crystal is navy. The world spins, and it feels wonderful.
vial.5|晶體是石英白。你聽見自己的骨頭在移動。|The crystal is quartz white. You can hear your bones moving.
vial.crystal.0|癒合的傷口摸起來像玻璃。|The healed wound feels like glass.
vial.crystal.1|結晶爬上了你的手臂。|Crystal creeps up your arm.
vial.crystal.2|你快要不能動了。|You can barely move.
vial.withdrawal|你想再喝一瓶深藍色的。你的手在發抖。|You want another navy vial. Your hands are shaking.
vial.become|你不再是你了。|You are no longer you.

link.need|把它戴在野生的刺劍水母頭上。|Put it on a wild Rapier Jelly.
link.wrong|這頂小帽子只適合刺劍水母。|This little hat only fits a Rapier Jelly.
link.on|小帽子亮了起來。你的腦袋裡多了一個聲音：「你好？」|The little hat lights up. There is a new voice in your head: "Hello?"
link.mood.1|帽子是粉色的：「跟你走在一起很開心。」|The hat is pink: "Walking with you is nice."
link.mood.2|帽子變成藍色：「好痛。」|The hat turns blue: "It hurts."
link.mood.3|帽子變成黃色：「你在害怕。我也是。」|The hat turns yellow: "You are scared. So am I."
link.mood.4|帽子變成紫色：「那邊有東西！那邊那邊！」|The hat turns purple: "Something over there! Over there!"
star.addict|你吃了太多星形糖。你想要更多。|You have had too much star candy. You want more.
stick.need_food|副手拿著要測的食物。|Hold the food to test in your off hand.
stick.red|棒子碰到「%s」，變成了紅色。不乾淨。|The stick touches "%s" and turns red. Contaminated.
stick.white|棒子碰到「%s」，還是白色。沒有有害微生物（驗不出毒素和輻射）。|The stick touches "%s" and stays white. No harmful microbes (it cannot detect toxins or radiation).
stick.wild|這不是 M.E.G. 發的那種。是 G9hS54。你被感染了。|This was not one of the M.E.G. ones. It is G9hS54. You are infected.

book.fall|你翻開書。書不見了。你在書裡面。|You open the book. The book is gone. You are inside it.
book.line.0|「……於是他翻開書，發現自己在書裡面……」|"...and so he opened the book, and found himself inside it..."
book.line.1|「第 4,812 頁：這個房間和上一個房間一模一樣。」|"Page 4,812: this room is the same as the last."
book.line.2|「這一頁寫著你剛才做過的事。」|"This page describes what you just did."
book.line.3|「讀者停下來，聽了一會兒。」|"The reader stopped and listened for a while."
book.line.4|頁邊有人用鉛筆寫著：不要數房間。|Someone has pencilled in the margin: do not count the rooms.
book.out|故事講到你走出去的地方。你走了出來。|The story reaches the part where you walk out. You walk out.
tcg.card|你抽到了：%s（%s）|You pulled: %s (%s)
tcg.rarity.0|普通|Common
tcg.rarity.1|稀有|Uncommon
tcg.rarity.2|史詩|Rare
tcg.rarity.3|傳說閃卡|Legendary foil

outlet.look|一個普通的插座。可以幫裝置充電。|An ordinary outlet. It can charge a device.
outlet.gone|牆上只剩一個洞。|There is only a hole in the wall.
outlet.dead|你把插座撬了下來。電停了。|You pry the outlet loose. The power dies.
outlet.endless|你把插座撬了下來。它沒有接任何線，但還有電。|You pry the outlet loose. It is wired to nothing, and it still has power.
outlet.msg.0|裝置收到一則訊息：「不要拔掉。」|Your device receives a message: "do not unplug"
outlet.msg.1|裝置收到一則訊息：「你家的燈還亮著」|Your device receives a message: "the lights are still on at your house"
outlet.msg.2|裝置收到一則訊息：「3 3 3 3 3 3 3」|Your device receives a message: "3 3 3 3 3 3 3"
outlet.msg.3|裝置收到一則訊息：「我看得到你的手」|Your device receives a message: "i can see your hand"
outlet.msg.4|裝置收到一則訊息：「電費已由其他人支付。」|Your device receives a message: "Your bill has been paid by someone else."
outlet.msg.5|裝置收到一則訊息：「喂？有人在嗎？這裡好暗」|Your device receives a message: "hello? is anyone there? it is so dark"
lightning.self|你拔開瓶塞。閃電找到了最近的導體——你。|You pull the cork. The lightning finds the nearest conductor: you.
lightning.black|黑色的閃電自己炸開了瓶子。|The black lightning blows its own bottle apart.

tarot.draw|你抽到：%s。20 秒內大聲唸出來（再按一次右鍵）！|You draw: %s. Read it aloud within 20 seconds (use again)!
tarot.read|你大聲唸出：「%s」|You read aloud: "%s"
tarot.burn|你沒有唸出來。牌燒了起來。|You did not read it. The card bursts into flames.
tarot.locked|牌盒打不開。還要等 %s 分鐘。|The deck will not open. %s minutes to go.
tarot.star|☆ %s|☆ %s
tarot.nostar|星星在原地打轉。附近沒有出口。|The star spins in place. There is no exit nearby.
tarot.stuck|桌上擺滿了食物。每一樣都黏在桌上。|A table full of food. Every piece is stuck to it.
tarot.again|你又回到了這裡。|You are back here again.
tarot.upright|（正位）| (upright)
tarot.reversed|（逆位）| (reversed)
tarot.name.0|0 愚者|0 The Fool
tarot.name.1|I 魔術師|I The Magician
tarot.name.2|II 女祭司|II The High Priestess
tarot.name.3|III 女皇|III The Empress
tarot.name.4|IV 皇帝|IV The Emperor
tarot.name.5|V 教皇|V The Hierophant
tarot.name.6|VI 戀人|VI The Lovers
tarot.name.7|VII 戰車|VII The Chariot
tarot.name.8|VIII 正義|VIII Justice
tarot.name.9|IX 隱者|IX The Hermit
tarot.name.10|X 命運之輪|X Wheel of Fortune
tarot.name.11|XI 力量|XI Strength
tarot.name.12|XII 倒吊者|XII The Hanged Man
tarot.name.13|XIII 死神|XIII Death
tarot.name.14|XIV 節制|XIV Temperance
tarot.name.15|XV 惡魔|XV The Devil
tarot.name.16|XVI 塔|XVI The Tower
tarot.name.17|XVII 星星|XVII The Star
tarot.name.18|XVIII 月亮|XVIII The Moon
tarot.name.19|XIX 太陽|XIX The Sun
tarot.name.20|XX 審判|XX Judgement
tarot.name.21|XXI 世界|XXI The World
tarot.fx.0|你回到了這一層的起點。|You are back at the beginning of this level.
tarot.fx.0.r|你的手腳變得笨拙。|You become clumsy.
tarot.fx.1|你的雙手變得靈巧無比。|Your hands become impossibly deft.
tarot.fx.1.r|你開始看見、聽見不存在的實體。|You begin to see and hear entities that are not there.
tarot.fx.2|直覺告訴你，它們在哪裡。|Instinct tells you where they are.
tarot.fx.2.r|所有人都在騙你。|Everyone is lying to you.
tarot.fx.3|有什麼東西溫柔地護住了你。|Something gently shields you.
tarot.fx.3.r|你把自己的生命給了別人。|You give your life away to others.
tarot.fx.4|一把手槍出現在你手中。裡面有五發子彈。|A pistol appears in your hand. Five rounds.
tarot.fx.4.r|你的武器碎了。|Your weapon shatters.
tarot.fx.5|別人都願意聽你說話。|People are willing to listen to you.
tarot.fx.5.r|所有人都避開你。|Everyone avoids you.
tarot.fx.6|你覺得被愛著。|You feel loved.
tarot.fx.6.r|從來沒有這麼孤單過。|You have never been this lonely.
tarot.fx.7|十分鐘內，沒有東西能傷到你。|For ten minutes, nothing can hurt you.
tarot.fx.7.r|你變成了石像。十分鐘。|You turn to stone. Ten minutes.
tarot.fx.8|一張擺滿補給的桌子出現了。|A table laden with supplies appears.
tarot.fx.8.r|一張擺滿補給的桌子出現了。|A table laden with supplies appears.
tarot.fx.9|你的思緒非常清楚。|Your thoughts are perfectly clear.
tarot.fx.9.r|你口袋裡的東西變成了黃金。|Something in your pocket turns to gold.
tarot.fx.10|命運站在你這邊。|Fortune is on your side.
tarot.fx.10.r|命運不站在你這邊。|Fortune is not on your side.
tarot.fx.11|你看著的對象，力氣流進了你身體裡。|The strength of whoever you look at flows into you.
tarot.fx.11.r|力氣從你身體裡流走。|Strength drains out of you.
tarot.fx.12|你變得虛弱，但是死不了。|You are weak, but you cannot die.
tarot.fx.12.r|你只剩一口氣。|You are down to your last breath.
tarot.fx.13|壞事全都變成了好事。|Everything bad turns good.
tarot.fx.13.r|時間開始重複。|Time begins to repeat.
tarot.fx.14|你感覺得到哪一條路是安全的。|You can feel which way is safe.
tarot.fx.14.r|每一條路都不安全。|No way is safe.
tarot.fx.15|你的感官敏銳得可怕。|Your senses sharpen, horribly.
tarot.fx.15.r|這裡看起來很安全。|It looks safe here.
tarot.fx.16|六顆小炸彈落下。它們不傷人。|Six small bombs fall. They do not harm people.
tarot.fx.16.r|地面在你周圍拱起。|The ground heaves up around you.
tarot.fx.17|一顆星星飄在你面前，指著路。|A star floats before you, pointing the way.
tarot.fx.17.r|一顆星星飄在你面前。它好像心不在焉。|A star floats before you. It seems distracted.
tarot.fx.18|月光讓你充滿力量。|Moonlight fills you with strength.
tarot.fx.18.r|你什麼都不想做了。|You do not want to do anything any more.
tarot.fx.19|太陽亮起。除了你，誰都看不見了。|The sun blazes. No one but you can see.
tarot.fx.19.r|太陽亮起。你什麼都看不見了。|The sun blazes. You cannot see a thing.
tarot.fx.20|你被審判了。|You have been judged.
tarot.fx.20.r|你被審判了。結果是顛倒的。|You have been judged. The verdict is reversed.
tarot.fx.21|全世界停了十秒。|The whole world stops for ten seconds.
tarot.fx.21.r|你停了十秒。全世界沒有。|You stop for ten seconds. The world does not.

cashew.drink|這不是杏仁水。你全身發冷，喘不過氣。|This is not almond water. You go cold all over and cannot breathe.
string.points|出口 %s　基地 %s　危害 %s|Exit %s   Base %s   Hazard %s
string.found|你醒來的時候，手裡握著一條紅線。你已經不在剛才的地方了。|When you come to, there is a red string in your hand. You are not where you were.
string.back|線又回到了你手上。|The string is back in your hand.
silver_tongue|你說的每一句話都很有道理。|Everything you say makes perfect sense.
silver_tongue.calm|他們點點頭，決定相信你。|They nod. They have decided to believe you.
backrom.need|一台舊遊戲機。它要插卡帶。|An old console. It needs a cartridge.
backrom.0|GAM：主角的頭是一只茶壺。你突然非常想喝茶。遊戲在看你。|GAM: the hero has a teapot for a head. You badly want some tea. The game is watching you.
backrom.1|DEATH GUY!!：你贏了 9990 億個遊戲獎。然後螢幕上的喪屍抬起頭，叫了你的名字。|DEATH GUY!!: it has won 999 billion game awards. Then the zombie on the screen looks up and says your name.
backrom.2|CLOWNS：你昏睡過去，夢見自己在搶銀行。醒來時，贓物就在手上。|CLOWNS: you pass out and dream of a bank job. When you wake, the loot is in your hands.
backrom.3|TOTALLY FINISHED GAME：畫面破圖了。然後，破圖的是你。|TOTALLY FINISHED GAME: the screen glitches. Then you do.
pain.drink|你喝到了別人的痛。|You are drinking someone else's pain.
pain.inside|它從裡面開始侵蝕你。只有血清救得了你。|It is eating you from the inside. Only the antiserum can save you.
cube.armed|按下去了。一秒內丟出去！（右鍵丟出）|Pressed. Throw it within a second! (use again)
cube.self|你沒有把它丟出去。|You did not throw it.
cube.emptying|按著第四面……%s/%s|Holding face four... %s/%s
cube.emptied|小方塊吐出了一團殘骸。它又可以用了。|The little cube coughs up the wreckage. It can be used again.
pocket.found|你碰到戒指的瞬間，手上的東西被收了進去。|The moment you touch the ring, whatever you are holding vanishes into it.
pocket.watch|外面的狗全都叫了起來。鄰里守望知道了。八分鐘內逃到 Level 10！|Every dog on the street starts barking. The Neighborhood Watch knows. Reach Level 10 within eight minutes!
pocket.time|鄰里守望：%s:%s|Neighborhood Watch: %s:%s
pocket.escaped|你踏進麥田。後面的腳步聲停在路口。|You step into the wheat. The footsteps stop at the end of the road.
pocket.caught|時間到了。他們已經在門口。|Time is up. They are at the door.
pocket.page|口袋 %s/%s|Pocket %s/%s
safe.empty|保險箱是空的。|The safe is empty.
herald|一個十四面體懸在三米高的地方。它曾經會發光。現在它什麼都不做。|A fourteen-sided solid hangs three metres up. It used to shine. Now it does nothing.

letter.appear|你的口袋裡多了一封信。右下角是親人的名字。|There is a letter in your pocket. In the corner is the name of someone you love.
letter.line.0|一片白光。你聽見一個很久沒聽到的聲音。|White light. You hear a voice you have not heard in a long time.
letter.line.1|「你走了好遠啊。」|"You have come such a long way."
letter.line.2|「我一直都在。你只是看不到我。」|"I have been here all along. You just could not see me."
letter.line.3|「再走一下。前面有地方可以休息。」|"Just a little further. There is somewhere to rest up ahead."
letter.after|你睜開眼睛。這裡很安全。那封信不見了，但你覺得好多了。|You open your eyes. It is safe here. The letter is gone, but you feel better.
map.broken|地圖上寫著：「你沒時間了」|The map reads: "YOU ARE OUT OF TIME"
prayer.sip|杯子喝了一口。喝的是你。|The glass takes a sip. Of you.
prayer.break|杯子碎了。|The glass shatters.
throne.precious|你看見那張鐵椅。它非常珍貴。你不知道為什麼。|You see the iron chair. It is precious. You cannot say why.
throne.sit|你坐了一會兒。只是一張冰冷的鐵椅。|You sit for a while. It is only a cold iron chair.
throne.bless.0|你的頭腦從來沒有這麼清醒過。|Your mind has never been this clear.
throne.bless.1|你知道了這一層藏著的事。|You learn what this level has been hiding.
throne.bless.2|你不再害怕了。|You are no longer afraid.
throne.bless.3|你的心智變得更寬廣。|Your mind grows wider.
throne.bless.4|你的靈魂向外延展了一點點。|Your soul stretches outwards, just a little.
boat.warn|一艘擱在這裡的帆船。乘客會被「消毒」，很少有人活下來。確定的話，再上一次船。|A sailing boat, stranded here. Passengers are "disinfected", and few survive. Board again if you are sure.
boat.disinfect|船動了。白色的霧灌進船艙，燒掉一切活著的東西。|The boat moves. White mist floods the hold and burns away everything alive.

whisper.0|「嗨，呃，測試。我叫 T。我在一個像旅館的地方。滿漂亮的。」|"Hi, uh, testing. My name is T. I am in some kind of hotel. It is pretty."
whisper.1|「第二天。有人在別的樓層彈鋼琴。我要去看看。」|"Day two. Somebody is playing piano on another floor. I am going to look."
whisper.2|「門牌的號碼會變。我確定我剛才走過這裡。」|"The room numbers change. I am sure I have been past here."
whisper.3|「水喝完了。我聽到有人叫我的名字。我沒有告訴任何人我的名字。」|"Out of water. Someone called my name. I have not told anyone my name."
whisper.4|「它學會了我的聲音。如果你聽到我在求救，不要過來。」|"It has learned my voice. If you hear me calling for help, do not come."
whisper.5|（奔跑。喘氣。一扇門。又一扇門。）|(Running. Breathing. A door. Another door.)
whisper.6|（很長的安靜。然後，有東西在咀嚼。）|(A long silence. Then, something chewing.)
whisper.7|「救救我，」錄音裡的聲音說，「我就在你隔壁。」|"Help me," says the voice on the tape. "I am right next door."
whisper.urge|他就在附近。你應該去救他。|He is close by. You should go and save him.
whisper.turn_in|這種錄音應該交給 M.E.G.。|Recordings like this should be handed in to the M.E.G.
mannequin.look|「守護者」商店的櫥窗裡，站著一個沒有臉的人體模型。|A faceless mannequin stands in the window of the "Guardian" shop.
mannequin.seen|從現在開始，你的眼角一直有它。|From now on, it is always in the corner of your eye.
mannequin.saved|致命的一擊落在別的東西上。你聽見木頭裂開。眼角的人影不見了。|The killing blow lands on something else. You hear wood crack. The figure at the edge of your sight is gone.
tooth.need|石板上有兩個空格。用鐵砧在命名牌上寫下所愛者的名字，拿在副手。|There are two blanks on the tablet. Name a name tag after the one you love on an anvil, and hold it in your off hand.
tooth.home|你刻下「%s」。你的愛沒有動搖。你回家了，而那個人沒有。|You carve "%s". Your love did not waver. You go home. They do not.
tooth.take|你的愛有瑕疵。它拿走了你最珍貴的東西：%s|Your love is flawed. It takes the thing you treasure most: %s
choco.warn|開始有點膩了。|It is getting sickly.
choco.bitter|所有甜蜜終將變苦。|All that is sweet turns bitter in the end.
raffle.need|斯拉姆城鑄造廠抽獎：一次兩瓶杏仁水。|Slam City Foundry raffle: two almond waters a go.
raffle.win|特獎！一盞奧塔瓦靜謐燈。|Grand prize! An Ottava Lamp.
raffle.tooth|抽獎箱裡有一塊不屬於這裡的石板。|There is a stone tablet in the drum that does not belong there.
raffle.small|安慰獎：巧克力排。|Consolation prize: a chocolate bar.
raffle.lose|「銘謝惠顧」|"Better luck next time"
ottava.side|燈開太久了。你的耳朵裡開始流血。|The lamp has been on too long. Your ears are bleeding.
guide.follow|微光嚮導往前飄：物資在 %s|The glimmer guide drifts ahead: supplies at %s
corpse.look|一個穿西裝的中年男人，面朝下趴著。每一具都是同一張臉。你打開了他的公事包。|A middle-aged man in a suit, face down. Every one of them has the same face. You open his briefcase.
corpse.empty|公事包是空的。他看起來很疲倦，也很平靜。|The briefcase is empty. He looks tired, and at peace.
rounds|剩 %s 發|%s rounds left
pixie.empty|彈匣空了。還要大約 %s 天才會自己裝滿。|Empty. It refills itself in about %s days.
apple.warn|你的指甲在發光。你該停了。|Your fingernails are glowing. You should stop.
apple.sick|急性輻射病。你開始嘔吐。|Acute radiation sickness. You start to vomit.
apple.die|你就是那百分之五。|You are the five percent.
berry.first|你記住了這裡。以後吃下遷躍漿果，就會回到這裡。|This place is remembered. Eating warp berries will bring you back here.
berry.back|你像被拉穿了地板——回到第一次找到漿果的地方。|You are pulled down through the floor, back to where you first found the berries.
berry.soil|要種在泥土上。|It needs soil.
chekhov.appear|一把莫辛-納甘步槍出現在你腳邊。|A Mosin-Nagant lies at your feet.
chekhov.wait|還不是時候。|Not yet.
chekhov.fired|沒有聲音。目標不見了，槍也不見了。|No sound. The target is gone. So is the rifle.
chekhov.gone|步槍不見了。這一幕已經過去。|The rifle is gone. The scene has passed.
radio.0|「——歡迎回到『與藜麥聊天』，我是藜麥。」|"--and welcome back to Chatting with Quinoa. I'm Quinoa."
radio.1|「今天的天氣是：天花板。明天也是。」|"Today's weather: ceiling. Tomorrow, the same."
radio.2|「有位聽眾問：牆後面是什麼？更多的牆，親愛的。」|"A listener asks: what is behind the wall? More wall, dear."
radio.3|「請不要回頭。這跟節目無關，我只是建議。」|"Please do not turn around. That is not part of the show. It is just advice."
radio.4|「接下來是一段廣告。」（四十秒的呼吸聲）|"And now a word from our sponsors." (Forty seconds of breathing.)
radio.5|「我們收到一通電話。喂？喂？……他掛斷了。他每天都打來。」|"We have a caller. Hello? Hello? ...He hung up. He calls every day."
radio.6|「杏仁水小知識：你不知道是誰裝瓶的。」|"Almond water fact: nobody knows who bottles it."
radio.7|「給那位正在聽的人：鞋帶鬆了。」|"To the one listening: your shoelace is undone."
radio.8|「一首老歌送給 Level 6 的朋友。他們看不見收音機，但他們聽得到。」|"An old song for our friends on Level 6. They cannot see the radio, but they can hear it."
radio.9|「如果你把我放下，我會走。不要難過。」|"If you put me down, I will go. Do not be sad."
radio.10|「整點報時：現在是整點。」|"Time check: it is o'clock."
radio.11|「我是藜麥，您收聽的是……」（雜訊）|"I'm Quinoa, and you are listening to..." (static)
gel.what|副手拿著要充電的裝置。|Hold the device to charge in your off hand.
gel.overload|藍凝膠過充了！|The blue gel overcharges!
watch.note|倒數：%s　直到 2029 年 9 月 7 日 02:38:13|Counting down: %s   until 7 September 2029, 02:38:13
meg.parcel|「有你的包裹。沒有寄件人。」裡面是一只卡西歐錶。|"Parcel for you. No sender." Inside is a Casio watch.
meg.recording|M.E.G. 收下了臨終低語。「謝謝你。我們會好好保管他。」|The M.E.G. takes the recording. "Thank you. We will look after him."
argus.invite|一隻眼睛在牆上睜開。阿爾戈斯之眼看見了你做過的事。靜下心來。|An eye opens in the wall. The Eye of Argus has seen what you have done. Still your mind.
argus.grant|你在心裡喊出它的形狀。懲罰者落進你手中。|You call its shape in your mind. The Retributor falls into your hands.
retributor.weak|你的意志太弱。它不肯回應。|Your will is too weak. It does not answer.
retributor.pain|你在同一個地方感覺到那個傷口。|You feel the wound in the same place.
retributor.voice.0|「他們該死。你也是。」|"They deserve it. So do you."
retributor.voice.1|「再一發。」|"One more."
retributor.voice.2|「你的手很穩。真可惜。」|"You have steady hands. What a pity."
retributor.chronic|你的身體記得每一個傷口。|Your body remembers every wound.
tabernacle.stand|一個銀色的聖體龕，鎖著。頂上少了一個十字架。你應該跪下。（蹲著右鍵）|A silver tabernacle, locked. A cross is missing from the top. You ought to kneel. (sneak + use)
tabernacle.quiet|它現在很安靜。|It is quiet now.
tabernacle.pray.0|你知道裡面是什麼：沾了咖啡漬的馬克杯、便攜式燈罩、便攜式收音機、一片止痛藥。|You know what is inside: a coffee-stained mug, a portable lampshade, a portable radio, one painkiller.
tabernacle.pray.1|你知道裡面是什麼：一朵罌粟花，用粉紅色的腰帶繫著。|You know what is inside: a poppy, tied with a pink sash.
tabernacle.pray.2|你知道裡面是什麼：一面圖案模糊的旗子、綠色筆記本、紅色鋼筆。|You know what is inside: a flag you cannot make out, a green notebook, a red pen.
tabernacle.pray.3|你知道裡面是什麼：一疊現金、拍立得相機、一枚婚戒。|You know what is inside: a stack of cash, a Polaroid camera, a wedding ring.
tabernacle.pray.4|你知道裡面是什麼：身分證、火腿起司三明治、一份小報。|You know what is inside: an ID card, a ham and cheese sandwich, a tabloid.
tabernacle.pray.5|你知道裡面是什麼。你說不出口。底座上有一行小字：「至少我們知道自己在做夢」|You know what is inside. You cannot say it. In tiny letters on the base: "at least we know we are dreaming"
sage.look|像石英一樣的晶體。有人說它能治病，沒有人證實過。|A crystal much like quartz. Some say it heals. Nobody has proved it.
sage.curse|水晶裡有人附了咒。你不見了。|Someone had cursed the crystal. You vanish.
tv.ad.0|「你累了嗎？坐下。坐下。坐下。」|"Are you tired? Sit. Sit. Sit."
tv.ad.1|「現在訂購，就送您一個新的現在！」|"Order now and receive a brand new now!"
tv.ad.2|「不用付錢！它是自由的！你不是！」|"No payment needed! It is free! You are not!"
tv.ad.3|「九成的觀眾表示無法離開。」|"Nine out of ten viewers say they cannot leave."
tv.ad.4|「離螢幕近一點。再近一點。摸摸看。」|"Come closer to the screen. Closer. Touch it."
tv.ad.5|「廣告之後，還有更多廣告。」|"More adverts, after these adverts."
tv.burn|外殼像剛出窯的黏土一樣燙。|The casing is as hot as clay fresh from the kiln.
fruit.eyes|果汁刺得你流淚。眨眼之後，一切都清晰得過分。|The juice stings. You blink, and everything is far too sharp.
fruit.drunk|你吃了超過五個。視線模糊，反應遲鈍。|That was more than five. Your vision blurs and your reactions slow.
fruit.crave|你一直在想亞格魯格亞果。|You keep thinking about agrugua fruit.
lag.power|能量用完了，需要充電。|Out of power. It needs charging.
lag.pulse|一道脈衝刪掉了 %s 個目標周圍的現實。|The pulse deletes reality around %s targets.
lag.hot|機器燙得拿不住。停下來讓它冷卻！|The machine is too hot to hold. Stop and let it cool!
lag.boom|過載。你周圍的現實整塊被刪掉了。|Overload. A whole block of reality around you is deleted.
bag.worn|布包褪色了，全是刮痕和補丁。它撐不了多久了。|The bag is faded, scratched and patched. It will not last much longer.
bag.made|你把碎屑倉縫進袋底。袋子裡面突然變得很深。|You sew the debris bin into the bottom. The bag is suddenly very deep.
bag.cashew|這個包沾過腰果水。縫進去的碎屑倉掉了出來。|This bag has had cashew water in it. The debris bin falls right out.
sack.in|你爬進袋子裡。空氣大約夠一小時（遊戲裡五分鐘）。再蹲著使用就出去。|You climb into the sack. There is about an hour of air (five minutes of play). Sneak + use to climb out.
sack.air|裡面的空氣快用完了！|The air is running out!
sack.out|你吸不到空氣，跌了出來。|You run out of air and tumble out.
flute.arrive|你吹出一個音。天空很藍。你回到了小時候的那片草地。|You play one note. The sky is blue. You are back in the meadow of your childhood.
flute.gone|草地突然不見了。你手裡只剩一支笛子。|The meadow is suddenly gone. All you have is a flute.
flute.long|你只想再回去。這裡的一切都不是真的。|You only want to go back. Nothing here is real.
grave.look|一塊長滿青苔、沒有標記的墓碑。前任監督者 Kat 葬在這裡。|A mossy, unmarked gravestone. Former overseer Kat is buried here.
fiber.message.0|半透明的光纖裡傳來別層的聲音：「——補給隊已經離開 Level 4——」|Through the clear fibre, a voice from another level: "--supply team has left Level 4--"
fiber.message.1|半透明的光纖裡傳來別層的聲音：「你那邊有光嗎？」|Through the clear fibre, a voice from another level: "Do you have light over there?"
fiber.message.2|半透明的光纖裡傳來別層的聲音：「不要相信 Level 5 的電梯。」|Through the clear fibre, a voice from another level: "Do not trust the lifts on Level 5."
fiber.message.3|半透明的光纖裡傳來別層的聲音：「生日快樂。你聽得到嗎？」|Through the clear fibre, a voice from another level: "Happy birthday. Can you hear me?"
fiber.message.4|半透明的光纖裡只有海的聲音。|There is only the sound of the sea in the clear fibre.
fiber.message.5|半透明的光纖裡傳來你自己的聲音：「掛掉。」|Through the clear fibre, your own voice: "Hang up."
fiber.blue|藍色光纖洩出致命的輻射！|The blue fibre leaks lethal radiation!
fiber.suck|曲空間光纖把你吸了進去。|The curved-space fibre swallows you.
player.voice.0|「記得吃飯。」是你母親的聲音。|"Remember to eat." It is your mother's voice.
player.voice.1|「你到家了跟我說一聲。」|"Text me when you get home."
player.voice.2|「我們等你。慢慢來。」|"We are waiting for you. Take your time."
player.voice.3|有人在哼一首你小時候聽過的歌。|Someone hums a song from when you were small.
player.voice.4|「喂，是我。沒什麼事，只是想聽聽你的聲音。」|"Hey, it's me. Nothing much. I just wanted to hear your voice."
player.child.0|是一個小孩的聲音。你不認識他。「你為什麼沒有來？」停手。|It is a child. You do not know them. "Why did you not come?" Stop winding it.
player.child.1|是一個小孩的聲音。他在數數。數到你的歲數就停了。停手。|It is a child, counting. They stop at your age. Stop winding it.
player.child.2|是一個小孩的笑聲，從機器外面傳來。停手。|It is a child laughing, and it is not coming from the machine. Stop winding it.
clothes.stick|仿衣的內層黏住了你的皮膚。|The lining has stuck to your skin.
clothes.tear|仿衣連著你的皮膚一起被撕了下來。|The clothing comes off, and your skin comes with it.
pdc.dead|P.D.C. 沒電了。插到插座上充電。|The P.D.C. is flat. Charge it at an outlet.
pdc.nowifi|沒有訊號。|No signal.
os.need_pc|副手拿著 P.D.C. 來安裝。|Hold the P.D.C. in your off hand to install.
os.already|這台已經裝好 Back OS™ 了。|Back OS™ is already installed.
os.installed|Back OS™ 安裝完成。歡迎使用 BackNET。|Back OS™ installed. Welcome to BackNET.
os.entities|BackNET：這一層的實體紀錄：%s|BackNET: entities recorded on this level: %s
os.chat.0|BackDoor｜almond_andy：有人在 Level 11 嗎？我有多的電池|BackDoor | almond_andy: anyone on Level 11? got spare batteries
os.chat.1|BackDoor｜user4471：不要去 5 樓。拜託。|BackDoor | user4471: do not go to the 5th floor. please.
os.chat.2|BackDoor｜M.E.G._bot：提醒您，杏仁水請勿飲用未裝滿者。|BackDoor | M.E.G._bot: Reminder: do not drink almond water that is not full.
os.chat.3|BackDoor｜kittykat：這邊有人記得陽光的味道嗎|BackDoor | kittykat: does anyone here remember what sunlight smells like
os.chat.4|BackDoor｜（已刪除的使用者）：我找到出口了|BackDoor | (deleted user): i found the exit
os.chat.5|BackDoor｜hound_dad：獵犬吃了星形糖居然會搖尾巴|BackDoor | hound_dad: hounds wag their tails if you give them star candy
apotheosis.look|懷錶的背面在倒數：%s 分 %s 秒。你感到末日將至。|The back of the watch counts down: %s min %s s. You feel the end coming.
apotheosis.near|懷錶的滴答聲越來越大。|The ticking grows louder.
apotheosis.zero|歸零。你記得的事情，跟剛才不一樣了。|Zero. What you remember is not what you remembered a moment ago.
blanche.sign|你的手指由左到右劃過簽名。|You run a finger across the signature, left to right.
blanche.gift|「旅途愉快。」Blanche 送給你：%s|"Safe travels." Blanche gives you: %s
blanche.later|Blanche 對你微笑：「明天再來，好嗎？」|Blanche smiles. "Come back tomorrow, won't you?"
perfume|星光的味道。所有人都安靜了下來。|It smells of starlight. Everyone grows calm.
doll|小 Blanche 看著你。你好像沒那麼怕了。|Little Blanche looks at you. You feel a bit less afraid.
blanket|毯子很暖。|The blanket is warm.
bento|便當還是溫的。裡面有一張紙條：「要好好吃飯。」|The bento is still warm. There is a note inside: "Eat properly."
everything.idle|萬物機器等著你放東西進去。|The Everything Machine waits for an object.
everything.refuse|機器把它吐了回來。它不知道這跟什麼相近。|The machine spits it back. It knows nothing like this.
everything.done|機器震了一下，吐出：%s|The machine shudders and produces: %s
everything.tired|機器停了下來。它要休眠一週。|The machine winds down. It will sleep for a week.
everything.sleep|機器在休眠。|The machine is asleep.
usb.cut|外殼割傷了你的手。要戴手套。|The casing cuts your hand. You need gloves.
usb.need_pc|副手拿著 P.D.C. 才能插進去。|Hold a P.D.C. in your off hand to plug it in.
usb.early|螢幕上只有三個字：「別來了」|There are only two words on the screen: "stop coming"
usb.bye|隨身碟裡什麼都沒有了。|There is nothing on the drive any more.
usb.true|你想起那首詩的最後一句。|You remember the last line of the poem.
usb.poem.0.0|「燈還亮著的時候 / 你數過自己的影子」|"While the lights were on / you counted your shadows"
usb.poem.0.1|「一個、兩個、三個」|"One, two, three"
usb.poem.0.2|「然後它們全都轉過頭來看你」|"And then they all turned to look at you"
usb.poem.1.0|「地板是一張很薄的紙」|"The floor is a very thin sheet of paper"
usb.poem.1.1|「你在上面走了那麼久」|"You have walked on it for so long"
usb.poem.1.2|「終於踩破了」|"And at last you step through"
usb.poem.2.0|「有人在門外放下兩個瓶子」|"Someone sets two bottles down outside"
usb.poem.2.1|「你不認識那隻手」|"You do not know the hand"
usb.poem.2.2|「但是你渴了」|"But you are thirsty"
usb.poem.3.0|「空洞的人用聲音填滿自己」|"Hollow people fill themselves with sound"
usb.poem.3.1|「空洞的地方也是」|"So do hollow places"
usb.poem.3.2|「它在你胸口開了一扇窗」|"It opens a window in your chest"

hermes.range|範圍：前後 %s 層|Range: %s levels either way
hermes.jump|大腦想像了一下。Level %s → Level %s。大腦還能用大約 %s 次。|The brain imagines it. Level %s → Level %s. The brain is good for about %3$s more jumps.
hermes.decay|Level %s → Level %s。缸裡的大腦變成灰色，還能用 %s 次。準備一顆新的。|Level %s → Level %s. The brain in the vat has gone grey: %s jumps left. Have a fresh one ready.
hermes.dead|大腦已經完全退化。副手拿一顆新的大腦來更換。|The brain is spent. Hold a fresh brain in your off hand to replace it.
hermes.fresh|這顆大腦還很新鮮。|This brain is still fresh.
hermes.swapped|新的大腦沉進記憶汁液裡，抽動了一下。|The new brain sinks into the memory juice and twitches.
hermes.heavy|你帶的東西超過一百五十公斤。有些東西沒有跟過來。|You were carrying more than 150 kilograms. Some of it did not make the trip.
hermes.lost|大腦想像不出這裡是第幾層。|The brain cannot work out which level this is.
super.dose|超級杏仁水：連續第 %s 天。要每天喝，不能中斷。|Super almond water: day %s in a row. Drink it daily, without a break.
super.done|連續第 %s 天。你的傷都好了，碰到你的東西會被灼傷。|Day %s in a row. Your wounds are gone, and things that touch you burn.
super.today|今天已經喝過了。|You have already had today's.
jade.look.0|福友玉是暗的。附近沒有實體。|The jade is dark. No entities nearby.
jade.look.1|福友玉泛著暗綠色的光。|The jade glows a dull green.
jade.look.2|福友玉亮了起來。附近有危險。|The jade brightens. There is danger nearby.
jade.look.3|福友玉亮得刺眼。非常危險。|The jade is dazzling. Great danger.
jade.look.4|福友玉幾乎是白色的。快跑。|The jade is almost white. Run.
serum.froze|血清結了一層霜。現在用是安全的。|Frost forms on the serum. It is safe to use now.
serum.warm|毒解了。但血清沒有冷凍過，牆開始呼吸。|The poison is gone. But the serum was never frozen, and the walls begin to breathe.
serum.cold|冰涼的血清流過全身。所有的毒都解了。|The cold serum runs through you. Every toxin is gone.
heluum.no_faith|燈點不起來。你得相信它會亮。|The lamp will not light. You have to believe it will.
heluum.out|你不再相信了。燈熄了。|You stop believing. The lamp goes out.
seer.calm|知茶讓你平靜下來。你看見了接下來的幾步。|The tea calms you. You can see the next few steps.
seer.much|超過兩撮了。你看見了太多。|That was more than two pinches. You see too much.
memory.forget|除了怎麼走路和說話，你什麼都不記得了。|You remember nothing but how to walk and talk.
memory.addict|別人的記憶比你自己的更真實。你想要更多。|Other people's memories feel more real than yours. You want more.
dice.0|「我想發財。」你的口袋裝滿了金子。重得走不動。|"I want to be rich." Your pockets fill with gold. You can hardly move.
dice.1|「我想好起來。」你好了。你也好餓。|"I want to be well." You are. You are also starving.
dice.2|「我想吃好吃的。」一塊皇家口糧。你再也吃不下別的了。|"I want something good to eat." A royal ration. You will never enjoy anything else.
dice.3|「我不想再看到怪物。」你看不到了。什麼都看不到。|"I never want to see another monster." You do not. You do not see anything.
dice.4|「我想離開這裡。」你離開了。|"I want to leave this place." You leave it.
dice.5|「我想跑得比它們快。」你停不下來。|"I want to outrun them." You cannot stop.
dice.6|「我想要一個朋友。」它沒有臉。|"I want a friend." It has no face.
dice.7|骰子一直轉。它沒有停。離它遠一點。|The die keeps spinning. It is not stopping. Get away from it.
dice.9|「我想不要再害怕。」你不怕了。你也只剩一口氣。|"I want to stop being afraid." You are not afraid. You are barely alive.
slots.need|拉霸機：投一瓶杏仁水。|Slot machine: insert one almond water.
slots.dice|三個 6。掉出一顆骨白色的骰子。|Three sixes. A bone-white die drops out.
slots.jar|贏了！一只記憶罐。|A win! A memory jar.
slots.small|贏了兩瓶杏仁水。|You win two almond waters.
slots.lose|沒中。|Nothing.
wifi.sign|窗上的告示：無線網路「%s」　密碼：%s|A sign in the window: Wi-Fi "%s"   Password: %s
loose.bolted|它被螺絲牢牢拴在牆上。需要鎬子或斧頭這類工具才能撬下來。|It is bolted to the wall. You need a tool, like a pickaxe or an axe, to pry it off.
shop.foreign.0|攤販說了一串你聽不懂的話，攤開雙手。|The trader says something you cannot understand and spreads their hands.
shop.foreign.1|攤販指指自己的嘴唇，又指指你的嘴唇。|The trader points to their lips, and then to yours.
shop.foreign.2|你們互相比手畫腳了一陣子。沒有用。|You gesture at each other for a while. It does not help.
dice.still|骰子停在空白的那一面。什麼都沒有發生。|The die lands on the blank face. Nothing happens.
meg.daily|M.E.G.：「今天的份。」超級杏仁水一瓶、紅白光兩支。明天再來。|M.E.G.: "Your ration for today." One super almond water and two Red-White Lights. Come back tomorrow.
meg.lamp|「還有這個。它會自己走路，跟著你。」你領到一盞小檯燈。|"And this. It walks. It will follow you." You are given a Little Desk Lamp.
employee.gift|後室裝修公司員工把腰帶上的現實清新劑，和一台 P.D.C. 遞給你。不用錢。|The Remodeling Co. employee hands you the reality freshener from their belt, and a P.D.C. No charge.
employee.done|員工朝你點點頭，繼續量牆壁的尺寸。|The employee nods and goes back to measuring the wall.
vacuum|移動式真空吸塵器|Mobile Vacuum Cleaner
vacuum.spit|吸塵器朝你噴出一團垃圾！|The vacuum spits a load of rubbish at you!
"""

BOOK = [  # 終極食譜（Object 56）
 ("《終極食譜》\n\n給每一個在後室裡\n還想好好吃飯的人。\n\n（所有料理都能在工作台上製作）", "THE ULTIMATE COOKBOOK\n\nFor everyone in the Backrooms who still wants a proper meal.\n\n(Every dish can be made on a crafting table.)"),
 ("皇家口糧奶昔\n\n・皇家口糧 1 塊\n・原味幸運豆奶 1 瓶\n・糖\n\n把口糧掰碎，和豆奶一起打勻。喝一杯能飽很久，而且比直接吃口糧不容易上癮。", "ROYAL SHAKE\n\n- 1 royal ration\n- 1 Lucky O' Milk\n- sugar\n\nCrumble the ration and blend. One glass keeps you full for a long time, and is less addictive than the ration itself."),
 ("火鹽雞尾酒\n\n・火鹽 1 小撮\n・杏仁水 1 瓶\n・甜莓\n\n火鹽溶解時會冒煙，等它停下來再喝。喝完暫時不怕火，但是會醉。", "FIRE SALT COCKTAIL\n\n- a pinch of fire salt\n- 1 almond water\n- sweet berries\n\nWait for the smoke to stop. For a while fire will not bother you. You will be drunk."),
 ("記憶汁\n\n・記憶蠕蟲 4 條\n・杏仁水 1 瓶\n・布（過濾用）\n\n一定要煮！用火鹽或營火。沒煮過的會讓你忘掉一切。一到兩週最多喝一次。", "MEMORY JUICE\n\n- 4 memory worms\n- 1 almond water\n- cloth, to strain\n\nALWAYS boil it, with fire salt or on a campfire. Raw, it makes you forget everything. Once every week or two at most."),
 ("幸運豆奶冰淇淋\n\n・幸運豆奶 1 瓶\n・糖\n・雪球\n\n黃色的不要用：你分不出香蕉和運氣款，冰的運氣款會帶來厄運。", "LUCKY MILK ICE CREAM\n\n- 1 Lucky O' Milk\n- sugar\n- a snowball\n\nDo not use yellow ones: banana and luck look the same, and cold luck milk is unlucky."),
 ("炸蜘蛛\n\n・蜘蛛眼\n・火油或煤炭\n\n去掉毒腺，炸到酥脆。像洋芋片。", "FRIED SPIDER\n\n- spider eye\n- fire oil or coal\n\nRemove the venom gland and fry until crisp. Tastes like crisps."),
 ("星形糖汁\n\n・星形糖 5 顆\n・杏仁水 1 瓶\n\n小火煮到糖全部化開。治輕傷，讓人安定。", "STAR SYRUP\n\n- 5 star candies\n- 1 almond water\n\nSimmer until dissolved. Heals small wounds and settles the nerves."),
 ("安全須知\n\n・沒裝滿的杏仁水不要喝\n・聞起來像杏仁水、但不是杏仁味的，是腰果水，會死\n・不要吃 Level 0 地毯裡的任何東西\n\n祝用餐愉快。", "SAFETY\n\n- Never drink almond water that is not full\n- If it looks like almond water but does not smell of almonds, it is cashew water. It will kill you\n- Do not eat anything out of the Level 0 carpet\n\nEnjoy your meal."),
]


def table():
    out = {}
    for line in TEXT.strip().split("\n"):
        if not line.strip():
            continue
        k, tw, en = line.split("|", 2) if not line.startswith("os.chat") else _os(line)
        assert k not in out, k
        out[k] = (en, tw)
    return out


def _os(line):   # 這幾行的內容自己帶 |
    k, rest = line.split("|", 1)
    i = rest.index("|BackDoor | ")
    return k, rest[:i], rest[i + 1:]
