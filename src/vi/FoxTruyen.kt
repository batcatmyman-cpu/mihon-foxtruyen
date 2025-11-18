package eu.kanade.tachiyomi.extension.vi.foxtruyen

import eu.kanade.tachiyomi.source.model.*
import eu.kanade.tachiyomi.source.online.ParsedHttpSource
import okhttp3.Request
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

class FoxTruyen : ParsedHttpSource() {

    override val name = "FoxTruyen"
    override val baseUrl = "https://foxtruyen.com"
    override val lang = "vi"
    override val supportsLatest = true

    // 🟢 Truyện phổ biến
    override fun popularMangaRequest(page: Int): Request {
        return GET("$baseUrl/truyen-hot?page=$page", headers)
    }

    override fun popularMangaSelector() = "div.truyen-item"
    override fun popularMangaFromElement(element: Element): SManga {
        val manga = SManga.create()
        manga.title = element.select("h3.title").text()
        manga.url = element.select("a").attr("href")
        manga.thumbnail_url = element.select("img").attr("src")
        return manga
    }

    override fun popularMangaNextPageSelector() = "a.next"

    // 🟢 Truyện mới cập nhật
    override fun latestUpdatesRequest(page: Int): Request {
        return GET("$baseUrl/truyen-moi?page=$page", headers)
    }

    override fun latestUpdatesSelector() = "div.truyen-item"
    override fun latestUpdatesFromElement(element: Element): SManga = popularMangaFromElement(element)
    override fun latestUpdatesNextPageSelector() = "a.next"

    // 🟢 Tìm kiếm
    override fun searchMangaRequest(page: Int, query: String, filters: FilterList): Request {
        return GET("$baseUrl/tim-kiem?keyword=$query&page=$page", headers)
    }

    override fun searchMangaSelector() = "div.truyen-item"
    override fun searchMangaFromElement(element: Element): SManga = popularMangaFromElement(element)
    override fun searchMangaNextPageSelector() = "a.next"

    // 🟢 Danh sách chapter
    override fun chapterListSelector() = "ul.chapter-list li a"
    override fun chapterFromElement(element: Element): SChapter {
        val chapter = SChapter.create()
        chapter.name = element.text()
        chapter.url = element.attr("href")
        return chapter
    }

    // 🟢 Nội dung trang truyện
    override fun pageListParse(document: Document): List<Page> {
        return document.select("div.page-chapter img").mapIndexed { i, el ->
            Page(i, "", el.attr("src"))
        }
    }

    override fun imageUrlParse(document: Document): String {
        return document.select("div.page-chapter img").first()!!.attr("src")
    }
}
