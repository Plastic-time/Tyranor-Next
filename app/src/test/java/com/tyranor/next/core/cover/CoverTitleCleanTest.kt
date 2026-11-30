package com.tyranor.next.core.cover

import org.junit.Assert.assertEquals
import org.junit.Test

class CoverTitleCleanTest {

    @Test
    fun keepsWordsContainingVersionKeywords() {
        // "Dispatch" 内含 "patch" 子串，整词匹配下不得被截断
        assertEquals("Dispatch", cleanTitle("Dispatch"))
        assertEquals("Incomplete", cleanTitle("Incomplete"))
        assertEquals("Trials of Love", cleanTitle("Trials of Love"))
    }

    @Test
    fun stripsVersionWordsAsWholeWords() {
        assertEquals("Game", cleanTitle("Game Trial"))
        assertEquals("Game Edition", cleanTitle("Game Complete Edition"))
    }

    @Test
    fun stripsBracketsAndLocalizedEditionWords() {
        assertEquals("Game Name", cleanTitle("[Group] Game Name 中文版"))
        assertEquals("Game Name", cleanTitle("【汉化】Game Name"))
    }

    @Test
    fun stripsLeadingParenthesizedTags() {
        assertEquals(
            "えろげー！～Hもゲームも開発三昧～",
            cleanTitle("(18禁ゲーム) [100625] [CLOCKUP team.ANISE] えろげー！～Hもゲームも開発三昧～ (file+rr3)"),
        )
        assertEquals("アマツツミ", cleanTitle("(18禁ゲーム)[160729][パープルソフトウェア] アマツツミ"))
        assertEquals("アマツツミ", cleanTitle("[160729] (PC) アマツツミ"))
        assertEquals("アマツツミ", cleanTitle("（18禁ゲーム）（PC）　アマツツミ"))
        assertEquals("euphoria", cleanTitle("(18禁ゲーム)euphoria"))
        assertEquals("CLANNAD", cleanTitle("(PC)CLANNAD"))
        assertEquals("アマツツミ", cleanTitle("(18禁ゲーム)　(PC)(DL) アマツツミ"))
        assertEquals("アマツツミ", cleanTitle("\u00A0(PC) アマツツミ"))
        assertEquals("Game", cleanTitle("()Game"))
        assertEquals("Game", cleanTitle("汉化(PC) Game"))
        // 已知取舍：除「(P)lanets」这种写法，分不清开头括号是不是标题的一部分，一律当标签
        assertEquals("Open Your Eyes", cleanTitle("(Don't) Open Your Eyes"))
    }

    @Test
    fun stripsPlatformTagsBeforeLatinTitles() {
        listOf("PC", "DL", "PSP", "PSV", "NS", "Win", "Windows", "Switch", "Steam", "pc").forEach { tag ->
            assertEquals(tag, "euphoria", cleanTitle("($tag)euphoria"))
            assertEquals(tag, "euphoria", cleanTitle("（$tag）euphoria"))
        }
        assertEquals("euphoria", cleanTitle("(PC) euphoria"))
        assertEquals("euphoria", cleanTitle("(Key) euphoria"))
        assertEquals("(Windowsill)game", cleanTitle("(Windowsill)game"))
        assertEquals("アマツツミ", cleanTitle("(Key)アマツツミ"))
        assertEquals("Game", cleanTitle("(Trial) Game"))
        assertEquals("Game", cleanTitle("Game Trial) x"))
    }

    @Test
    fun keepsParenthesizedLettersThatBelongToTheTitle() {
        listOf(
            "(P)lanets - the life of normalcy has ended!",
            "（P）lanets", "(P）lanets", "（P)lanets",
            "(Im)possible", "(Re)birth", "(Un)Happy Ending", "(K)NoW",
            "(Patch)work", "（Trial）s of Love", "(complete)ly mine", "(Trial)Story",
        ).forEach { title ->
            assertEquals(title, cleanTitle("$title 汉化版"))
            assertEquals(title, cleanTitle(title))
        }
        listOf(
            "(PC) (P)lanets", "(A) (P)lanets", "(A)(P)lanets", "[160729] (P)lanets", "(P)lanets 漢化版",
            "(P)lanets_Trial", "(P)lanets (v1.0)", "(P)lanets（v1.0）", "(P)lanets) x", "（18禁ゲーム）(P)lanets",
        ).forEach { title ->
            assertEquals(title, "(P)lanets", cleanTitle(title))
        }
        assertEquals("（Trial）s of Love", cleanTitle("(PC) （Trial）s of Love"))
        assertEquals("(K)NoW NAME", cleanTitle("(K)NoW_NAME 汉化版"))
        // 只有开头的算标题，其余照常截断
        assertEquals("Story of", cleanTitle("Story of (P)lanets"))
        assertEquals("A", cleanTitle("A(あ) (P)lanets"))
        assertEquals("(Re)birth of", cleanTitle("(Re)birth of (P)lanets"))
    }

    @Test
    fun keepsOriginalWhenOnlyVersionIsLeftAfterTags() {
        // 标题本身在括号里时，不能拿剩下的版本号去搜
        listOf(
            "(euphoria) v1.0", "(euphoria) v1.0a", "（アマツツミ）Ver1.02", "(euphoria) Version 2",
            "(euphoria) - v1.0", "(euphoria) ~ Ver.1.02a ~", "(euphoria) v1.0 -", "(euphoria) 1.0b2", "(PC) 428",
            "(サクラノ詩) DL版", "[汉化](アマツツミ)v1.0", "(PC) ～(仮)彼女～", "Complete (C) 2",
            "(euphoria) v1.0 - v1.1", "(euphoria) v1.0 - v2.0", "(euphoria) v1.0rc1", "(euphoria) v1.0 RC 1", "(euphoria) v1.0beta",
            "(euphoria) v1.0a2b", "(euphoria) v2a", "(euphoria) rev1.0", "(euphoria) Build 2", "(euphoria) 1.0 alpha", "(euphoria) Beta 2",
            "(euphoria) v1.0fix", "(euphoria) v1.0 final", "(euphoria) v1.0 rev", "(euphoria) v1.0 build", "(euphoria) v1.0 demo",
            "(euphoria) v1.0 hotfix", "(euphoria) update 1.02", "(euphoria) v1.0 简体中文版", "(euphoria) v１.０", "(euphoria) v1.0 - １beta", "(euphoria) v１a",
            "(euphoria) １beta", "(euphoria) １.０a",
            // 分不清是标题还是版本号，与 (euphoria) v2 一样用原文
            "(PC) V2",
        ).forEach { title ->
            assertEquals(title, cleanTitle(title))
        }
        // 没有开头标签时，数字标题照常
        assertEquals("428", cleanTitle("[160729] 428"))
        assertEquals("アマツツミ", cleanTitle("(PC) アマツツミ"))
        assertEquals("V.G.", cleanTitle("(PC) V.G."))
        // 单个字母、没有数字的「V」「Ver」都可能是标题
        listOf(
            "A", "V", "Ver", "V.", "-A-", "3 A", "v1.0 A", "1 v", "3D", "2B", "3D 2B", "1.0あ", "v1.0ab", "v1.0é", "Beta", "Rev", "Build", "1.A", "1. 2A", "1 2A", "123A", "v1.0İa", "V Final 2", "v1.0-b", "rc1b", "１.A",
        ).forEach { title ->
            assertEquals(title, cleanTitle("(PC) $title"))
        }
        val long = "1".repeat(100_000) + "あ"
        assertEquals(long, cleanTitle("(PC) $long"))
    }

    @Test
    fun keepsOriginalWhenOnlyVersionOrPunctuationIsLeftWithoutLeadingTags() {
        listOf(
            "[euphoria] v1.0", "[euphoria] v10.02", "[euphoria] V 1.0", "[euphoria] v１.０", "【アマツツミ】Ver.1.02a", "[Group] - v1.0", "[Group] Version 2", "v1.0 (euphoria)", "v1.0（アマツツミ）",
            "～(仮)彼女～", "- (v1.0)", "[tag]...", "[tag]",
        ).forEach { title ->
            assertEquals(title, cleanTitle(title))
        }
        // 只剩数字、没有 v 前缀或不全是版本号时照常
        listOf("428", "1.0b2", "Beta 2", "v1.0 A", "V.G.", "Vampire 2", "2 v1", "①", "é", "V2", "v 2", "v1. 0", "Ver", "Vera 1", "1.0 v1.0", "v1.0İa").forEach { title ->
            assertEquals(title, cleanTitle("[160729] $title"))
        }
        // 没有括号就没有丢掉标题
        assertEquals("v1.0", cleanTitle("v1.0 汉化版"))
        assertEquals("v1.0", cleanTitle("v1.0】"))
        // 「V13」可能是标题
        assertEquals("V13", cleanTitle("V13【汉化】"))
        assertEquals("V3", cleanTitle("V3 (PC)"))
        assertEquals("V2-3", cleanTitle("V2-3【汉化】"))
        assertEquals("v1.0", cleanTitle("v1.0"))
    }

    @Test
    fun normalizesBlanksAndInvisibleCharacters() {
        assertEquals("Game Title", cleanTitle("（PC）Game\u3000[tag]\u3000Title"))
        assertEquals("Game Title", cleanTitle("Game\u00A0\u3000\tTitle"))
        assertEquals("Game Title", cleanTitle("Game\u0085\u001CTitle"))
        assertEquals("Game", cleanTitle("Game (v1.0)\nExtra"))
        assertEquals("Game", cleanTitle("[a\nb]Game"))
        assertEquals("Game", cleanTitle("\uFEFF(PC) Game"))
        assertEquals("Game", cleanTitle("\u200B(PC)\u200B Ga\u200Bme\u200B"))
        assertEquals("Game", cleanTitle("\u2060Ga\u00ADme"))
        assertEquals("(PC) (x64)", cleanTitle("(PC) \u200B (x64)"))
        // 调用方只判断空白，不能把不可见字符当搜索词
        assertEquals("", cleanTitle("\uFEFF"))
        assertEquals("", cleanTitle(" \u3000 "))
        assertEquals("(PC) (x64)", cleanTitle("\uFEFF(PC)\u3000(x64) "))
    }

    @Test
    fun handlesUnbalancedSquareBrackets() {
        assertEquals("Game", cleanTitle("[[a]Game"))
        assertEquals("Game Title", cleanTitle("[a]Game[b]Title"))
        assertEquals("Game Title", cleanTitle("【a】Game【b】Title"))
        assertEquals("Game", cleanTitle("[a【b]Game"))
        assertEquals("b Game", cleanTitle("[a]b】Game"))
        assertEquals("a Game", cleanTitle("[a【x】Game"))
        assertEquals("a Game", cleanTitle("【a[x]Game"))
        assertEquals("Game a", cleanTitle("Game]【a"))
    }

    // 每个左括号都找到末尾是平方级，三百万个会超过这个时限，正常不到 1 秒
    @Test(timeout = 10_000)
    fun handlesManyUnclosedSquareBrackets() {
        listOf("[", "【").forEach { assertEquals("Game", cleanTitle(it.repeat(3_000_000) + "Game")) }
    }

    @Test
    fun handlesUnbalancedNestedAndManyParentheses() {
        assertEquals("(PC (x64) Game", cleanTitle("(PC (x64) Game"))
        assertEquals("(PC))Game", cleanTitle("(PC))Game"))
        assertEquals("（PC（x64）Game", cleanTitle("（PC（x64）Game"))
        assertEquals("（PC））Game", cleanTitle("（PC））Game"))
        assertEquals("Game", cleanTitle("(a)".repeat(7) + " (b) Game"))
        // 超过 8 个的部分不再当标签，从那里截断后没有内容，用原文
        val nine = "(あ)".repeat(9) + " Game"
        assertEquals(nine, cleanTitle(nine))
        val many = "()".repeat(20_000) + "Game"
        assertEquals(many, cleanTitle(many))
    }

    @Test
    fun cutsFromFirstNonLeadingParenthesis() {
        assertEquals("Game", cleanTitle("Game (v1.0) extra"))
        assertEquals("Game", cleanTitle("Game（v1.0）"))
        assertEquals("Game", cleanTitle("(PC) Game (v1.0)"))
    }

    @Test
    fun keepsOriginalWhenNothingIsLeft() {
        assertEquals("(PC)", cleanTitle("(PC)"))
        assertEquals("(PC) (v1.0)", cleanTitle(" (PC) (v1.0) "))
        assertEquals("(PC Game", cleanTitle("(PC Game"))
        assertEquals("(PC (x64)) Game", cleanTitle("(PC (x64)) Game"))
        assertEquals("体験版", cleanTitle("体験版"))
    }

    @Test
    fun stripsEditionSuffixesCompletely() {
        listOf(
            "汉化", "汉化版", "漢化", "漢化版", "汉化硬盘版", "硬盘版",
            "中文版", "简体中文版", "繁体中文版", "繁體中文版", "官方中文", "官方中文版", "官方中文化", "官方中文化版", "日文版", "体验版", "体験版", "DL版", "dl版",
            "硬盘汉化版", "硬盘漢化版",
        ).forEach { suffix ->
            assertEquals(suffix, "euphoria", cleanTitle("euphoria $suffix"))
        }
    }

    @Test
    fun keepsTitleWordsContainingEditionCharacters() {
        listOf("痴漢化計画", "痴漢化版", "痴漢化版 ゲーム", "痴汉化计划", "痴汉化版").forEach { title ->
            assertEquals(title, cleanTitle(title))
        }
        assertEquals("硬盘 ゲーム", cleanTitle("硬盘 ゲーム"))
    }

    @Test
    fun treatsUnderscoreAsSeparator() {
        assertEquals("Game", cleanTitle("Game_Trial"))
        assertEquals("Game", cleanTitle("Game_PATCH"))
        assertEquals("アマツツミ", cleanTitle("(18禁ゲーム)_アマツツミ_汉化版"))
        assertEquals("アマツツミ", cleanTitle("_(PC)_アマツツミ"))
        // 已知取舍：与「Trial and Error」一致，Trial 当版本词去掉
        assertEquals("and Error", cleanTitle("Trial_and_Error"))
    }

    @Test
    fun cleaningTwiceChangesNothing() {
        // 批量刮削先清理一次，来源的 searchCandidates 会再清理一次
        listOf(
            "(18禁ゲーム) [100625] えろげー！ (file+rr3)",
            "汉化(PC) Game",
            "(A) (P)lanets",
            "(P)lanets (v1.0)",
            "(K)NoW_NAME 汉化版",
            "[euphoria] v1.0",
            "\uFEFF(PC)\u3000(x64)",
            "Game_Trial",
            "(PC)",
            "euphoria 汉化硬盘版",
            "Game 体验版Patch",
            "Game汉化Trial",
            "\u001C(PC) Game",
            "Game Trial)a Patch",
            "(euphoria) v1.0",
        ).forEach { title ->
            val once = cleanTitle(title)
            assertEquals(title, once, cleanTitle(once))
        }
    }
}
