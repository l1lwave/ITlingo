import SwiftUI

// English text where words with a glossary entry can be tapped to show the Russian translation (F3).
// The translation appears under the text (the web shows a bubble above the word); a second tap hides it.
struct TappableText: View {
    let text: String
    var font: Font = AppFont.inter(17, weight: .semibold)
    var color: Color = Palette.text

    @State private var openWord: Int?

    private var tokens: [Token] { Token.split(text) }

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            FlowLayout(spacing: 0) {
                ForEach(tokens) { token in
                    if token.isWord, Glossary.shared.translation(for: token.text) != nil {
                        Button {
                            openWord = openWord == token.id ? nil : token.id
                        } label: {
                            Text(token.text)
                                .font(font)
                                .foregroundStyle(color)
                                .underline(true, pattern: .dot, color: Palette.teal)
                        }
                        .buttonStyle(.plain)
                    } else {
                        Text(token.text)
                            .font(font)
                            .foregroundStyle(color)
                    }
                }
            }
            if let openWord, let token = tokens.first(where: { $0.id == openWord }),
               let translation = Glossary.shared.translation(for: token.text) {
                Text(translation)
                    .font(AppFont.inter(15, weight: .semibold))
                    .foregroundStyle(Palette.teal)
            }
        }
    }

    // A piece of the text: a word (letters and digits, with inner apostrophes or hyphens) or the text around it.
    struct Token: Identifiable {
        let id: Int
        let text: String
        let isWord: Bool

        private static let wordPattern = try? NSRegularExpression(pattern: "[\\p{L}\\p{N}]+(?:['’-][\\p{L}\\p{N}]+)*")

        static func split(_ text: String) -> [Token] {
            guard let regex = wordPattern else { return [Token(id: 0, text: text, isWord: false)] }
            let nsRange = NSRange(text.startIndex..., in: text)
            var tokens: [Token] = []
            var position = text.startIndex
            for match in regex.matches(in: text, range: nsRange) {
                guard let range = Range(match.range, in: text) else { continue }
                if position < range.lowerBound {
                    tokens.append(Token(id: tokens.count, text: String(text[position..<range.lowerBound]), isWord: false))
                }
                tokens.append(Token(id: tokens.count, text: String(text[range]), isWord: true))
                position = range.upperBound
            }
            if position < text.endIndex {
                tokens.append(Token(id: tokens.count, text: String(text[position...]), isWord: false))
            }
            return tokens
        }
    }
}
