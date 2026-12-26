import SwiftUI

// Theory reader: the models of the /api/theory contract, the requests, the in-memory glossary cache and the
// builder that turns inline tokens into one AttributedString. Words with a glossary entry become links with
// the itlingo-theory://word scheme; the reader view catches them with openURL and shows the translation.

// MARK: - Response shapes

struct TheoryCourse: Decodable, Identifiable, Hashable {
    let slug: String
    let title: String
    var id: String { slug }
}

struct TheoryChapterSummary: Decodable, Identifiable, Hashable {
    let slug: String
    let title: String
    let questionCount: Int
    var id: String { slug }
}

struct TheoryChapter: Decodable {
    let slug: String
    let title: String
    let blocks: [TheoryBlock]
}

// One block of the chapter. Only the fields of its type are filled; unknown types render nothing.
struct TheoryBlock: Decodable {
    let type: String
    let level: Int?
    let id: String?
    let inlines: [TheoryInline]?
    let ordered: Bool?
    let items: [TheoryListItem]?
    let language: String?
    let text: String?
    let head: [[TheoryInline]]?
    let rows: [[[TheoryInline]]]?
    let src: String?
    let alt: String?
}

struct TheoryListItem: Decodable {
    let depth: Int
    let inlines: [TheoryInline]
}

// One inline token. Types: word, text, code, strong, em, link, br.
struct TheoryInline: Decodable {
    let type: String
    let text: String?
    let key: String?
    let inlines: [TheoryInline]?
    let chapter: String?
    let anchor: String?
    let href: String?
}

// MARK: - Routes

struct TheoryCourseRoute: Hashable {
    let slug: String
    let title: String
}

struct TheoryChapterRoute: Hashable {
    let course: String
    let slug: String
    let anchor: String?
}

// Pushes a chapter from inside the reader (a chapter link). Set by TheoryTab on its stack.
private struct OpenTheoryChapterKey: EnvironmentKey {
    static let defaultValue: (TheoryChapterRoute) -> Void = { _ in }
}

extension EnvironmentValues {
    var openTheoryChapter: (TheoryChapterRoute) -> Void {
        get { self[OpenTheoryChapterKey.self] }
        set { self[OpenTheoryChapterKey.self] = newValue }
    }
}

// MARK: - Requests

enum TheoryAPI {
    static func courses(_ api: APIClient) async throws -> [TheoryCourse] {
        try await api.get([TheoryCourse].self, "api/theory/courses")
    }

    static func chapters(_ api: APIClient, course: String) async throws -> [TheoryChapterSummary] {
        try await api.get([TheoryChapterSummary].self, "api/theory/\(segment(course))/chapters")
    }

    static func chapter(_ api: APIClient, course: String, slug: String) async throws -> TheoryChapter {
        try await api.get(TheoryChapter.self, "api/theory/\(segment(course))/chapters/\(segment(slug))")
    }

    // One path segment with its special characters percent-encoded, so a slug cannot change the path.
    static func segment(_ value: String) -> String {
        value.addingPercentEncoding(withAllowedCharacters: .urlPathAllowed) ?? value
    }
}

// Glossary of each course (English word -> Russian), loaded once per course and kept until the app quits.
// A failed load is not remembered, so the next opening of a chapter tries again; meanwhile the words stay plain.
@MainActor
final class TheoryGlossaryCache: ObservableObject {
    static let shared = TheoryGlossaryCache()

    @Published private(set) var entries: [String: [String: String]] = [:]
    private var loading: Set<String> = []

    func translations(for course: String) -> [String: String] {
        entries[course] ?? [:]
    }

    func load(course: String, api: APIClient) async {
        guard entries[course] == nil, !loading.contains(course) else { return }
        loading.insert(course)
        defer { loading.remove(course) }
        do {
            let map = try await api.get([String: String].self, "api/theory/\(TheoryAPI.segment(course))/glossary")
            entries[course] = map
        } catch {
            // Keep the words plain; nothing is cached, so a later open retries.
        }
    }
}

// MARK: - Text

// Font and colour of one run of text while the inline tokens are being built.
struct TheoryStyle {
    var size: CGFloat = 16
    var weight: Font.Weight = .regular
    var color: Color = Palette.text
    var italic = false

    var font: Font {
        let base = AppFont.inter(size, weight: weight)
        return italic ? base.italic() : base
    }
}

enum TheoryText {
    static let scheme = "itlingo-theory"

    // Builds one AttributedString from inline tokens. A word is a link only when the glossary has it.
    // `link` is the address of the enclosing link, when the inlines are link text; a word inside it keeps the
    // address in its own URL, so the bubble can offer to follow the link.
    static func attributed(_ inlines: [TheoryInline], style: TheoryStyle, glossary: [String: String], link: URL? = nil) -> AttributedString {
        var result = AttributedString()
        for inline in inlines {
            result += piece(inline, style: style, glossary: glossary, link: link)
        }
        return result
    }

    private static func piece(_ inline: TheoryInline, style: TheoryStyle, glossary: [String: String], link: URL?) -> AttributedString {
        switch inline.type {
        case "word":
            let text = inline.text ?? ""
            let key = inline.key ?? text.lowercased()
            var part = plain(text, style)
            guard glossary[key] != nil, let url = wordURL(key, link: link) else { return part }
            part.link = url
            if link == nil {
                // Dotted underline, as TappableText (the quiz words) uses.
                part.underlineStyle = Text.LineStyle(pattern: .dot)
            } else {
                // A word inside a link: solid underline, so it still reads as a link.
                part.underlineStyle = .single
            }
            return part
        case "code":
            var part = AttributedString(inline.text ?? "")
            part.font = Font.system(size: style.size - 1, design: .monospaced)
            part.foregroundColor = Palette.text
            part.backgroundColor = Palette.surface2
            return part
        case "strong":
            var bold = style
            bold.weight = .bold
            return attributed(inline.inlines ?? [], style: bold, glossary: glossary, link: link)
        case "em":
            var italic = style
            italic.italic = true
            return attributed(inline.inlines ?? [], style: italic, glossary: glossary, link: link)
        case "link":
            // Words inside the link text keep their own translation link (as on the web); the rest of the link
            // text takes the link address.
            var linkStyle = style
            linkStyle.color = Palette.teal
            let address = linkURL(inline)
            var part = attributed(inline.inlines ?? [], style: linkStyle, glossary: glossary, link: address)
            if let address {
                for run in part.runs where run.link == nil {
                    part[run.range].link = address
                    part[run.range].underlineStyle = .single
                }
            }
            return part
        case "br":
            return AttributedString("\n")
        default:
            return plain(inline.text ?? "", style)
        }
    }

    private static func plain(_ text: String, _ style: TheoryStyle) -> AttributedString {
        var part = AttributedString(text)
        part.font = style.font
        part.foregroundColor = style.color
        return part
    }

    // itlingo-theory://word?k=<key>[&l=<link address>]. Both values are percent-encoded with every character
    // outside letters and digits, so &, ?, #, + and % in an address survive the round trip.
    static func wordURL(_ key: String, link: URL? = nil) -> URL? {
        var components = URLComponents()
        components.scheme = scheme
        components.host = "word"
        var items = [URLQueryItem(name: "k", value: encode(key))]
        if let link { items.append(URLQueryItem(name: "l", value: encode(link.absoluteString))) }
        components.percentEncodedQueryItems = items
        return components.url
    }

    static func encode(_ value: String) -> String {
        value.addingPercentEncoding(withAllowedCharacters: .alphanumerics) ?? value
    }

    // The visible text of inline tokens, without formatting: used to measure words in table cells.
    static func plain(_ inlines: [TheoryInline]) -> String {
        inlines.map { inline -> String in
            switch inline.type {
            case "strong", "em", "link": return plain(inline.inlines ?? [])
            case "br": return " "
            default: return inline.text ?? ""
            }
        }.joined()
    }

    // Only the reader's own links and web addresses can be followed from the bubble.
    static func canFollow(_ url: URL) -> Bool {
        ["itlingo-theory", "http", "https"].contains(url.scheme?.lowercased() ?? "")
    }

    // itlingo-theory://chapter?c=<chapter>&a=<anchor>; external links keep their https address.
    static func linkURL(_ inline: TheoryInline) -> URL? {
        if let href = inline.href {
            return URL(string: href)
        }
        var components = URLComponents()
        components.scheme = scheme
        components.host = "chapter"
        var items: [URLQueryItem] = []
        if let chapter = inline.chapter { items.append(URLQueryItem(name: "c", value: chapter)) }
        if let anchor = inline.anchor { items.append(URLQueryItem(name: "a", value: anchor)) }
        components.queryItems = items
        return components.url
    }
}

// MARK: - Code

// Java colours for code blocks, the same token rules and colours as the web (highlightJava.ts). Other languages
// stay plain. Concatenating the pieces gives the original text back; the text is never parsed as markup.
enum TheoryCodeHighlight {
    private static let keywords: Set<String> = [
        "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const",
        "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float",
        "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native",
        "new", "package", "private", "protected", "public", "return", "short", "static", "strictfp",
        "super", "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void",
        "volatile", "while", "true", "false", "null",
    ]

    // Groups: 1 comment, 2 string, 3 annotation, 4 number, 5 identifier.
    private static let tokenPattern = try? NSRegularExpression(
        pattern: #"(//[^\n]*|/\*[\s\S]*?(?:\*/|$))|("""[\s\S]*?(?:"""|$)|"(?:\\.|[^"\\\n])*"?|'(?:\\.|[^'\\\n])*'?)|(@[A-Za-z_]\w*)|(\b\d[\w.]*)|([A-Za-z_$][\w$]*)"#
    )

    static func attributed(_ source: String, language: String, size: CGFloat) -> AttributedString {
        var result = AttributedString()
        guard language.lowercased() == "java", let regex = tokenPattern else {
            return piece(source[...], kind: .plain, size: size)
        }
        var position = source.startIndex
        for match in regex.matches(in: source, range: NSRange(source.startIndex..., in: source)) {
            guard let range = Range(match.range, in: source) else { continue }
            if position < range.lowerBound {
                result += piece(source[position..<range.lowerBound], kind: .plain, size: size)
            }
            let text = source[range]
            var kind = Kind.plain
            if match.range(at: 1).location != NSNotFound { kind = .comment }
            else if match.range(at: 2).location != NSNotFound { kind = .string }
            else if match.range(at: 3).location != NSNotFound { kind = .annotation }
            else if match.range(at: 4).location != NSNotFound { kind = .number }
            else if match.range(at: 5).location != NSNotFound, keywords.contains(String(text)) { kind = .keyword }
            result += piece(text, kind: kind, size: size)
            position = range.upperBound
        }
        if position < source.endIndex {
            result += piece(source[position...], kind: .plain, size: size)
        }
        return result
    }

    private enum Kind { case plain, keyword, string, comment, number, annotation }

    private static func piece(_ text: Substring, kind: Kind, size: CGFloat) -> AttributedString {
        var part = AttributedString(String(text))
        let mono = Font.system(size: size, design: .monospaced)
        switch kind {
        case .plain:
            part.font = mono
            part.foregroundColor = Color(hex: 0xE6EDF3)
        case .keyword:
            part.font = mono.weight(.bold)
            part.foregroundColor = Palette.blue
        case .string:
            part.font = mono
            part.foregroundColor = Palette.teal
        case .comment:
            part.font = mono.italic()
            part.foregroundColor = Palette.muted
        case .number:
            part.font = mono
            part.foregroundColor = Palette.gold
        case .annotation:
            part.font = mono
            part.foregroundColor = Palette.orange
        }
        return part
    }
}
