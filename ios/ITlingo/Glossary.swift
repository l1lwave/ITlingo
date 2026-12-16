import Foundation

// English -> Russian glossary for tappable words (F3). Bundled from public/glossary/english-it.json.
// Lookup follows frontend/src/data/glossary/index.ts: lowercase, surrounding punctuation removed.
final class Glossary {
    static let shared = Glossary()

    private let entries: [String: String]

    private init() {
        let url = Bundle.main.url(forResource: "glossary", withExtension: "json")
        let data = url.flatMap { try? Data(contentsOf: $0) } ?? Data()
        entries = (try? JSONDecoder().decode([String: String].self, from: data)) ?? [:]
    }

    func translation(for word: String) -> String? {
        let key = word.lowercased().trimmingCharacters(in: CharacterSet.letters.union(.decimalDigits).inverted)
        guard !key.isEmpty else { return nil }
        return entries[key]
    }
}
