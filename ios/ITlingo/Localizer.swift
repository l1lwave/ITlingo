import Foundation

// Interface language, the same two languages as the web app (ADR 0003).
enum AppLanguage: String, CaseIterable {
    case ru, en
}

// Texts come from the same dictionaries as the web app (Resources/i18n-*.json, exported from
// frontend/src/i18n/en.ts and ru.ts), so every string matches the website word for word.
// Re-export them after changing the web dictionaries.
final class Localizer: ObservableObject {
    static let shared = Localizer()
    static let storageKey = "itlingo.lang"

    @Published var lang: AppLanguage {
        didSet { UserDefaults.standard.set(lang.rawValue, forKey: Localizer.storageKey) }
    }

    private let dictionaries: [AppLanguage: [String: Any]]

    private init() {
        var all: [AppLanguage: [String: Any]] = [:]
        for language in AppLanguage.allCases {
            let url = Bundle.main.url(forResource: "i18n-\(language.rawValue)", withExtension: "json")
            let data = url.flatMap { try? Data(contentsOf: $0) } ?? Data()
            all[language] = (try? JSONSerialization.jsonObject(with: data)) as? [String: Any] ?? [:]
        }
        dictionaries = all
        // Stored choice first, then the device language (Russian for ru-*, English otherwise).
        if let stored = UserDefaults.standard.string(forKey: Localizer.storageKey),
           let language = AppLanguage(rawValue: stored) {
            lang = language
        } else {
            lang = Locale.preferredLanguages.first?.lowercased().hasPrefix("ru") == true ? .ru : .en
        }
    }

    // Looks up a key, picks the plural form by params["n"], fills {placeholders}. Unknown placeholders stay.
    func text(_ key: String, _ params: [String: Any] = [:]) -> String {
        let entry = dictionaries[lang]?[key] ?? dictionaries[.en]?[key]
        var template = key
        if let string = entry as? String {
            template = string
        } else if let forms = entry as? [String: String] {
            let n = (params["n"] as? Int) ?? Int((params["n"] as? Double) ?? 0)
            let category = Localizer.pluralCategory(lang, n)
            template = forms[category] ?? forms["other"] ?? forms["many"] ?? forms["one"] ?? key
        }
        return Localizer.fill(template, params)
    }

    // Same rules as frontend/src/i18n/plural.ts.
    static func pluralCategory(_ lang: AppLanguage, _ n: Int) -> String {
        let absolute = abs(n)
        if lang == .en { return absolute == 1 ? "one" : "other" }
        let mod10 = absolute % 10
        let mod100 = absolute % 100
        if mod10 == 1 && mod100 != 11 { return "one" }
        if mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14) { return "few" }
        return "many"
    }

    private static func fill(_ template: String, _ params: [String: Any]) -> String {
        guard !params.isEmpty, let regex = try? NSRegularExpression(pattern: "\\{(\\w+)\\}") else { return template }
        var result = template
        let matches = regex.matches(in: template, range: NSRange(template.startIndex..., in: template)).reversed()
        for match in matches {
            guard let nameRange = Range(match.range(at: 1), in: template),
                  let fullRange = Range(match.range, in: result),
                  let value = params[String(template[nameRange])] else { continue }
            result.replaceSubrange(fullRange, with: String(describing: value))
        }
        return result
    }
}

// Short form used by every view and service: L("quiz.check"), L("streak.title", ["n": 5]).
func L(_ key: String, _ params: [String: Any] = [:]) -> String {
    Localizer.shared.text(key, params)
}
