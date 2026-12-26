import SwiftUI

// Theory tab (book icon): course picker, then the chapter list of a course, then the reader.

// Shown on a failed request: a short text and a retry button, never a blank screen.
struct TheoryErrorView: View {
    let message: String
    let retry: () -> Void

    var body: some View {
        VStack(spacing: 14) {
            Text(message)
                .font(AppFont.inter(15, weight: .semibold))
                .foregroundStyle(Palette.red)
                .multilineTextAlignment(.center)
            Button(L("theory.retry"), action: retry)
                .buttonStyle(Button3DStyle(tone: .ghost))
                .padding(.horizontal, 40)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 24)
    }
}

// The Theory tab root: one card per course (only Java for now).
struct TheoryTab: View {
    @EnvironmentObject private var session: SessionStore
    @State private var path = NavigationPath()
    @State private var courses: [TheoryCourse] = []
    @State private var loading = true
    @State private var loadFailed = false

    var body: some View {
        NavigationStack(path: $path) {
            ZStack {
                Palette.bg.ignoresSafeArea()
                ScrollView {
                    VStack(alignment: .leading, spacing: 16) {
                        Text(L("theory.title"))
                            .font(AppFont.inter(24, weight: .heavy))
                            .foregroundStyle(Palette.text)
                        Text(L("theory.pickCourse"))
                            .font(AppFont.inter(15, weight: .semibold))
                            .foregroundStyle(Palette.muted)
                        if loadFailed {
                            TheoryErrorView(message: L("theory.loadError")) {
                                Task { await loadCourses() }
                            }
                        } else if loading {
                            ProgressView()
                                .frame(maxWidth: .infinity)
                                .padding(.top, 24)
                        } else {
                            ForEach(courses) { course in
                                NavigationLink(value: TheoryCourseRoute(slug: course.slug, title: course.title)) {
                                    courseCard(course)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                    .padding(.horizontal, 20)
                    .padding(.top, 8)
                }
            }
            .toolbar(.hidden, for: .navigationBar)
            .navigationDestination(for: TheoryCourseRoute.self) { route in
                TheoryCourseScreen(route: route)
            }
            .navigationDestination(for: TheoryChapterRoute.self) { route in
                TheoryChapterScreen(course: route.course, slug: route.slug, anchor: route.anchor)
            }
            .environment(\.openTheoryChapter) { route in
                path.append(route)
            }
        }
        .task { await loadCourses() }
    }

    private func courseCard(_ course: TheoryCourse) -> some View {
        HStack(spacing: 14) {
            Image(systemName: "book.fill")
                .font(.system(size: 20, weight: .bold))
                .foregroundStyle(Palette.tealInk)
                .frame(width: 44, height: 44)
                .background(RoundedRectangle(cornerRadius: 12).fill(Palette.teal))
            Text(course.title)
                .font(AppFont.inter(18, weight: .semibold))
                .foregroundStyle(Palette.text)
            Spacer()
            Image(systemName: "chevron.right")
                .font(.system(size: 14, weight: .bold))
                .foregroundStyle(Palette.muted)
        }
        .card()
    }

    private func loadCourses() async {
        loading = true
        loadFailed = false
        do {
            courses = try await TheoryAPI.courses(session.api)
        } catch {
            loadFailed = true
        }
        loading = false
    }
}

// Chapter list of one course, with the question count of each chapter.
struct TheoryCourseScreen: View {
    let route: TheoryCourseRoute
    @EnvironmentObject private var session: SessionStore
    @State private var chapters: [TheoryChapterSummary] = []
    @State private var loading = true
    @State private var loadFailed = false
    @State private var notFound = false

    var body: some View {
        ZStack {
            Palette.bg.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    if notFound {
                        Text(L("theory.notFound"))
                            .font(AppFont.inter(15, weight: .semibold))
                            .foregroundStyle(Palette.muted)
                    } else if loadFailed {
                        TheoryErrorView(message: L("theory.loadError")) {
                            Task { await load() }
                        }
                    } else if loading {
                        ProgressView()
                            .frame(maxWidth: .infinity)
                            .padding(.top, 24)
                    } else if chapters.isEmpty {
                        Text(L("theory.empty"))
                            .font(AppFont.inter(15, weight: .semibold))
                            .foregroundStyle(Palette.muted)
                    } else {
                        ForEach(chapters) { chapter in
                            NavigationLink(value: TheoryChapterRoute(course: route.slug, slug: chapter.slug, anchor: nil)) {
                                chapterRow(chapter)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .padding(20)
            }
        }
        .navigationTitle(route.title)
        .navigationBarTitleDisplayMode(.inline)
        .toolbarBackground(Palette.bg, for: .navigationBar)
        .toolbarBackground(.visible, for: .navigationBar)
        .task { await load() }
    }

    private func chapterRow(_ chapter: TheoryChapterSummary) -> some View {
        HStack(spacing: 12) {
            VStack(alignment: .leading, spacing: 4) {
                Text(chapter.title)
                    .font(AppFont.inter(17, weight: .semibold))
                    .foregroundStyle(Palette.text)
                    .multilineTextAlignment(.leading)
                Text(L("theory.questionCount", ["n": chapter.questionCount]))
                    .font(AppFont.inter(13, weight: .semibold))
                    .foregroundStyle(Palette.muted)
            }
            Spacer()
            Image(systemName: "chevron.right")
                .font(.system(size: 14, weight: .bold))
                .foregroundStyle(Palette.muted)
        }
        .card()
    }

    private func load() async {
        loading = true
        loadFailed = false
        notFound = false
        do {
            chapters = try await TheoryAPI.chapters(session.api, course: route.slug)
        } catch APIError.http(let status, _) where status == 404 {
            notFound = true
        } catch {
            loadFailed = true
        }
        loading = false
    }
}

// A word tapped in the reader and its Russian translation (the bubble).
struct WordBubble: Equatable {
    let word: String
    let translation: String
    // Address of the link the word sits in, if any; the bubble then offers to follow it.
    var link: URL? = nil
}

// Reader of one chapter. Chapter links open another chapter; anchors scroll to their heading; a tapped word
// shows its translation in a bubble at the bottom. Images load from the public endpoint of the course.
struct TheoryChapterScreen: View {
    let course: String
    let slug: String
    let anchor: String?

    @EnvironmentObject private var session: SessionStore
    @ObservedObject private var glossaries = TheoryGlossaryCache.shared
    @Environment(\.openTheoryChapter) private var openChapter
    // The system opener: read here, outside the reader's own openURL override below.
    @Environment(\.openURL) private var openURL

    @State private var chapter: TheoryChapter?
    @State private var loadFailed = false
    @State private var notFound = false
    @State private var bubble: WordBubble?
    @State private var scrollTarget: String?
    @State private var openingAnchorDone = false

    var body: some View {
        let glossary = glossaries.translations(for: course)
        ZStack {
            Palette.bg.ignoresSafeArea()
            content(glossary: glossary)
        }
        // The bubble is a bottom-aligned overlay that holds only the card, so the transition moves the card and
        // taps outside the card still reach the text. The spinner and the messages stay centred in the ZStack.
        .overlay(alignment: .bottom) {
            if let bubble {
                WordBubbleCard(bubble: bubble) { url in openLink(url) }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 12)
                    .onTapGesture { self.bubble = nil }
                    .transition(.move(edge: .bottom).combined(with: .opacity))
            }
        }
        .navigationTitle(chapter?.title ?? "")
        .navigationBarTitleDisplayMode(.inline)
        .toolbarBackground(Palette.bg, for: .navigationBar)
        .toolbarBackground(.visible, for: .navigationBar)
        .environment(\.openURL, OpenURLAction { url in handle(url) })
        .task(id: "\(course)/\(slug)") { await load() }
        .task(id: course) { await TheoryGlossaryCache.shared.load(course: course, api: session.api) }
    }

    @ViewBuilder
    private func content(glossary: [String: String]) -> some View {
        if let chapter {
            ScrollViewReader { proxy in
                ScrollView {
                    // Equatable: a tap (bubble, scroll target) does not rebuild the text of every block.
                    TheoryBlocksView(chapter: chapter, course: course, glossary: glossary)
                        .equatable()
                }
                .task(id: chapter.slug) {
                    // Opened from an anchor link: wait for the layout, then scroll to the heading. Only once per screen,
                    // so coming back from a pushed chapter does not jump to the opening anchor again.
                    guard !openingAnchorDone, let anchor, let index = blockIndex(anchor) else { return }
                    openingAnchorDone = true
                    try? await Task.sleep(for: .milliseconds(250))
                    proxy.scrollTo("b\(index)", anchor: .top)
                }
                .onChange(of: scrollTarget) { _, target in
                    guard let target else { return }
                    withAnimation { proxy.scrollTo(target, anchor: .top) }
                    // Reset, so tapping the same in-page link again scrolls once more.
                    scrollTarget = nil
                }
            }
        } else if notFound {
            Text(L("theory.notFound"))
                .font(AppFont.inter(15, weight: .semibold))
                .foregroundStyle(Palette.muted)
        } else if loadFailed {
            TheoryErrorView(message: L("theory.loadError")) {
                Task { await load() }
            }
            .padding(20)
        } else {
            ProgressView()
        }
    }

    private func load() async {
        loadFailed = false
        notFound = false
        do {
            chapter = try await TheoryAPI.chapter(session.api, course: course, slug: slug)
        } catch APIError.http(let status, _) where status == 404 {
            notFound = true
        } catch {
            loadFailed = true
        }
    }

    // Index of the block that holds the heading with this anchor, or nil.
    private func blockIndex(_ name: String) -> Int? {
        chapter?.blocks.firstIndex { $0.type == "heading" && $0.id == name }
    }

    // Follows a link from the word bubble: chapter and anchor links inside the reader, web links in the browser.
    private func openLink(_ url: URL) {
        withAnimation { bubble = nil }
        if url.scheme == TheoryText.scheme {
            _ = handle(url)
        } else if TheoryText.canFollow(url) {
            openURL(url)
        }
    }

    private func handle(_ url: URL) -> OpenURLAction.Result {
        guard url.scheme == TheoryText.scheme else { return .systemAction }
        let items = URLComponents(url: url, resolvingAgainstBaseURL: false)?.queryItems ?? []
        func value(_ name: String) -> String? {
            items.first { $0.name == name }?.value
        }
        switch url.host {
        case "word":
            guard let key = value("k") else { break }
            let translations = TheoryGlossaryCache.shared.translations(for: course)
            guard let translation = translations[key] else { break }
            let link = value("l").flatMap { URL(string: $0) }
            withAnimation {
                // A second tap on the same word with the same link closes the bubble.
                let same = bubble?.word == key && bubble?.link == link
                bubble = same ? nil : WordBubble(word: key, translation: translation, link: link)
            }
        case "chapter":
            let target = value("c")
            let headingName = value("a")
            if target == nil || target == slug {
                if let headingName, let index = blockIndex(headingName) {
                    scrollTarget = "b\(index)"
                }
            } else if let target {
                openChapter(TheoryChapterRoute(course: course, slug: target, anchor: headingName))
            }
        default:
            break
        }
        return .handled
    }
}

// The blocks of one chapter, a non-lazy column so that scrollTo by anchor is exact. It is Equatable and compares
// only the chapter, the course and whether the glossary is loaded, so the reader's tap state does not rebuild it.
// The glossary dictionary itself is not compared: it is loaded once per course, and "loaded" is the change that matters.
struct TheoryBlocksView: View, Equatable {
    let chapter: TheoryChapter
    let course: String
    let glossary: [String: String]

    static func == (lhs: TheoryBlocksView, rhs: TheoryBlocksView) -> Bool {
        lhs.chapter.slug == rhs.chapter.slug && lhs.course == rhs.course && lhs.glossary.isEmpty == rhs.glossary.isEmpty
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            ForEach(Array(chapter.blocks.enumerated()), id: \.offset) { index, block in
                TheoryBlockView(block: block, course: course, glossary: glossary)
                    .id("b\(index)")
            }
        }
        .padding(20)
        .padding(.bottom, 90)
        // Link runs take the tint, so the tappable words would be painted like links. Text colour keeps
        // them looking like the rest of the app; the underline still marks them as tappable.
        .tint(Palette.text)
    }
}

// One block of the chapter. Text is English with tappable words; code and tables keep their own look.
struct TheoryBlockView: View {
    let block: TheoryBlock
    let course: String
    let glossary: [String: String]

    @EnvironmentObject private var session: SessionStore

    var body: some View {
        switch block.type {
        case "heading": heading
        case "paragraph": paragraph
        case "list": list
        case "code": code
        case "table": table
        case "image": image
        case "quote": quote
        case "rule": rule
        default: EmptyView()
        }
    }

    private func rich(_ inlines: [TheoryInline]?, _ style: TheoryStyle) -> Text {
        Text(TheoryText.attributed(inlines ?? [], style: style, glossary: glossary))
    }

    private var heading: some View {
        let level = min(max(block.level ?? 2, 1), 4)
        let sizes: [CGFloat] = [30, 26, 21, 18]
        return rich(block.inlines, TheoryStyle(size: sizes[level - 1], weight: level <= 2 ? .heavy : .bold))
            .padding(.top, level <= 2 ? 10 : 4)
            .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var paragraph: some View {
        rich(block.inlines, TheoryStyle())
            .lineSpacing(5)
            .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var list: some View {
        let items = block.items ?? []
        let markers = listMarkers(items)
        return VStack(alignment: .leading, spacing: 6) {
            ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                HStack(alignment: .firstTextBaseline, spacing: 8) {
                    Text(markers[index])
                        .font(AppFont.inter(16, weight: .semibold))
                        .foregroundStyle(Palette.muted)
                        .frame(minWidth: 22, alignment: .trailing)
                    rich(item.inlines, TheoryStyle())
                        .fixedSize(horizontal: false, vertical: true)
                }
                .padding(.leading, CGFloat(item.depth) * 18)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
    }

    // Bullets for unordered lists; numbers for the top level of ordered lists, dashes for nested items.
    private func listMarkers(_ items: [TheoryListItem]) -> [String] {
        var number = 0
        return items.map { (item: TheoryListItem) -> String in
            guard block.ordered == true else { return item.depth == 0 ? "•" : "–" }
            if item.depth == 0 {
                number += 1
                return "\(number)."
            }
            return "–"
        }
    }

    private var code: some View {
        VStack(alignment: .leading, spacing: 0) {
            if let language = block.language, !language.isEmpty {
                Text(language.uppercased())
                    .font(AppFont.inter(11, weight: .bold))
                    .foregroundStyle(Palette.muted)
                    .padding(.horizontal, 14)
                    .padding(.top, 10)
            }
            ScrollView(.horizontal, showsIndicators: true) {
                Text(TheoryCodeHighlight.attributed(block.text ?? "", language: block.language ?? "", size: 14))
                    .fixedSize(horizontal: true, vertical: false)
                    .padding(14)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 12).fill(Color(hex: 0x0A0F14)))
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Palette.line, lineWidth: 1))
    }

    private var table: some View {
        let head = block.head ?? []
        let rows = block.rows ?? []
        return ScrollView(.horizontal, showsIndicators: true) {
            Grid(alignment: .leading, horizontalSpacing: 0, verticalSpacing: 0) {
                if !head.isEmpty {
                    GridRow {
                        ForEach(Array(head.enumerated()), id: \.offset) { _, cell in
                            cellView(cell, header: true)
                        }
                    }
                }
                ForEach(Array(rows.enumerated()), id: \.offset) { _, row in
                    GridRow {
                        ForEach(Array(row.enumerated()), id: \.offset) { _, cell in
                            cellView(cell, header: false)
                        }
                    }
                }
            }
            .overlay(Rectangle().stroke(Palette.line, lineWidth: 1))
        }
    }

    // A cell wraps only between words of at most 20 characters, so a word is never split across lines. A cell with a
    // longer word (or no spaces) is not wrapped: the cell grows and the table scrolls sideways in its box.
    private func cellView(_ cell: [TheoryInline], header: Bool) -> some View {
        let text = rich(cell, TheoryStyle(size: 15, weight: header ? .bold : .regular))
        let longestWord = TheoryText.plain(cell).split(whereSeparator: \.isWhitespace).map(\.count).max() ?? 0
        return Group {
            if longestWord > 20 {
                text.fixedSize(horizontal: true, vertical: false)
                    .frame(minWidth: 90, alignment: .leading)
            } else {
                text.frame(minWidth: 90, maxWidth: 260, alignment: .leading)
            }
        }
        .padding(8)
            // Fills the column, so a short cell gets the same background and border as a wide one.
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(header ? Palette.surface2 : Palette.surface)
            .overlay(Rectangle().stroke(Palette.line, lineWidth: 0.5))
    }

    private var image: some View {
        VStack(alignment: .leading, spacing: 4) {
            if let url = imageURL {
                TheoryImage(url: url, api: session.api)
            }
            if let alt = block.alt, !alt.isEmpty {
                Text(alt)
                    .font(AppFont.inter(13, weight: .semibold))
                    .foregroundStyle(Palette.muted)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    // The image endpoint is public, so no token is sent: api base + api/theory/{course}/ + src.
    private var imageURL: URL? {
        guard let src = block.src,
              let encoded = src.addingPercentEncoding(withAllowedCharacters: .urlPathAllowed) else { return nil }
        return session.api.pageURL("api/theory/\(TheoryAPI.segment(course))/\(encoded)")
    }

    private var quote: some View {
        HStack(alignment: .top, spacing: 12) {
            Rectangle()
                .fill(Palette.teal)
                .frame(width: 4)
            rich(block.inlines, TheoryStyle(color: Palette.muted, italic: true))
                .frame(maxWidth: .infinity, alignment: .leading)
        }
        .fixedSize(horizontal: false, vertical: true)
    }

    private var rule: some View {
        Rectangle()
            .fill(Palette.line)
            .frame(height: 1)
            .padding(.vertical, 6)
    }
}

// Picture of an image block. It is loaded through APIClient, not AsyncImage, because AsyncImage cannot send the
// ngrok-skip-browser-warning header, and a free tunnel would answer with its HTML warning page instead.
struct TheoryImage: View {
    let url: URL
    let api: APIClient

    @State private var picture: UIImage?
    @State private var failed = false

    var body: some View {
        Group {
            if let picture {
                Image(uiImage: picture)
                    .resizable()
                    .scaledToFit()
                    .frame(maxWidth: .infinity)
            } else if failed {
                Text(L("theory.imageError"))
                    .font(AppFont.inter(13, weight: .semibold))
                    .foregroundStyle(Palette.red)
            } else {
                ProgressView()
                    .frame(maxWidth: .infinity, minHeight: 80)
            }
        }
        .task(id: url) { await load() }
    }

    private func load() async {
        picture = nil
        failed = false
        do {
            let data = try await api.data(from: url)
            guard let image = UIImage(data: data) else {
                failed = true
                return
            }
            picture = image
        } catch {
            // A cancelled load (the block scrolled away or the screen closed) is not a failure.
            if !Task.isCancelled { failed = true }
        }
    }
}

// Bubble with the translation of the tapped word: the same teal text as TappableText.
struct WordBubbleCard: View {
    let bubble: WordBubble
    let openLink: (URL) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(bubble.word)
                .font(AppFont.inter(13, weight: .bold))
                .foregroundStyle(Palette.muted)
            Text(bubble.translation)
                .font(AppFont.inter(18, weight: .semibold))
                .foregroundStyle(Palette.teal)
            if let link = bubble.link, TheoryText.canFollow(link) {
                Button(L("theory.openLink")) { openLink(link) }
                    .buttonStyle(.plain)
                    .font(AppFont.inter(15, weight: .bold))
                    .foregroundStyle(Palette.teal)
                    .padding(.top, 6)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .card(padding: 14)
    }
}
