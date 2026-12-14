-- ============================================================
-- 游戏资讯与玩家社区平台 - 初始化样例数据
-- 所有用户初始密码均为 123456（BCrypt）
-- 使用 INSERT IGNORE，重复启动不会产生重复数据
-- ============================================================

INSERT IGNORE INTO sys_user (id, username, password, nickname, avatar, email, phone, bio, gender, role, status, last_login_time, create_time, update_time, deleted) VALUES
(1, 'admin', '$2b$10$GCDgdLPz9fvp1wOTpy2j6eglvM.jbJEZUUYtqYwaRW6xdKDEr/KwK', '星游管理员', '', 'admin@gamehub.local', '', '负责平台内容运营与社区治理。', 0, 'ADMIN', 1, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 90 DAY), NOW(), 0),
(2, 'player_lin', '$2b$10$GCDgdLPz9fvp1wOTpy2j6eglvM.jbJEZUUYtqYwaRW6xdKDEr/KwK', '林小北', '', 'lin@gamehub.local', '', '动作游戏爱好者，喜欢研究 Boss 机制。', 1, 'USER', 1, DATE_SUB(NOW(), INTERVAL 5 HOUR), DATE_SUB(NOW(), INTERVAL 32 DAY), NOW(), 0),
(3, 'nightowl', '$2b$10$GCDgdLPz9fvp1wOTpy2j6eglvM.jbJEZUUYtqYwaRW6xdKDEr/KwK', '夜行猫', '', 'nightowl@gamehub.local', '', '只在深夜上线，主玩 RPG 与独立游戏。', 2, 'USER', 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 26 DAY), NOW(), 0),
(4, 'swordmaster', '$2b$10$GCDgdLPz9fvp1wOTpy2j6eglvM.jbJEZUUYtqYwaRW6xdKDEr/KwK', '剑舞长风', '', 'sword@gamehub.local', '', '魂系与动作游戏老玩家，偶尔写攻略。', 1, 'USER', 1, DATE_SUB(NOW(), INTERVAL 8 HOUR), DATE_SUB(NOW(), INTERVAL 21 DAY), NOW(), 0),
(5, 'pixelcat', '$2b$10$GCDgdLPz9fvp1wOTpy2j6eglvM.jbJEZUUYtqYwaRW6xdKDEr/KwK', '像素猫', '', 'pixel@gamehub.local', '', '像素风、模拟经营和种田游戏重度玩家。', 2, 'USER', 1, DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_SUB(NOW(), INTERVAL 14 DAY), NOW(), 0),
(6, 'raider', '$2b$10$GCDgdLPz9fvp1wOTpy2j6eglvM.jbJEZUUYtqYwaRW6xdKDEr/KwK', '团本指挥官', '', 'raider@gamehub.local', '', '喜欢团队副本与战术配合，欢迎交流。', 1, 'USER', 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY), NOW(), 0),
(7, 'solo', '$2b$10$GCDgdLPz9fvp1wOTpy2j6eglvM.jbJEZUUYtqYwaRW6xdKDEr/KwK', '独行旅人', '', 'solo@gamehub.local', '', '单机剧情党，喜欢在开放世界里闲逛。', 0, 'USER', 1, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 4 DAY), NOW(), 0),
(8, 'critic', '$2b$10$GCDgdLPz9fvp1wOTpy2j6eglvM.jbJEZUUYtqYwaRW6xdKDEr/KwK', '评测老张', '', 'critic@gamehub.local', '', '游戏媒体从业者，关注设计逻辑与行业趋势。', 1, 'USER', 1, DATE_SUB(NOW(), INTERVAL 6 HOUR), DATE_SUB(NOW(), INTERVAL 45 DAY), NOW(), 0),
(9, 'newbie', '$2b$10$GCDgdLPz9fvp1wOTpy2j6eglvM.jbJEZUUYtqYwaRW6xdKDEr/KwK', '新来的玩家', '', 'newbie@gamehub.local', '', '刚注册的新玩家，请多关照。', 0, 'USER', 1, DATE_SUB(NOW(), INTERVAL 20 MINUTE), DATE_SUB(NOW(), INTERVAL 1 HOUR), NOW(), 0);

INSERT IGNORE INTO game_category (id, name, icon, sort, status, create_time, update_time, deleted) VALUES
(1, '角色扮演', 'RPG', 1, 1, NOW(), NOW(), 0),
(2, '动作冒险', 'ACT', 2, 1, NOW(), NOW(), 0),
(3, '射击竞技', 'FPS', 3, 1, NOW(), NOW(), 0),
(4, '策略模拟', 'SLG', 4, 1, NOW(), NOW(), 0),
(5, '开放世界', 'OW', 5, 1, NOW(), NOW(), 0),
(6, '独立游戏', 'IND', 6, 1, NOW(), NOW(), 0),
(7, '体育竞速', 'SPT', 7, 1, NOW(), NOW(), 0),
(8, '恐怖解谜', 'HOR', 8, 1, NOW(), NOW(), 0),
(9, '竞技对战', 'MOBA', 9, 1, NOW(), NOW(), 0);

INSERT IGNORE INTO game_info (id, name, category_id, cover, banner, developer, publisher, platform, release_date, description, rating_avg, rating_count, view_count, favorite_count, status, create_time, update_time, deleted) VALUES
(1, '艾尔登法环', 1, '/images/games/game-01.jpg', '', 'FromSoftware', '万代南梦宫', 'PC / PS5 / Xbox Series', '2022-02-25', '由宫崎英高与乔治·R·R·马丁共同参与世界观的开放世界动作角色扮演游戏。玩家将在交界地探索碎片化叙事，挑战风格各异的半神与遗迹守护者。', 9.3, 3, 18600, 3200, 1, DATE_SUB(NOW(), INTERVAL 60 DAY), NOW(), 0),
(2, '黑神话：悟空', 2, '/images/games/game-02.jpg', '', '游戏科学', '游戏科学', 'PC / PS5', '2024-08-20', '以中国神话为背景的动作角色扮演游戏。玩家扮演天命人，在取经之后的西游世界中探索，使用棍法与法术挑战各路妖王。', 9.3, 3, 25600, 4100, 1, DATE_SUB(NOW(), INTERVAL 58 DAY), NOW(), 0),
(3, '赛博朋克 2077', 1, '/images/games/game-03.jpg', '', 'CD Projekt Red', 'CD Projekt', 'PC / PS5 / Xbox Series', '2020-12-10', '开放世界角色扮演游戏，故事发生在夜之城。玩家扮演雇佣兵 V，通过义体、武器与对话选择塑造自己的道路。', 8.7, 3, 14200, 2100, 1, DATE_SUB(NOW(), INTERVAL 55 DAY), NOW(), 0),
(4, '博德之门 3', 1, '/images/games/game-04.jpg', '', 'Larian Studios', 'Larian Studios', 'PC / PS5 / Xbox Series', '2023-08-03', '基于龙与地下城规则的回合制角色扮演游戏。高自由度的对话、战斗与队友关系让每一次冒险都不同。', 9.0, 4, 12800, 1900, 1, DATE_SUB(NOW(), INTERVAL 52 DAY), NOW(), 0),
(5, '塞尔达传说：王国之泪', 5, '/images/games/game-05.jpg', '', '任天堂', '任天堂', 'Nintendo Switch', '2023-05-12', '开放世界冒险游戏。林克在海拉鲁大陆与天空岛之间探索，利用究极手与左纳乌装置创造属于自己的解法。', 9.5, 2, 21400, 3500, 1, DATE_SUB(NOW(), INTERVAL 50 DAY), NOW(), 0),
(6, '空洞骑士：丝之歌', 6, '/images/games/game-06.jpg', '', 'Team Cherry', 'Team Cherry', 'PC / Switch / PS5', '2025-09-04', '横版动作冒险游戏。玩家扮演大黄蜂，在陌生王国中探索，以高速战斗与平台跳跃穿越层层关卡。', 8.0, 3, 9600, 1200, 1, DATE_SUB(NOW(), INTERVAL 48 DAY), NOW(), 0),
(7, '无畏契约', 3, '/images/games/game-07.jpg', '', 'Riot Games', '腾讯游戏', 'PC', '2023-07-12', '5V5 英雄战术射击游戏。玩家选择不同特工，在攻防回合中依靠枪法、技能与团队配合争夺胜利。', 9.0, 2, 17300, 2600, 1, DATE_SUB(NOW(), INTERVAL 45 DAY), NOW(), 0),
(8, '英雄联盟', 9, '/images/games/game-08.jpg', '', 'Riot Games', '腾讯游戏', 'PC', '2011-09-22', '经典 MOBA 竞技游戏。百余名英雄、分路运营与团队团战构成了持续更新的竞技生态。', 8.3, 3, 23100, 3900, 1, DATE_SUB(NOW(), INTERVAL 42 DAY), NOW(), 0),
(9, '文明 6', 4, '/images/games/game-09.jpg', '', 'Firaxis Games', '2K Games', 'PC / Switch', '2016-10-21', '回合制策略游戏。从远古时代发展到未来，通过科技、文化、外交或征服赢得胜利。', 9.5, 2, 7800, 900, 1, DATE_SUB(NOW(), INTERVAL 40 DAY), NOW(), 0),
(10, 'EA SPORTS FC 25', 7, '/images/games/game-10.jpg', '', 'EA Sports', 'EA', 'PC / PS5 / Xbox Series', '2024-09-27', '足球体育游戏。新增战术预设与五人制玩法，强调攻防转换与球员跑位。', 7.7, 3, 6200, 700, 1, DATE_SUB(NOW(), INTERVAL 38 DAY), NOW(), 0),
(11, '生化危机 4 重制版', 8, '/images/games/game-11.jpg', '', 'Capcom', 'Capcom', 'PC / PS5 / Xbox Series', '2023-03-24', '生存恐怖游戏重制作品。里昂前往欧洲乡村营救总统女儿，在资源紧张与压迫感中突围。', 8.5, 2, 8800, 1100, 1, DATE_SUB(NOW(), INTERVAL 35 DAY), NOW(), 0),
(12, '星露谷物语', 6, '/images/games/game-12.jpg', '', 'ConcernedApe', 'ConcernedApe', 'PC / Switch / 手机', '2016-02-26', '农场模拟经营游戏。种植、钓鱼、采矿、社交与节日活动构成了慢节奏的乡村生活。', 8.7, 3, 6900, 1500, 1, DATE_SUB(NOW(), INTERVAL 32 DAY), NOW(), 0);

INSERT IGNORE INTO news_category (id, name, sort, status, create_time, update_time, deleted) VALUES
(1, '新游速递', 1, 1, NOW(), NOW(), 0),
(2, '行业动态', 2, 1, NOW(), NOW(), 0),
(3, '版本更新', 3, 1, NOW(), NOW(), 0),
(4, '电竞赛事', 4, 1, NOW(), NOW(), 0),
(5, '硬件周边', 5, 1, NOW(), NOW(), 0);

INSERT IGNORE INTO news_info (id, title, cover, summary, content, category_id, game_id, author_id, view_count, like_count, favorite_count, comment_count, is_top, status, publish_time, create_time, update_time, deleted) VALUES
(1, '《艾尔登法环》DLC“黄金树幽影”年度回顾：仍有秘密未被发现', '/images/news/news-01.jpg', '发售一年后，玩家仍在幽影地发现新的隐藏路径与剧情碎片，FromSoftware 的设计密度再次引发讨论。', '从幽影地的垂直地图到碎片化的叙事线索，《艾尔登法环》DLC 在过去一年里持续被玩家反复研究。社区近期又发现了一条此前未被记录的隐藏通路，让地图设计还能藏多少东西成为热议话题。\n\n多位通关玩家表示，DLC 的难度曲线在初次体验时偏陡，但熟悉碎片加成与武器搭配后，战斗节奏会明显改善。对于准备回坑的玩家，建议先补齐幽影树碎片，再挑战主要 Boss。\n\n从数据上看，DLC 的讨论热度并未随时间快速衰减，这在单机扩展内容中并不多见。', 1, 1, 8, 5200, 320, 180, 4, 1, 1, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), NOW(), 0),
(2, '《黑神话：悟空》全球销量再创新高，国产 3A 进入新阶段', '/images/news/news-02.jpg', '游戏科学公布最新数据，作品在海外市场的占比持续提升，带动国产单机讨论升温。', '官方在最新沟通中确认，《黑神话：悟空》的全球销量继续攀升，海外玩家占比相比发售初期有明显提升。多家海外媒体将其列入年度动作游戏讨论名单，认为其 Boss 设计与美术表达具有鲜明辨识度。\n\n业内分析认为，作品的成功不仅来自题材，也得益于完整的关卡节奏与持续更新。对国内团队而言，如何在保持文化表达的同时做好全球化发行，仍是下一阶段的关键课题。', 2, 2, 8, 7800, 410, 260, 3, 1, 1, DATE_SUB(NOW(), INTERVAL 5 HOUR), DATE_SUB(NOW(), INTERVAL 5 HOUR), NOW(), 0),
(3, '《赛博朋克 2077》2.2 版本更新上线，新增自定义载具与拍照模式', '/images/news/news-03.jpg', '本次更新强化了载具改装、照片模式与部分任务链的演出表现，夜之城又热闹了起来。', '2.2 版本为载具系统加入了更多外观与性能选项，玩家可以在车库中调整涂装、轮毂与内饰。照片模式也新增了镜头滤镜与景深控制，方便记录夜之城的霓虹夜景。\n\n除外观内容外，更新还修复了部分任务中的对话触发问题，并调整了若干武器词条。官方表示后续仍会围绕玩家反馈持续优化。', 3, 3, 8, 3400, 180, 95, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0),
(4, '《博德之门 3》第 8 号补丁跨平台联机测试开启', '/images/news/news-04.jpg', '跨平台联机与照片模式进入公开测试，主机与 PC 玩家终于可以一起跑团。', '拉瑞安宣布第 8 号补丁进入公开测试阶段，重点验证跨平台联机稳定性。参与测试的玩家可以体验跨平台组队、共享存档提示以及新的照片模式。\n\n开发团队提醒，测试版本可能存在任务进度异常与模组兼容问题，建议在独立存档中体验。正式版本的上线时间将在测试结束后公布。', 3, 4, 8, 2900, 160, 88, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 27 HOUR), DATE_SUB(NOW(), INTERVAL 27 HOUR), NOW(), 0),
(5, '任天堂公布《塞尔达传说》系列新作开发进展', '/images/news/news-05.jpg', '官方确认新作仍在开发中，并强调会在合适的时机公开更多信息。', '在最新一期开发者访谈中，任天堂确认《塞尔达传说》系列新作正在推进，但目前不便透露具体平台与发售时间。团队表示会把玩家对开放世界解法的反馈纳入设计考量。\n\n访谈同时回顾了《王国之泪》中究极手与左纳乌装置的设计过程，强调让玩家自己找到答案比给出标准解法更重要。', 1, 5, 8, 4600, 240, 130, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), NOW(), 0),
(6, '《空洞骑士：丝之歌》公布最新实机演示，发售窗口确认', '/images/news/news-06.jpg', '演示展示了大黄蜂的新移动能力与多个区域，团队确认将按计划推进。', '最新实机演示中，大黄蜂展示了空中冲刺、丝线钩爪与新的工具系统。关卡设计依旧强调节奏与探索，部分区域需要连续精准操作才能通过。\n\nTeam Cherry 表示，游戏内容已经进入最后的打磨阶段，会在确保质量的前提下公布更准确的发售日期。', 1, 6, 8, 3800, 210, 120, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 52 HOUR), DATE_SUB(NOW(), INTERVAL 52 HOUR), NOW(), 0),
(7, '无畏契约冠军巡回赛 2026 赛程公布，中国战队整装待发', '/images/news/news-07.jpg', '新赛季将增加更多线下站点，中国赛区队伍将通过资格赛争夺全球赛事名额。', '官方公布了 2026 赛季冠军巡回赛的赛程安排，新增多个线下站点，并调整了积分赛制。中国赛区队伍将通过区域资格赛争夺全球赛事名额，赛程密度较上赛季有所提升。\n\n多家俱乐部已经开始新阵容磨合。分析人士认为，版本更迭后的地图池与特工组合将直接影响前期成绩。', 4, 7, 8, 3100, 170, 90, 2, 0, 1, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), NOW(), 0),
(8, '英雄联盟全球总决赛观赛指南：赛制、时间与看点', '/images/news/news-08.jpg', '从入围赛到决赛，一份面向新观众的观赛指南，附关键对位与版本看点。', '本届全球总决赛继续采用多阶段赛制，入围赛、瑞士轮与淘汰赛依次进行。对新观众而言，可以先关注版本强势英雄与各赛区风格差异，再逐步理解运营节奏。\n\n淘汰赛阶段的对位往往决定比赛走向，尤其是上中野的联动与下路资源交换。建议搭配官方数据面板观看，更容易理解团队决策。', 4, 8, 8, 6200, 350, 200, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 77 HOUR), DATE_SUB(NOW(), INTERVAL 77 HOUR), NOW(), 0),
(9, '文明 6 全新平衡性补丁：科技树与外交系统调整', '/images/news/news-09.jpg', '补丁对科技树前置、外交好感与部分文明特性进行了调整，长期局节奏发生变化。', '本次补丁重新整理了部分科技树前置关系，并调整了外交好感衰减速度。开发者希望玩家在中期决策时有更多取舍，而不是机械地追求单一路线。\n\n部分文明特性也得到微调，海上贸易与城邦收买的收益更加平滑。社区反馈认为，这些改动会让长期局的节奏更稳定。', 3, 9, 8, 2100, 120, 60, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), NOW(), 0),
(10, 'EA SPORTS FC 25 冬季更新：球员数据与玩法优化', '/images/news/news-10.jpg', '冬季更新调整了球员能力值、防守判定与战术预设，线上对局体验有所变化。', '冬季更新根据近期赛事表现调整了部分球员能力值，并优化了防守时的自动站位判定。战术预设新增了更多转换选项，方便玩家快速切换攻防思路。\n\n开发团队表示会继续关注线上反馈，尤其是高位逼抢与边路传中的平衡性。', 3, 10, 8, 1800, 90, 45, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 102 HOUR), DATE_SUB(NOW(), INTERVAL 102 HOUR), NOW(), 0),
(11, '《生化危机 4 重制版》VR 模式评测：恐怖感全面升级', '/images/news/news-11.jpg', 'VR 模式让视角与操作更沉浸，资源管理与敌人压迫感被进一步放大。', 'VR 模式最大的变化在于视角：玩家需要真实地转头观察环境，装填与瞄准也更有操作感。敌人逼近时的压迫感明显强于普通模式，尤其是在狭窄走廊中。\n\n不过长时间游玩可能带来眩晕，建议从舒适设置开始，逐步适应移动方式。整体而言，这是重制版一次值得体验的延伸。', 1, 11, 8, 2400, 140, 70, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), NOW(), 0),
(12, '星露谷物语 1.7 更新预告：新农场地图与多人合作改进', '/images/news/news-12.jpg', '新版本将加入农场布局与多人合作优化，作者表示仍在打磨细节。', '作者在社交平台透露，1.7 更新将加入新的农场地图与更多装饰选项，同时改善多人合作时的同步体验。玩家关心的节日活动与 NPC 对话也有新增内容。\n\n更新时间尚未确定，作者强调会在内容完整、稳定后再发布，避免仓促上线。', 3, 12, 8, 3300, 190, 110, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 124 HOUR), DATE_SUB(NOW(), INTERVAL 124 HOUR), NOW(), 0),
(13, '2026 年游戏行业趋势：独立游戏与跨平台发行', '/images/news/news-09.jpg', '从发行策略到玩家结构，独立游戏正在成为跨平台生态中更活跃的一部分。', '越来越多独立团队选择在发售首日覆盖 PC 与主机平台，以降低玩家进入门槛。发行平台的分成与曝光机制也在变化，小体量作品更依赖社区口碑与长尾销售。\n\n与此同时，玩家对短时长、强体验作品的接受度提高。业内人士认为，这为中小团队提供了更灵活的产品策略。', 2, NULL, 8, 2800, 150, 85, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY), NOW(), 0),
(14, '国内游戏版号审批最新信息汇总', '/images/news/news-04.jpg', '近期审批信息显示，多款客户端与移动游戏获批，题材分布更加多元。', '近期公布的审批信息中，客户端游戏与移动游戏均有产品获批，题材覆盖角色扮演、模拟经营与休闲益智。部分中小团队作品出现在名单中，显示审批节奏保持稳定。\n\n需要说明的是，获批并不等于立即上线，产品仍需完成版号信息核对、运营准备与上线测试。', 2, NULL, 8, 2600, 130, 70, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 151 HOUR), DATE_SUB(NOW(), INTERVAL 151 HOUR), NOW(), 0),
(15, '次世代主机性能对比：谁更适合 4K 游戏', '/images/news/news-07.jpg', '从 GPU、加载速度到实际游戏表现，横向比较当前主流主机的 4K 体验。', '在 4K 输出下，不同主机的性能模式与画质模式取舍差异明显。部分作品通过动态分辨率维持帧率，另一些则优先保证画面细节。\n\n实际体验还受电视面板、HDMI 版本与游戏优化影响。选购时应结合常玩游戏类型，而不是只看纸面参数。', 5, NULL, 8, 1900, 100, 55, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY), NOW(), 0),
(16, '电竞显示器选购指南：高刷与响应时间怎么选', '/images/news/news-08.jpg', '刷新率、响应时间与面板类型如何影响体验，一文说清选购优先级。', '高刷新率对射击与竞速游戏的提升最直接，但面板响应时间与过驱调校同样重要。部分显示器标称参数很高，实际拖影却明显，需要参考实测数据。\n\n此外，分辨率与显卡性能要匹配。对于中端显卡，2K 高刷往往是更均衡的选择。', 5, NULL, 8, 1700, 88, 42, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 173 HOUR), DATE_SUB(NOW(), INTERVAL 173 HOUR), NOW(), 0),
(17, '游戏本散热实测：夏季高负载运行温度控制', '/images/news/news-03.jpg', '多款游戏本在高负载下的温度与噪音表现，供选购参考。', '本次测试覆盖多款主流游戏本，记录长时间高负载下的 CPU、GPU 温度与噪音。部分机型在性能模式下温度较高，但帧率稳定；另一些则通过更保守的功耗策略换取安静体验。\n\n选购时建议关注散热模组、进风口位置与实际使用场景，不要只看单一跑分。', 5, NULL, 8, 900, 40, 20, 0, 0, 0, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0),
(18, '开发者访谈：如何设计一个让人沉浸的开放世界', '/images/news/news-05.jpg', '从地标引导到任务密度，开发者分享开放世界设计中的取舍。', '在访谈中，开发者提到开放世界的关键不是地图有多大，而是玩家能否持续获得有意义的探索反馈。地标、视野与路径设计会直接影响玩家的行动路线。\n\n任务密度同样需要控制。过多会稀释主线，过少则让世界显得空。团队通过分层内容与动态事件来维持节奏。', 2, 5, 8, 2200, 125, 68, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY), NOW(), 0),
(19, '从《博德之门 3》看 CRPG 的复兴', '/images/news/news-04.jpg', '高自由度对话与规则系统如何重新吸引主流玩家，值得国内团队参考。', '《博德之门 3》的成功让 CRPG 再次进入主流视野。其核心在于把复杂的规则系统转化为可理解的即时反馈，让玩家感受到选择的分量。\n\n同时，合作模式与角色关系提供了大量可分享的故事，降低了传播门槛。对开发者而言，这类设计思路比单纯堆内容更值得研究。', 2, 4, 8, 2500, 145, 75, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 198 HOUR), DATE_SUB(NOW(), INTERVAL 198 HOUR), NOW(), 0),
(20, '版本前瞻：艾尔登法环新武器平衡调整', '/images/news/news-01.jpg', '社区整理的测试服改动显示，多把热门武器将迎来数值调整。', '根据测试服信息，多把热门武器的战技伤害与削韧值将发生变化。部分过于强势的组合可能被削弱，而一些冷门武器获得增强。\n\n正式改动仍需以官方公告为准。对 PVP 玩家而言，提前了解数值变化有助于调整配装。', 3, 1, 8, 3000, 170, 95, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 9 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY), NOW(), 0),
(21, '黑神话 DLC 传闻与官方回应', '/images/news/news-02.jpg', '针对网络流传的 DLC 消息，官方表示以正式公告为准。', '近期网络出现多条关于《黑神话：悟空》DLC 的传闻，涉及新地图与角色。官方回应称，团队仍在进行内容打磨，具体信息会在合适时间公布。\n\n提醒玩家注意信息来源，不要轻信非官方渠道的下载与预购链接。', 1, 2, 8, 4100, 230, 125, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 220 HOUR), DATE_SUB(NOW(), INTERVAL 220 HOUR), NOW(), 0),
(22, '无畏契约新特工技能解析与实战思路', '/images/news/news-07.jpg', '新特工的侦察与封锁能力如何改变进攻节奏，附基础连招建议。', '新特工的技能组合偏向信息获取与区域封锁，适合在进攻前建立视野优势。实战中需要与队友沟通技能时机，避免信息浪费。\n\n防守端则可以利用技能拖延拆包时间。整体来看，这是一名上限较高、需要熟练度的特工。', 3, 7, 8, 2700, 155, 80, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 10 DAY), NOW(), 0),
(23, '英雄联盟新赛季装备改动速览', '/images/news/news-08.jpg', '新赛季装备与符文调整汇总，帮助玩家快速适应版本。', '新赛季对部分神话装备与符文进行了调整，部分位置的出装顺序发生变化。打野与辅助的收益结构也有改动，前期节奏可能更快。\n\n建议玩家先在匹配模式中熟悉改动，再进入排位。关注高分段玩家的出装思路，可以更快找到版本答案。', 3, 8, 8, 3600, 200, 110, 0, 0, 1, DATE_SUB(NOW(), INTERVAL 245 HOUR), DATE_SUB(NOW(), INTERVAL 245 HOUR), NOW(), 0),
(24, '独立游戏推荐：五款值得一试的小体量佳作', '/images/news/news-12.jpg', '本期推荐五款风格各异的独立游戏，适合在碎片时间体验。', '本期推荐的作品覆盖解谜、叙事与模拟经营等类型，体量不大但完成度较高。它们大多依靠独特的美术或机制吸引玩家，而不是堆砌内容。\n\n如果你最近游戏疲劳，不妨从这些短篇作品开始，重新找回探索的乐趣。', 1, NULL, 8, 1500, 80, 40, 0, 0, 2, DATE_SUB(NOW(), INTERVAL 11 DAY), DATE_SUB(NOW(), INTERVAL 11 DAY), NOW(), 0);

INSERT IGNORE INTO post_section (id, name, description, icon, sort, status, create_time, update_time, deleted) VALUES
(1, '综合讨论', '聊聊最近在玩的游戏与行业话题', 'CHAT', 1, 1, NOW(), NOW(), 0),
(2, '新游交流', '新作体验、开荒心得与避坑指南', 'NEW', 2, 1, NOW(), NOW(), 0),
(3, '攻略互助', '卡关求助、配装讨论与打法分享', 'HELP', 3, 1, NOW(), NOW(), 0),
(4, '电竞专区', '赛事讨论、版本分析与观赛交流', 'ESPORT', 4, 1, NOW(), NOW(), 0),
(5, '独立游戏', '小体量作品推荐与开发者交流', 'INDIE', 5, 1, NOW(), NOW(), 0),
(6, '灌水闲聊', '轻松聊天，分享你的游戏日常', 'WATER', 6, 1, NOW(), NOW(), 0);

INSERT IGNORE INTO guide_info (id, title, cover, summary, content, game_id, author_id, view_count, like_count, favorite_count, comment_count, status, audit_remark, create_time, update_time, deleted) VALUES
(1, '艾尔登法环新手开荒路线：前 10 小时该做什么', '/images/guides/guide-01.jpg', '从赐福点亮到武器强化，给第一次进入交界地的玩家一条相对稳妥的开荒路线。', '开荒阶段最重要的不是追求伤害，而是保证生存与探索效率。建议优先拿到骑马能力，沿主干道点亮赐福，再回头清理洞窟。\n\n属性方面，新手优先把生命值点到 30，耐力保持在能穿中等重量护甲的程度，其余点数再根据武器需求分配。\n\n武器推荐：猎犬长牙、名刀月隐都适合前期过渡；如果走力量路线，可以优先强化大剑类武器。\n\n路线顺序：宁姆格福 → 啜泣半岛 → 史东薇尔城。啜泣半岛的奖励密度很高，建议不要跳过。', 1, 2, 6800, 420, 260, 3, 1, '内容完整，通过审核', DATE_SUB(NOW(), INTERVAL 12 HOUR), NOW(), 0),
(2, '黑神话悟空全 Boss 打法与装备搭配', '/images/guides/guide-02.jpg', '按章节整理主要 Boss 的招式处理与推荐build，减少反复试错。', '第一章的 Boss 节奏偏快，建议优先练习闪身与蓄力重棍的时机。面对范围技时不要贪刀，拉开距离观察前摇。\n\n第二章开始敌人抗性差异明显，建议准备两套装备：一套物理输出，一套补充定身与减伤。披挂升级优先提升防御与体力。\n\n第三章的隐藏 Boss 对操作要求较高，可以利用场景高低差规避部分技能。若多次失败，先回去补齐根器与药品，再挑战会更稳。', 2, 4, 7200, 460, 300, 2, 1, '通过', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0),
(3, '赛博朋克 2077 2.2 版义体流配装指南', '/images/guides/guide-03.jpg', '围绕义体容量与暴击词条，给出一套兼顾生存与输出的中后期配装。', '2.2 版本调整了部分义体的容量与词条收益。中后期建议优先堆叠义体容量，再根据武器选择暴击或快速破解路线。\n\n近战流可以搭配螳螂刀与减伤义体，利用突进快速接近目标；枪械流则优先提升暴击伤害与换弹速度。\n\n不要忽视网络接入仓的选择，它直接决定快速破解的效率。面对精英敌人时，先挂减益再输出会轻松很多。', 3, 5, 4300, 260, 150, 1, 1, '通过', DATE_SUB(NOW(), INTERVAL 30 HOUR), NOW(), 0),
(4, '博德之门 3 荣誉模式通关思路', '/images/guides/guide-04.jpg', '荣誉模式只有一次存档机会，队伍配置与战斗预案比极限输出更重要。', '荣誉模式的核心是降低不确定性。队伍中至少准备一名稳定治疗与一名控制角色，避免被连续暴击打乱节奏。\n\n战斗前先观察地形，利用高地、油桶与陷阱建立优势。遇到不确定的战斗，可以先派潜行角色侦察敌人的站位与数量。\n\n资源管理同样关键：长休会推进剧情，短休与药水要合理分配。宁可多准备一瓶药，也不要赌一次判定。', 4, 6, 3900, 240, 180, 2, 1, '通过', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW(), 0),
(5, '王国之泪 天空岛探索顺序推荐', '/images/guides/guide-05.jpg', '按能力获取与体力需求排序，减少来回跑图的时间。', '建议先完成初始空岛的主线，拿到基础能力后再向地面推进。早期优先提升体力，方便攀爬与滑翔。\n\n天空岛之间可以通过塔与弹射装置连接，探索时先激活鸟望台，再规划路线。遇到需要大量电池的装置，可以先标记，等后期再回来。\n\n地下探索建议携带发光种子与充足料理，沿雕像方向前进能更快找到关键节点。', 5, 2, 5100, 300, 210, 1, 1, '通过', DATE_SUB(NOW(), INTERVAL 53 HOUR), NOW(), 0),
(6, '丝之歌 全地图收集与护符搭配', '/images/guides/guide-06.jpg', '整理各区域的收集要点与护符组合，兼顾探索与 Boss 战。', '丝之歌的地图更加立体，建议每到一个区域先找到地图商人，再逐步补齐支路。部分隐藏墙需要特定工具才能打开，前期不必强求。\n\n护符搭配方面，探索期优先移动与回复类，Boss 战则换成输出与减伤类。不要迷信单一套配装，根据场景调整更有效。\n\n如果卡在平台跳跃，先检查是否漏拿了冲刺或钩爪能力，很多时候是能力未解锁而不是操作问题。', 6, 3, 3200, 190, 120, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 3 DAY), NOW(), 0),
(7, '无畏契约 新手枪法与身位控制训练', '/images/guides/guide-07.jpg', '从准星摆放、急停到 peek 节奏，给新手的可执行训练计划。', '枪法训练从准星摆放开始。走路时保持准星在可能出现敌人的头部高度，减少拉枪距离。\n\n急停是步枪命中的前提。建议在训练场练习反向按键急停，先慢后快，形成肌肉记忆。\n\n身位控制方面，避免长时间站在同一条枪线上。利用掩体做短 peek，先获取信息再决定是否对枪。每天 20 分钟专项训练，比无脑排位更有效。', 7, 4, 4600, 280, 160, 2, 1, '通过', DATE_SUB(NOW(), INTERVAL 76 HOUR), NOW(), 0),
(8, '英雄联盟 打野节奏与视野布置', '/images/guides/guide-08.jpg', '从开局路线到中期转线，梳理打野带动节奏的基本框架。', '开局路线要根据线上对位与英雄强势期决定。需要提前沟通，避免为了抢河蟹而放弃更重要的资源。\n\n视野布置不要只插河道草丛，进攻眼与防守眼的位置要随团队目标变化。打龙前至少提前一波线布置视野。\n\n中期转线时优先帮助有推线权的路，形成人数差后再争夺资源。不要为了刷野而错过可以转化为塔皮的击杀。', 8, 6, 5300, 310, 190, 2, 1, '通过', DATE_SUB(NOW(), INTERVAL 4 DAY), NOW(), 0),
(9, '文明 6 科技胜利 200 回合思路', '/images/guides/guide-09.jpg', '围绕学院与城邦加成，给出一条相对稳定的科技胜利路线。', '前期优先保证侦察与扩张，尽早找到高 adjacency 的学院位置。城邦加成对科技速度影响很大，能收买就尽早收买。\n\n中期通过政策卡与伟人加速关键科技，别把所有城市都建成生产城。至少保留两座高科研城市。\n\n后期注意外交与防务，科技领先容易成为目标。适当维持军队与同盟关系，避免在最后阶段被拖入战争。', 9, 3, 2800, 160, 95, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 101 HOUR), NOW(), 0),
(10, 'FC25 防守操作与战术设置', '/images/guides/guide-10.jpg', '调整防守宽度与逼抢强度，改善线上对局的防守稳定性。', '防守时不要盲目上抢，先控制中场球员封堵传球线路。切换防守宽度可以有效限制边路传中。\n\n战术设置方面，领先时可以适当降低逼抢强度，保持阵型紧凑。落后时再增加前场人数，但要注意被打反击。\n\n一对一防守时，尽量保持侧身，避免被一步过掉。协防按键的时机比连按更重要。', 10, 7, 1900, 110, 60, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 5 DAY), NOW(), 0),
(11, '生化危机 4 重制版 专家难度资源规划', '/images/guides/guide-11.jpg', '弹药、药品与改造券的分配思路，帮助专家难度稳定推进。', '专家难度下资源更加紧张，前期不要把所有弹药都用在普通敌人身上。能绕开的战斗尽量绕开，保留资源给强制战。\n\n手枪优先改造弹容量与暴击，霰弹枪用于应对近距离突发。狙击枪的弹药留给精英敌人与 Boss 弱点。\n\n药品不要等到濒死才使用，保持安全血量才能减少失误。交易时优先购买扩容与关键配件。', 11, 3, 2400, 140, 85, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 126 HOUR), NOW(), 0),
(12, '星露谷物语 第一年高效布局', '/images/guides/guide-12.jpg', '春季种植、夏季洒水器与秋季收益的布局思路，兼顾收益与体验。', '第一年的核心是尽快积累启动资金与解锁洒水器。春季多种植生长周期短的作物，保证现金流。\n\n夏季前尽量完成洒水器材料准备，减少每日浇水时间。矿洞探索与钓鱼是前期重要的补充收入。\n\n秋季可以选择高收益作物，同时预留时间完成社区中心 bundles。不要为了效率牺牲全部社交，节日与好感度也会带来长期收益。', 12, 5, 3600, 220, 130, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 6 DAY), NOW(), 0),
(13, '艾尔登法环 DLC 幽影树碎片收集路线', '/images/guides/guide-01.jpg', '按区域整理碎片位置与推荐顺序，减少无效跑图。', '幽影树碎片分布在多个区域，建议先沿主路推进，把沿途的教堂与营地标记出来。每提升一级碎片，生存压力都会明显下降。\n\n部分碎片需要击败区域 Boss 或完成支线才能获得。遇到打不过的 Boss，可以先探索周边区域提升等级，再回头挑战。\n\n收集时注意区分碎片与灵灰，两者用途不同。优先提升碎片等级，对开荒帮助更大。', 1, 2, 3100, 180, 110, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 149 HOUR), NOW(), 0),
(14, '黑神话悟空 隐藏结局触发条件', '/images/guides/guide-02.jpg', '梳理隐藏结局所需的前置任务与关键选择，避免错过。', '隐藏结局需要完成一系列前置任务，部分任务在章节推进后会无法回头。建议在进入最终章节前检查关键 NPC 的对话状态。\n\n某些区域存在隐藏路径，需要特定能力或道具才能进入。探索时多留意墙壁与高处，避免遗漏。\n\n如果已经错过前置条件，可以通过读取章节存档重新完成。建议在关键节点手动备份存档。', 2, 6, 4200, 250, 160, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 7 DAY), NOW(), 0),
(15, '博德之门 3 全伙伴好感度提升技巧', '/images/guides/guide-04.jpg', '在不牺牲主线体验的前提下，提升伙伴好感度的对话与任务选择。', '伙伴好感度与阵营、对话选择和任务处理方式相关。部分选项会同时影响多名伙伴，需要权衡。\n\n营地对话是提升关系的重要机会，长休后记得与伙伴交流。完成个人任务往往能大幅提升好感。\n\n如果只想体验剧情，可以适当使用存档读取不同对话结果。好感度不足会影响部分剧情与结局分支。', 4, 5, 2800, 170, 120, 0, 0, NULL, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW(), 0),
(16, '无畏契约 烟雾位地图控制思路', '/images/guides/guide-07.jpg', '从进攻封烟到防守拖延，整理烟雾位在不同地图中的通用思路。', '烟雾的核心是切割视野，而不是简单封住入口。进攻时优先封住防守方的狙击位与信息位。\n\n防守时可以用烟雾拖延进点节奏，但要避免封住队友的视野。与队友沟通技能顺序，防止重复投入。\n\n不同地图的烟雾点位需要结合地形调整，建议在自定义房间中练习常用点位。', 7, 7, 2100, 120, 70, 0, 0, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0),
(17, '王国之泪 左纳乌装置组合大全', '/images/guides/guide-05.jpg', '汇总常用装置组合与耗电情况，方便快速搭建载具。', '左纳乌装置的组合方式非常自由，常见思路包括风扇加操控杆的空中载具，以及轮子加平台的陆地载具。\n\n耗电与重量会影响移动效率，搭建时先保证平衡，再考虑速度。电池升级后可以尝试更复杂的组合。\n\n如果装置散架，可以使用蓝图快速重建。建议把常用组合保存到收藏中。', 5, 4, 2300, 130, 80, 0, 2, '内容缺少关键图示，请补充后重新提交', DATE_SUB(NOW(), INTERVAL 3 DAY), NOW(), 0),
(18, '独立游戏开发入门：从原型到上架', '/images/guides/guide-12.jpg', '从玩法原型、美术风格到发行准备，给独立开发者的入门路线。', '独立开发的第一步是验证核心玩法，而不是堆砌内容。用一个最小原型测试循环是否有趣，再决定是否继续投入。\n\n美术风格要结合团队能力选择，统一比精细更重要。发行前准备商店页面、预告片与试玩版本，提前积累愿望单。\n\n上线后持续关注玩家反馈，但不要被单条评论牵着走。稳定更新与清晰沟通比一次性大改更有效。', 12, 8, 1800, 100, 65, 0, 3, '内容涉及外部推广信息，暂时下架', DATE_SUB(NOW(), INTERVAL 8 DAY), NOW(), 0);

INSERT IGNORE INTO post_info (id, title, content, game_id, section_id, author_id, view_count, like_count, favorite_count, comment_count, is_top, is_essence, status, audit_remark, create_time, update_time, deleted) VALUES
(1, '你心中 2026 年最期待的游戏是哪一款？', '最近新作消息不少，想听听大家都在等什么。我先说：最期待的是下一款能让我忘记时间的开放世界作品。', NULL, 1, 2, 4200, 260, 80, 4, 1, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 2 HOUR), NOW(), 0),
(2, '黑神话悟空的战斗手感到底怎么样？', '之前看视频觉得节奏偏慢，实际玩下来发现闪身和蓄力棍的反馈很扎实。大家觉得它和传统魂系最大的区别是什么？', 2, 2, 3, 3800, 220, 70, 2, 0, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 4 HOUR), NOW(), 0),
(3, '艾尔登法环 DLC 打不过怎么办，求配装', '幽影地打到一半卡住了，目前是力量流，求一套生存向配装和碎片路线。', 1, 3, 5, 2900, 180, 60, 0, 0, 1, 1, '通过', DATE_SUB(NOW(), INTERVAL 6 HOUR), NOW(), 0),
(4, '博德之门 3 荣誉模式存档分享', '终于通关荣誉模式，分享一下队伍配置和几个关键战斗的处理思路，希望对大家有帮助。', 4, 3, 6, 2100, 150, 90, 0, 0, 1, 1, '通过', DATE_SUB(NOW(), INTERVAL 10 HOUR), NOW(), 0),
(5, '无畏契约排位卡在黄金，如何突破', '枪法感觉还行，但总是输在残局和配合。有没有同段位的朋友交流一下提升思路？', 7, 4, 4, 3300, 190, 65, 3, 0, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0),
(6, '英雄联盟新赛季哪个位置最好上分', '新版本装备改动挺大，感觉打野和中单影响力更高。大家现在主玩什么位置？', 8, 4, 7, 3600, 210, 72, 0, 0, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 29 HOUR), NOW(), 0),
(7, '有没有适合下班后放松的独立游戏推荐', '每天只有一两个小时，想找一款节奏轻松、随时能放下的游戏。星露谷已经玩过了。', NULL, 5, 5, 2400, 160, 80, 0, 0, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW(), 0),
(8, '星露谷物语一千小时玩家的一点感想', '从第一年乱种到后来规划农场，这个游戏最迷人的地方是它从不催你。分享几张我的农场布局。', 12, 5, 5, 2700, 200, 110, 2, 0, 1, 1, '通过', DATE_SUB(NOW(), INTERVAL 54 HOUR), NOW(), 0),
(9, '赛博朋克 2077 的剧情你最喜欢哪条线', '我更喜欢帕南线，夜之城的荒诞感和公路片的自由感结合得很好。你们呢？', 3, 1, 3, 2200, 140, 60, 0, 0, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 3 DAY), NOW(), 0),
(10, '塞尔达王国之泪的究极手太好玩了', '昨晚花了两小时搭了一辆会飞的车，虽然最后散架了，但过程真的很上头。分享几个实用组合。', 5, 2, 7, 3000, 190, 85, 0, 0, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 76 HOUR), NOW(), 0),
(11, '大家一般用什么显示器打游戏', '最近想换显示器，在 2K 高刷和 4K 60 之间纠结。主要玩射击和单机，求建议。', NULL, 6, 4, 1900, 110, 40, 0, 0, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 4 DAY), NOW(), 0),
(12, '求推荐一款 500 元以内的机械键盘', '主要打游戏，偶尔码字，希望声音不要太大。现在用的是薄膜键盘，想升级一下。', NULL, 6, 9, 1200, 70, 25, 0, 0, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 103 HOUR), NOW(), 0),
(13, '生化危机 4 重制版真的吓人吗', '胆子比较小，但很想玩。想问下有没有降低恐怖感的设置，或者适合新手的难度。', 11, 2, 5, 2100, 130, 55, 0, 0, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 5 DAY), NOW(), 0),
(14, '空洞骑士丝之歌难度讨论', '感觉比前作更强调空中操作，有些跳跳乐确实折磨。大家卡在哪一关？', 6, 3, 3, 2600, 170, 70, 2, 0, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 125 HOUR), NOW(), 0),
(15, '文明 6 又一把通宵，时间去哪了', '本来只想玩十回合，结果天亮了。分享一个我常用的开局思路，欢迎交流。', 9, 6, 4, 2300, 160, 65, 0, 0, 1, 1, '通过', DATE_SUB(NOW(), INTERVAL 6 DAY), NOW(), 0),
(16, '电竞赛事观赛体验：线下和线上差别大吗', '准备去看一次线下比赛，想问问去过现场的朋友，观赛体验和直播相比有什么不同。', 7, 4, 6, 1500, 90, 35, 0, 0, 0, 0, NULL, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW(), 0),
(17, '游戏本还是台式机，学生党怎么选', '宿舍空间有限，但预算也不多。主要玩单机和网游，纠结要不要上游戏本。', NULL, 6, 9, 800, 45, 18, 0, 0, 0, 0, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0),
(18, '分享一个所谓内部渠道的低价游戏', '据说有内部渠道可以拿到很便宜的游戏激活码，需要的私信我。', NULL, 1, 8, 600, 20, 8, 0, 0, 0, 2, '涉及疑似违规推广信息，驳回', DATE_SUB(NOW(), INTERVAL 4 DAY), NOW(), 0),
(19, '论坛新人报道，请多关照', '刚注册，平时主要玩 RPG 和独立游戏，希望在这里认识更多朋友。', NULL, 6, 9, 500, 30, 12, 0, 0, 0, 3, '内容过于简单，暂时下架', DATE_SUB(NOW(), INTERVAL 7 DAY), NOW(), 0),
(20, '分享我的桌面游戏角', '折腾了一个月，终于把桌面整理成自己喜欢的样子。灯效和理线花了最多时间。', NULL, 6, 5, 1700, 120, 50, 0, 0, 0, 1, '通过', DATE_SUB(NOW(), INTERVAL 8 DAY), NOW(), 0);

INSERT IGNORE INTO content_comment (id, target_type, target_id, user_id, parent_id, reply_user_id, content, like_count, status, create_time, update_time, deleted) VALUES
(1, 'NEWS', 1, 3, 0, NULL, 'DLC 的地图设计确实夸张，每次以为走完了又能发现新路。', 12, 1, DATE_SUB(NOW(), INTERVAL 100 MINUTE), NOW(), 0),
(2, 'NEWS', 1, 4, 0, NULL, '碎片等级上来之后体验好很多，新手别急着硬打。', 8, 1, DATE_SUB(NOW(), INTERVAL 90 MINUTE), NOW(), 0),
(3, 'NEWS', 1, 5, 1, 3, '同意，我第二次回去才找到那个隐藏洞窟。', 3, 1, DATE_SUB(NOW(), INTERVAL 80 MINUTE), NOW(), 0),
(4, 'NEWS', 1, 2, 1, 3, '隐藏通路有具体位置吗？想再去转转。', 2, 1, DATE_SUB(NOW(), INTERVAL 70 MINUTE), NOW(), 0),
(5, 'NEWS', 2, 6, 0, NULL, '希望后续更新能把优化再做好一点，低配机器压力有点大。', 6, 1, DATE_SUB(NOW(), INTERVAL 4 HOUR), NOW(), 0),
(6, 'NEWS', 2, 7, 0, NULL, '国产单机走到这一步不容易，期待更多团队跟上。', 10, 1, DATE_SUB(NOW(), INTERVAL 3 HOUR), NOW(), 0),
(7, 'NEWS', 2, 2, 6, 7, '确实，优化和内容一样重要。', 2, 1, DATE_SUB(NOW(), INTERVAL 2 HOUR), NOW(), 0),
(8, 'GUIDE', 1, 4, 0, NULL, '啜泣半岛真的建议先去，奖励多而且难度友好。', 9, 1, DATE_SUB(NOW(), INTERVAL 10 HOUR), NOW(), 0),
(9, 'GUIDE', 1, 5, 0, NULL, '生命点到 30 这条太真实了，前期容错高很多。', 7, 1, DATE_SUB(NOW(), INTERVAL 9 HOUR), NOW(), 0),
(10, 'GUIDE', 1, 2, 8, 4, '猎犬长牙确实好用，强化到 +6 就能打很久。', 4, 1, DATE_SUB(NOW(), INTERVAL 8 HOUR), NOW(), 0),
(11, 'GUIDE', 2, 6, 0, NULL, '第二章的抗性差异很明显，换装备后舒服多了。', 5, 1, DATE_SUB(NOW(), INTERVAL 20 HOUR), NOW(), 0),
(12, 'GUIDE', 2, 3, 11, 6, '请问第三章隐藏 Boss 有推荐等级吗？', 2, 1, DATE_SUB(NOW(), INTERVAL 19 HOUR), NOW(), 0),
(13, 'GUIDE', 3, 7, 0, NULL, '义体容量优先这点很关键，之前一直堆伤害结果很脆。', 4, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0),
(14, 'POST', 1, 2, 0, NULL, '我最期待的是能和朋友一起长期玩的作品。', 6, 1, DATE_SUB(NOW(), INTERVAL 100 MINUTE), NOW(), 0),
(15, 'POST', 1, 3, 0, NULL, '希望明年能有更多高质量的独立游戏。', 5, 1, DATE_SUB(NOW(), INTERVAL 90 MINUTE), NOW(), 0),
(16, 'POST', 1, 4, 14, 2, '联机合作确实更容易留下回忆。', 2, 1, DATE_SUB(NOW(), INTERVAL 80 MINUTE), NOW(), 0),
(17, 'POST', 1, 5, 15, 3, '独立游戏今年确实有不少惊喜。', 1, 1, DATE_SUB(NOW(), INTERVAL 70 MINUTE), NOW(), 0),
(18, 'POST', 2, 5, 0, NULL, '我觉得最大的区别是节奏更强调见招拆招。', 7, 1, DATE_SUB(NOW(), INTERVAL 3 HOUR), NOW(), 0),
(19, 'POST', 2, 6, 18, 5, '同意，闪身的反馈做得很扎实。', 2, 1, DATE_SUB(NOW(), INTERVAL 2 HOUR), NOW(), 0),
(20, 'POST', 5, 7, 0, NULL, '残局先保证信息，别急着对枪。', 8, 1, DATE_SUB(NOW(), INTERVAL 20 HOUR), NOW(), 0),
(21, 'POST', 5, 8, 0, NULL, '可以找固定队友练配合，比单排提升快。', 6, 1, DATE_SUB(NOW(), INTERVAL 19 HOUR), NOW(), 0),
(22, 'POST', 5, 2, 20, 7, '有道理，我经常一打多太急了。', 2, 1, DATE_SUB(NOW(), INTERVAL 18 HOUR), NOW(), 0),
(23, 'POST', 8, 4, 0, NULL, '农场布局很好看，学到了。', 5, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW(), 0),
(24, 'POST', 8, 6, 0, NULL, '一千小时太强了，我还在第一年挣扎。', 3, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0),
(25, 'POST', 14, 3, 0, NULL, '空中操作确实更难，但熟练后很爽。', 4, 1, DATE_SUB(NOW(), INTERVAL 4 DAY), NOW(), 0),
(26, 'POST', 14, 9, 0, NULL, '我卡在第二个 Boss，准备先回去升级。', 1, 1, DATE_SUB(NOW(), INTERVAL 3 DAY), NOW(), 0),
(27, 'NEWS', 7, 5, 0, NULL, '希望中国战队今年能走得更远。', 5, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW(), 0),
(28, 'NEWS', 7, 7, 27, 5, '新赛制对体能要求更高，备战很关键。', 2, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0),
(29, 'GUIDE', 4, 8, 0, NULL, '荣誉模式最怕连续暴击，准备充分很重要。', 3, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 0),
(30, 'GUIDE', 4, 9, 0, NULL, '收藏了，准备开新档挑战。', 1, 1, DATE_SUB(NOW(), INTERVAL 20 HOUR), NOW(), 0);

INSERT IGNORE INTO user_like (user_id, target_type, target_id, create_time) VALUES
(2, 'NEWS', 1, DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(2, 'NEWS', 2, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(3, 'NEWS', 1, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(4, 'NEWS', 3, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 'NEWS', 2, DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(6, 'GUIDE', 1, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(7, 'GUIDE', 1, DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(2, 'GUIDE', 1, DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(3, 'GUIDE', 2, DATE_SUB(NOW(), INTERVAL 20 HOUR)),
(4, 'POST', 1, DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(5, 'POST', 1, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(6, 'POST', 2, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(7, 'POST', 5, DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(8, 'POST', 8, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(9, 'POST', 1, DATE_SUB(NOW(), INTERVAL 30 MINUTE)),
(2, 'GUIDE', 4, DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(3, 'POST', 5, DATE_SUB(NOW(), INTERVAL 12 HOUR)),
(4, 'NEWS', 7, DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT IGNORE INTO user_favorite (user_id, target_type, target_id, create_time) VALUES
(2, 'NEWS', 1, DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(2, 'GUIDE', 1, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(3, 'GUIDE', 1, DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(4, 'POST', 2, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(5, 'NEWS', 2, DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(6, 'GUIDE', 2, DATE_SUB(NOW(), INTERVAL 20 HOUR)),
(7, 'POST', 5, DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(8, 'GUIDE', 3, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(9, 'NEWS', 1, DATE_SUB(NOW(), INTERVAL 30 MINUTE)),
(2, 'POST', 8, DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT IGNORE INTO game_rating (user_id, game_id, score, content, create_time, update_time) VALUES
(2, 1, 10, '开放世界与魂系战斗结合得非常出色，探索感拉满。', DATE_SUB(NOW(), INTERVAL 20 DAY), NOW()),
(3, 1, 9, '地图设计是最大亮点，DLC 也很耐玩。', DATE_SUB(NOW(), INTERVAL 18 DAY), NOW()),
(4, 1, 9, 'Boss 战质量很高，后期略难但值得。', DATE_SUB(NOW(), INTERVAL 16 DAY), NOW()),
(2, 2, 10, '国产动作游戏的新高度，Boss 设计有记忆点。', DATE_SUB(NOW(), INTERVAL 15 DAY), NOW()),
(5, 2, 9, '美术和音乐很惊艳，战斗手感扎实。', DATE_SUB(NOW(), INTERVAL 14 DAY), NOW()),
(6, 2, 9, '部分关卡引导可以更好，但整体非常完整。', DATE_SUB(NOW(), INTERVAL 13 DAY), NOW()),
(3, 3, 8, '2.0 之后体验大幅改善，夜之城很有魅力。', DATE_SUB(NOW(), INTERVAL 12 DAY), NOW()),
(7, 3, 9, '剧情和支线质量很高，推荐慢慢玩。', DATE_SUB(NOW(), INTERVAL 11 DAY), NOW()),
(8, 3, 9, '城市氛围独一档，驾驶手感一般。', DATE_SUB(NOW(), INTERVAL 10 DAY), NOW()),
(2, 4, 9, '自由度高，队友剧情很出彩。', DATE_SUB(NOW(), INTERVAL 9 DAY), NOW()),
(3, 4, 10, '近年最好的 CRPG 之一，细节惊人。', DATE_SUB(NOW(), INTERVAL 8 DAY), NOW()),
(4, 4, 9, '回合制战斗很有深度，值得反复研究。', DATE_SUB(NOW(), INTERVAL 7 DAY), NOW()),
(5, 4, 8, '后期节奏略慢，但整体体验优秀。', DATE_SUB(NOW(), INTERVAL 6 DAY), NOW()),
(6, 5, 10, '解谜和探索的自由度太高了，想象力就是上限。', DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
(7, 5, 9, '天空岛设计很惊喜，略吃性能。', DATE_SUB(NOW(), INTERVAL 4 DAY), NOW()),
(2, 6, 8, '战斗节奏更快，难度也更高。', DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),
(8, 6, 7, '美术很棒，部分跳跳乐有点劝退。', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
(3, 6, 9, '熟悉操作后非常流畅，推荐手柄。', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(4, 7, 9, '枪法反馈很好，战术空间大。', DATE_SUB(NOW(), INTERVAL 20 DAY), NOW()),
(5, 7, 9, '和朋友开黑很合适，单排体验一般。', DATE_SUB(NOW(), INTERVAL 19 DAY), NOW()),
(2, 8, 8, '老牌竞技游戏，版本更新一直很稳。', DATE_SUB(NOW(), INTERVAL 18 DAY), NOW()),
(6, 8, 8, '上手门槛低，想精通很难。', DATE_SUB(NOW(), INTERVAL 17 DAY), NOW()),
(7, 8, 9, '和朋友一起玩最有意思。', DATE_SUB(NOW(), INTERVAL 16 DAY), NOW()),
(3, 9, 9, '策略深度很高，一玩就停不下来。', DATE_SUB(NOW(), INTERVAL 15 DAY), NOW()),
(4, 9, 10, '文明系列集大成之作，DLC 也很丰富。', DATE_SUB(NOW(), INTERVAL 14 DAY), NOW()),
(5, 10, 7, '玩法有更新，但变化不算特别大。', DATE_SUB(NOW(), INTERVAL 13 DAY), NOW()),
(6, 10, 8, '和朋友踢球很欢乐，防守判定有进步。', DATE_SUB(NOW(), INTERVAL 12 DAY), NOW()),
(7, 10, 8, '球员数据更新比较及时。', DATE_SUB(NOW(), INTERVAL 11 DAY), NOW()),
(2, 11, 8, '重制质量很高，恐怖氛围到位。', DATE_SUB(NOW(), INTERVAL 10 DAY), NOW()),
(8, 11, 9, '资源管理很紧张，专家难度很有挑战。', DATE_SUB(NOW(), INTERVAL 9 DAY), NOW()),
(2, 12, 9, '最治愈的种田游戏之一，随时能拿起来。', DATE_SUB(NOW(), INTERVAL 8 DAY), NOW()),
(3, 12, 8, '内容和 mod 都很丰富，适合长期玩。', DATE_SUB(NOW(), INTERVAL 7 DAY), NOW()),
(4, 12, 9, '节奏舒服，音乐也很棒。', DATE_SUB(NOW(), INTERVAL 6 DAY), NOW());

INSERT IGNORE INTO audit_record (id, target_type, target_id, admin_id, action, remark, create_time) VALUES
(1, 'GUIDE', 1, 1, 'APPROVE', '内容完整，通过审核', DATE_SUB(NOW(), INTERVAL 11 HOUR)),
(2, 'GUIDE', 2, 1, 'APPROVE', '通过', DATE_SUB(NOW(), INTERVAL 23 HOUR)),
(3, 'GUIDE', 17, 1, 'REJECT', '内容缺少关键图示，请补充后重新提交', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(4, 'POST', 1, 1, 'APPROVE', '通过', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(5, 'POST', 18, 1, 'REJECT', '涉及疑似违规推广信息，驳回', DATE_SUB(NOW(), INTERVAL 4 DAY)),
(6, 'GUIDE', 18, 1, 'OFFLINE', '内容涉及外部推广信息，暂时下架', DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT IGNORE INTO banner_info (id, title, image, link_type, link_id, sort, status, create_time, update_time, deleted) VALUES
(1, '交界地冒险指南', '/images/banners/banner-1.jpg', 'GAME', 1, 1, 1, NOW(), NOW(), 0),
(2, '黑神话：悟空 专题', '/images/banners/banner-2.jpg', 'GAME', 2, 2, 1, NOW(), NOW(), 0),
(3, '2026 电竞赛季启幕', '/images/banners/banner-3.jpg', 'GAME', 7, 3, 1, NOW(), NOW(), 0);
