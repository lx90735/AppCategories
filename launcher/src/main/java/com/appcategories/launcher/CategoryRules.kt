package com.appcategories.launcher

/**
 * 桌面用的分类规则（与 app 模块的 RuleBook 同源，独立拷贝一份避免模块循环依赖）。
 *
 * 规则：包名精确/包含（长关键词优先）-> 应用名关键词 -> 兜底「新应用·待确认」(UNSORTED)。
 */
object CategoryRules {

    private class Entry(val keywords: List<String>, val key: String, val name: String)

    private val packageRules: List<Entry> = listOf(
        Entry(listOf(
            "com.taobao.taobao", "com.taobao.litetao", "com.tmall.wireless", "com.jingdong.app.mall", "com.jd.jdlite",
            "com.xunmeng.pinduoduo", "com.taobao.idlefish", "com.suning.mobile.ebuy", "com.alibaba.wireless",
            "com.vip.vipshop", "com.achievo.vipshop", "com.kaola", "com.alibaba.intl", "com.shizhuang",
            "com.amazon.mShop", "com.ebay", "com.sankuai.meituan", "com.sankuai.meituan.takeoutnew",
            "me.ele", "com.taobao.eleme", "com.dianping", "com.dianping.v1", "com.wuba",
        ), "SHOPPING", "购物"),
        Entry(listOf(
            "com.tencent.mm", "com.tencent.mobileqq", "com.tencent.mqq", "com.tencent.tim", "com.tencent.wework",
            "com.tencent.qqlite", "com.tencent.zplan", "com.tencent.qzone", "com.sina.weibo", "com.xingin.xhs",
            "com.ss.android.live", "com.smile.gifmaker", "com.kuaishou.nebula",
            "com.kuaishou", "com.immomo.momo", "com.tencent.tantan", "com.soul.lik", "com.baidu.tieba",
            "com.zhihu.android", "com.coolapk.market", "com.douban.frodo", "com.hupu.games", "com.medium.reader",
            "com.facebook.", "org.telegram.messenger", "com.whatsapp", "com.discord", "com.twitter.android",
            "com.linkedin", "com.slack", "com.quora", "com.tencent.mobileqq.activity",
        ), "SOCIAL", "社交"),
        Entry(listOf(
            "com.meitu", "com.sankuai.meitu", "com.zhiliaoapp.musically", "com.kwai.video.editor", "com.tencent.wetype",
            "com.niksoftware.snapseed", "com.adobe.psmobile", "com.adobe.lrmobile", "com.lightricks",
            "com.picsart.studio", "com.mt.mtxx", "com.xingin.capa", "com.coloros.gallery", "com.miui.gallery",
            "com.huawei.photos", "com.vivo.gallery", "com.oppo.gallery", "com.android.gallery", "com.android.gallery3d",
            "com.sec.android.gallery3d", "com.google.android.apps.camera", "com.android.camera", "com.coloros.camera",
            "com.miui.camera", "com.huawei.camera", "com.sec.android.app.camera", "com.oplus.camera", "com.oppo.camera",
        ), "PHOTO", "摄影"),
        Entry(listOf(
            "tv.danmaku.bili", "com.bilibili.", "com.tencent.qqlive", "com.iqiyi", "com.qiyi", "com.youku.phone",
            "com.cmcc.cmvideo", "com.mgtv", "com.hunantv.imgo", "com.sohu.sohuvideo", "com.tencent.video",
            "com.google.android.youtube", "com.netflix.mediaclient", "com.disneyplus", "com.amazon.avod",
            "com.huawei.himovie", "com.miui.video", "com.vivo.video", "com.coloros.video", "com.mxtech.videoplayer",
            "org.videolan.vlc", "com.wondershare.filmora", "com.capcut",
            "com.ss.android.ugc.aweme", "com.zhiliaoapp.musically",
        ), "VIDEO", "视频"),
        Entry(listOf(
            "com.netease.cloudmusic", "com.tencent.qqmusic", "com.kugou.android", "cn.kuwo.player",
            "com.ximalaya.ting.android", "com.luna.music", "com.tencent.karaoke", "com.changba",
            "com.google.android.apps.youtube.music", "com.spotify.music", "com.apple.android.music",
            "com.coloros.music", "com.miui.player", "com.huawei.music", "com.vivo.music", "com.oppo.music",
        ), "MUSIC", "音乐"),
        Entry(listOf(
            "com.ss.android.article.news", "com.ss.android.article.lite", "com.tencent.news", "com.guokr",
            "com.netease.newsreader.activity", "com.sina.news", "com.sohu.newsclient", "com.ifeng.news2",
            "com.peopleapp", "com.cctvnews", "com.xinhua", "com.tencent.qqlite.news", "com.tencent.inews",
            "com.jifen.qukan", "com.google.android.googlequicksearchbox", "com.android.chrome", "com.chrome.beta",
            "org.mozilla.firefox",
        ), "NEWS", "新闻"),
        Entry(listOf(
            "com.qidian.reader", "com.jjwxc.reader", "com.netease.cloudmusic.reader", "com.tencent.weread",
            "com.tencent.reading", "com.chaozh.ireaderfree", "com.ireader", "com.baidu.yuedu", "com.zongheng.reader",
            "com.zhangyue.reader", "com.fanqie.reader", "com.kindle", "com.amazon.kindle",
            "com.google.android.apps.books", "com.duokan.reader", "com.dangdang.reader",
        ), "READING", "阅读"),
        Entry(listOf(
            "com.eg.android.alipay", "com.alipay.android.app", "com.tenpay.android", "com.unionpay",
            "com.chinamworld.main", "com.chinamworld.bocmbci", "com.android.bankabc", "com.icbc",
            "com.cmbchina.ccd.pluto", "com.bankcomm", "com.spdb", "com.cgbchina", "com.cebbank", "com.pingan",
            "com.jd.jrapp", "com.xueqiu.android", "com.eastmoney.android.berlin", "com.hexin.plat.android",
            "com.antfortune.wealth", "com.coinbase.android", "com.binance", "com.okinc", "com.tencent.fq",
            "com.chinamobile.handheldbusinesshall", "com.unicom", "com.tencent.wxpay", "com.shuame",
        ), "FINANCE", "金融"),
        Entry(listOf(
            "com.baidu.baidumap", "com.autonavi.minimap", "com.tencent.map", "com.amap.android",
            "com.google.android.apps.maps", "com.didiglobal.passenger", "com.sdu.didi", "com.didi", "com.caocao",
            "com.t3", "com.hellobike", "ctrip.android.view", "com.qunar", "com.tongcheng.android",
            "com.mttnow.android", "com.ubercab", "com.airbnb.android", "com.booking", "com.lyft",
            "com.mobileticket", "com.bjsubway", "com.pingan.car", "com.jt.js", "cn.com.jt",
        ), "TRAVEL", "出行"),
        Entry(listOf(
            "com.tencent.qqpimsecure", "com.qihoo", "com.lbe.security", "com.omarea.vtools", "com.termux",
            "org.autojs", "com.speedsoftware.rootexplorer", "com.mixplorer", "com.estrongs.android.pop",
            "com.android.calculator2", "com.android.deskclock", "com.android.clock", "com.android.contacts",
            "com.android.dialer", "com.android.mms", "com.android.settings", "com.android.vending",
            "com.android.packageinstaller", "com.android.providers", "com.google.android.apps.nbu.files",
            "com.google.android.dialer", "com.google.android.contacts", "com.google.android.calendar",
            "com.google.android.apps.messaging", "com.google.android.deskclock", "com.google.android.calculator",
            "com.microsoft.launcher", "com.teslacoilsw.launcher", "com.anddoes.launcher", "com.nova",
            "com.sec.android.app.launcher", "com.miui.home", "com.huawei.android.launcher", "com.android.launcher",
            "com.huawei.systemmanager", "com.miui.securitycenter", "com.coloros.safecenter", "com.iqoo.secure",
            "com.oppo.safe", "com.android.fileexplorer", "com.huawei.filemanager", "com.android.bluetooth",
            "com.android.nfc", "com.android.printspooler", "com.android.documentsui", "com.coloros.filemanager",
            "com.miui.notes", "com.google.android.apps.docs", "com.lastpass", "com.onepassword",
            "com.google.android.apps.tachyon", "com.github.android", "com.gitlab", "com.truecaller",
            "com.callapp", "com.kaspersky", "com.avast", "com.bitdefender", "com.eset",
        ), "TOOLS", "工具"),
        Entry(listOf(
            "com.youdao.dict", "com.youdao.trans", "com.baidu.translate", "com.google.android.apps.translate",
            "org.duolingo", "com.xueersi", "com.zuoyebang", "com.yuanfudao", "com.baidu.homework", "com.koolearn",
            "com.coursera", "com.udemy", "com.khan", "com.memrise", "com.quizlet", "com.ichi2.anki",
            "com.ted.android", "com.fenbi", "com.chineseall",
        ), "EDUCATION", "教育"),
        Entry(listOf(
            "com.gotokeep", "com.keep", "com.google.android.apps.fitness", "com.huawei.health", "com.mi.health",
            "com.coloros.health", "com.boohee", "com.pingan.health", "com.headspace", "com.calm", "com.fitbit",
            "com.garmin", "com.mi.global", "com.huawei.wear", "com.miwear", "com.honor.health",
        ), "HEALTH", "健康"),
        Entry(listOf(
            "com.tencent.tmgp", "com.tencent.game", "com.netease.g", "com.mihoyo", "com.pape.game", "com.king",
            "com.rovio", "com.supercell", "com.ea.", "com.gameloft", "com.epicgames", "com.roblox.client",
            "com.mojang", "com.nianticlabs", "com.zynga", "com.pvz", "com.outfit7", "com.hyperbeard",
            "com.igg.android", "com.plarium", "com.dreamgames", "com.bilibili.game", "com.bilibili.sjh",
            "com.huawei.game", "com.game.", "com.king.candycrushsaga", "com.wemade", "com.netmarble",
        ), "GAME", "游戏"),
        Entry(listOf(
            "com.microsoft.office", "com.microsoft.teams", "com.microsoft.skydrive",
            "com.google.android.apps.docs.editors", "com.wps", "cn.wps", "com.yozo.office", "com.kingsoft",
            "com.evernote", "com.alibaba.android.rimet", "com.taobao.taobao.work", "com.ss.android.lark",
            "com.bytedance.lark", "com.tencent.docs", "com.dingtalk", "com.notion", "com.todoist", "com.trello",
            "com.atlassian", "com.asana", "com.dropbox", "com.box.android", "com.foxit", "com.adobe.reader",
            "com.mindjet", "com.xmind",
        ), "OFFICE", "办公"),
        Entry(listOf(
            "com.sina.weibo.life", "com.moji.mjweather", "com.weather", "com.accuweather", "com.coloros.weather",
            "com.miui.weather2", "com.huawei.android.totemweather", "com.anjuke", "com.lianjia", "com.ke.com",
            "com.lianjia.beike", "com.smzdm", "com.xiaomi.smarthome", "com.miui.smart", "com.smartlife",
            "com.haier", "com.midea", "com.gree", "com.ezviz", "com.ys7", "com.imou", "com.tp-link", "com.tplink",
            "com.damai", "com.taopiaopiao", "com.xiaoyi", "com.antutu", "com.oplus.themestore", "com.heytap.themestore",
            "com.xiaomi.payment", "com.douban.event", "com.chunmi",
        ), "LIFE", "生活"),
    )

    private val labelRules: List<Entry> = listOf(
        Entry(listOf("购物", "商城", "淘宝", "京东", "拼多多", "唯品会", "闲鱼", "美团", "外卖", "超市", "优衣库", "宜家", "得物", "饿了么", "天猫", "苏宁"), "SHOPPING", "购物"),
        Entry(listOf("微信", "qq", "微博", "探探", "陌陌", "soul", "知乎", "贴吧", "豆瓣", "discord", "telegram", "whatsapp", "facebook", "instagram", "twitter", "linkedin", "小红书", "抖音", "快手", "陌声"), "SOCIAL", "社交"),
        Entry(listOf("相机", "美图", "醒图", "轻颜", "剪映", "相册", "camera", "snapseed", "lightroom", "picsart", "capcut", "黄油相机", "美颜", "滤镜", "拍照", "图虫", "足记"), "PHOTO", "摄影"),
        Entry(listOf("视频", "爱奇艺", "腾讯视频", "优酷", "芒果", "哔哩", "bilibili", "youtube", "netflix", "vlc", "播放器", "直播", "西瓜", "影视", "电影", "快手极速版", "抖音极速版", "腾讯会议"), "VIDEO", "视频"),
        Entry(listOf("音乐", "网易云", "酷狗", "酷我", "喜马拉雅", "spotify", "唱吧", "全民k歌", "qq音乐", "听书", "电台", "播客", "汽水音乐"), "MUSIC", "音乐"),
        Entry(listOf("新闻", "头条", "澎湃", "人民日报", "新华社", "网易新闻", "新浪新闻", "凤凰", "资讯", "36氪", "知乎日报", "bbc", "腾讯新闻", "浏览器", "百度"), "NEWS", "新闻"),
        Entry(listOf("阅读", "小说", "起点", "微信读书", "kindle", "掌阅", "番茄", "书旗", "七猫", "豆瓣阅读", "reader", "漫画", "追书", "得间"), "READING", "阅读"),
        Entry(listOf("支付宝", "银行", "工商银行", "建设银行", "农业银行", "招商银行", "交通银行", "邮储", "中信", "光大银行", "民生银行", "浦发", "兴业银行", "证券", "股票", "基金", "理财", "云闪付", "翼支付", "医保", "社保", "信用卡", "花呗", "借呗", "钱包", "记账", "同花顺", "东方财富", "平安银行", "中国银行"), "FINANCE", "金融"),
        Entry(listOf("地图", "导航", "高德", "百度地图", "腾讯地图", "谷歌地图", "滴滴", "打车", "出行", "携程", "去哪儿", "飞猪", "12306", "铁路", "航空", "机票", "酒店", "哈啰", "青桔", "uber", "airbnb", "地铁", "公交", "马蜂窝", "途牛", "租车", "加油", "曹操", "T3"), "TRAVEL", "出行"),
        Entry(listOf("计算器", "日历", "时钟", "闹钟", "录音", "文件管理", "设置", "天气", "手机管家", "管家", "清理", "root", "终端", "edge", "firefox", "扫一扫", "输入法", "键盘", "es文件", "mt管理器", "文件", "主题", "壁纸", "互传", "换机", "备份", "解压", "扫描", "遥控器", "手电筒", "chrome"), "TOOLS", "工具"),
        Entry(listOf("学习", "词典", "翻译", "作业帮", "学而思", "猿辅导", "作业", "课程", "课堂", "学霸", "网易公开课", "多邻国", "duolingo", "百词斩", "扇贝", "考研", "驾考", "粉笔", "ted", "coursera", "udemy", "高考", "单词", "题库", "网课", "慕课", "有道"), "EDUCATION", "教育"),
        Entry(listOf("健康", "运动", "keep", "跑步", "健身", "步数", "冥想", "sleep", "薄荷", "经期", "美柚", "体重", "fit", "心率", "睡眠", "瑜伽", "血压", "血糖", "医疗", "医院", "挂号", "KEEP"), "HEALTH", "健康"),
        Entry(listOf("游戏", "王者", "和平精英", "原神", "崩坏", "炉石", "斗地主", "消消乐", "minecraft", "roblox", "蛋仔", "三国", "传奇", "我的世界", "金铲铲", "吃鸡", "穿越火线", "wifi万能钥匙"), "GAME", "游戏"),
        Entry(listOf("office", "word", "excel", "ppt", "wps", "文档", "钉钉", "企业微信", "飞书", "邮箱", "mail", "笔记", "印象", "xmind", "石墨", "腾讯文档", "云盘", "onedrive", "百度网盘", "扫描全能王", "pdf", "notion", "teams", "便签", "备忘录", "金山"), "OFFICE", "办公"),
        Entry(listOf("天气", "生活", "家政", "菜谱", "下厨房", "装修", "租房", "贝壳", "链家", "安居客", "智能家居", "米家", "小爱", "萤石", "海康", "美的", "海尔", "格力", "票务", "大麦", "猫眼", "淘票票", "附近", "社区", "买菜", "生鲜", "盒马", "叮咚", "万年历", "黄历", "58同城"), "LIFE", "生活"),
    )

    private val packageOverrides: Map<String, String> = mapOf(
        "com.tencent.qqmusic" to "MUSIC",
        "com.tencent.karaoke" to "MUSIC",
    )

    /**
     * Smart Launcher 6 类分类：通讯 / 网络 / 游戏 / 媒体 / 工具 / 设置。
     * 语义与 Smart Launcher 一致，旧 16 类映射到 6 类（先映射，后续再细化规则库）。
     */
    private val smartLauncherNames = mapOf(
        "COMMUNICATION" to "通讯",
        "NETWORK" to "网络",
        "GAME" to "游戏",
        "MEDIA" to "媒体",
        "TOOLS" to "工具",
        "SYSTEM" to "设置",
    )

    /** 旧 16 类 key -> 新的 6 类 key。 */
    private val legacyToSmart = mapOf(
        "SHOPPING" to "NETWORK",
        "SOCIAL" to "COMMUNICATION",
        "PHOTO" to "MEDIA",
        "VIDEO" to "MEDIA",
        "MUSIC" to "MEDIA",
        "NEWS" to "NETWORK",
        "READING" to "MEDIA",
        "FINANCE" to "NETWORK",
        "TRAVEL" to "NETWORK",
        "TOOLS" to "TOOLS",
        "EDUCATION" to "NETWORK",
        "HEALTH" to "TOOLS",
        "GAME" to "GAME",
        "OFFICE" to "TOOLS",
        "LIFE" to "NETWORK",
        "UNSORTED" to "TOOLS",
    )

    /** 系统设置类包名/名称关键词（优先归到 SYSTEM）。 */
    private val systemPackages = listOf(
        "com.android.settings",
        "com.vivo.settings",
        "com.miui.securitycenter",
        "com.huawei.systemmanager",
        "com.coloros.safecenter",
        "com.oplus.safecenter",
        "com.iqoo.secure",
        "com.bbk.launcher2",
    )
    private val systemLabels = listOf("设置", "系统设置", "系统服务", "权限管理")

    /**
     * 返回 (分类 key, 分类中文名)，分类为 Smart Launcher 的 6 类之一。
     * 未命中返回 ("TOOLS","工具") 兜底。
     */
    fun match(packageName: String, label: String): Pair<String, String> {
        val pkgL = packageName.lowercase()
        // 系统设置类优先归到 SYSTEM
        if (systemPackages.any { pkgL == it || pkgL.startsWith("$it.") } ||
            systemLabels.any { label.contains(it) }
        ) {
            return "SYSTEM" to nameOf("SYSTEM")
        }
        val legacy = matchLegacy(packageName, label).first
        val smart = legacyToSmart[legacy] ?: "TOOLS"
        return smart to nameOf(smart)
    }

    /** 按 Smart Launcher 6 类的顺序。 */
    val ORDER: List<String> = listOf(
        "COMMUNICATION", "NETWORK", "GAME", "MEDIA", "TOOLS", "SYSTEM",
    )

    /** 分类中文名（Smart Launcher 6 类）。 */
    fun nameOf(key: String): String = smartLauncherNames[key] ?: "工具"

    /** 旧 16 类规则的匹配（返回旧 key），供 match() 映射用。 */
    private fun matchLegacy(packageName: String, label: String): Pair<String, String> {
        val pkg = packageName.lowercase()
        packageOverrides[pkg]?.let { key -> return key to legacyNameOf(key) }
        var bestKey: String? = null
        var bestLen = 0
        for (e in packageRules) {
            for (raw in e.keywords) {
                val kw = raw.lowercase()
                if (pkg == kw) return e.key to legacyNameOf(e.key)
                if (kw.length >= 4 && pkg.contains(kw) && kw.length > bestLen) {
                    bestLen = kw.length
                    bestKey = e.key
                }
            }
        }
        if (bestKey != null) return bestKey to legacyNameOf(bestKey)
        val name = label.lowercase()
        var labelKey: String? = null
        var labelLen = 0
        for (e in labelRules) {
            for (raw in e.keywords) {
                val kw = raw.lowercase()
                if (kw.isNotBlank() && name.contains(kw) && kw.length > labelLen) {
                    labelLen = kw.length
                    labelKey = e.key
                }
            }
        }
        return labelKey?.let { it to legacyNameOf(it) } ?: ("UNSORTED" to "新应用·待确认")
    }

    private val names = mapOf(
        "SHOPPING" to "购物", "SOCIAL" to "社交", "PHOTO" to "摄影", "VIDEO" to "视频",
        "MUSIC" to "音乐", "NEWS" to "新闻", "READING" to "阅读", "FINANCE" to "金融",
        "TRAVEL" to "出行", "TOOLS" to "工具", "EDUCATION" to "教育", "HEALTH" to "健康",
        "GAME" to "游戏", "OFFICE" to "办公", "LIFE" to "生活", "UNSORTED" to "新应用·待确认",
    )

    private fun legacyNameOf(key: String): String = names[key] ?: "新应用·待确认"
}
