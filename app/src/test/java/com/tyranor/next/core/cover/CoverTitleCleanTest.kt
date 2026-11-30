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
    }

    @Test
    fun keepsParenthesizedLettersThatBelongToTheTitle() {
        listOf(
            "(P)lanets - the life of normalcy has ended!",
            "（P）lanets", "(P）lanets", "（P)lanets",
            "(Im)possible", "(Re)birth", "(Un)Happy Ending", "(K)NoW_NAME",
            "(Patch)work", "（Trial）s of Love", "(complete)ly mine", "(Trial)Story",
        ).forEach { title ->
            assertEquals(title, title, cleanTitle(title))
        }
    }

    @Test
    fun keepsOriginalWhenOnlyVersionIsLeftAfterTags() {
        // 标题本身在括号里时，不能拿剩下的版本号去搜
        listOf(
            "(euphoria) v1.0", "(euphoria) v1.0a", "（アマツツミ）Ver1.02", "(euphoria) Version 2",
            "(euphoria) - v1.0", "(euphoria) ~ Ver.1.02a ~", "(euphoria) v1.0 -", "(euphoria) 1.0b2", "(PC) 428",
            "(サクラノ詩) DL版", "[汉化](アマツツミ)v1.0", "(PC) ～(仮)彼女～", "Complete (C) 2",
        ).forEach { title ->
            assertEquals(title, title, cleanTitle(title))
        }
        // 没有开头标签时，数字标题照常
        assertEquals("428", cleanTitle("[160729] 428"))
        assertEquals("アマツツミ", cleanTitle("(PC) アマツツミ"))
        assertEquals("V.G.", cleanTitle("(PC) V.G."))
        // 单个字母、没有数字的「V」「Ver」都可能是标题
        listOf("A", "V", "Ver", "V.", "-A-", "3 A", "v1.0 A", "1 v").forEach { title ->
            assertEquals(title, title, cleanTitle("(PC) $title"))
        }
        val long = "1".repeat(100_000) + "あ"
        assertEquals(long, cleanTitle("(PC) $long"))
    }

    @Test
    fun handlesUnbalancedNestedAndManyParentheses() {
        assertEquals("(PC (x64) Game", cleanTitle("(PC (x64) Game"))
        assertEquals("(PC))Game", cleanTitle("(PC))Game"))
        assertEquals("（PC（x64）Game", cleanTitle("（PC（x64）Game"))
        assertEquals("（PC））Game", cleanTitle("（PC））Game"))
        assertEquals("Game", cleanTitle("(a)".repeat(7) + " (b) Game"))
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
            "中文版", "官方中文", "官方中文版", "官方中文化", "官方中文化版", "日文版", "体验版", "体験版", "DL版",
        ).forEach { suffix ->
            assertEquals(suffix, "euphoria", cleanTitle("euphoria $suffix"))
        }
    }

    @Test
    fun keepsTitleWordsContainingEditionCharacters() {
        assertEquals("痴漢化計画", cleanTitle("痴漢化計画"))
    }

    @Test
    fun treatsUnderscoreAsSeparator() {
        assertEquals("Game", cleanTitle("Game_Trial"))
        assertEquals("Game", cleanTitle("Game_PATCH"))
        assertEquals("アマツツミ", cleanTitle("(18禁ゲーム)_アマツツミ_汉化版"))
        assertEquals("アマツツミ", cleanTitle("_(PC)_アマツツミ"))
    }

    @Test
    fun cleaningTwiceChangesNothing() {
        // 批量刮削先清理一次，来源的 searchCandidates 会再清理一次
        listOf(
            "(18禁ゲーム) [100625] えろげー！ (file+rr3)",
            "汉化(PC) Game",
            "(A) (P)lanets",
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
