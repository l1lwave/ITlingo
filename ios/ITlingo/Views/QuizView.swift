import SwiftUI
import AVFoundation

// One lesson of a topic, starting at question `startIndex` (the snake tap position).
// Supports choice and listen questions; other types are skipped and counted.
struct QuizView: View {
    let topic: TopicView
    var startIndex: Int = 0

    @EnvironmentObject private var session: SessionStore
    @Environment(\.dismiss) private var dismiss

    @State private var questions: [QuestionView] = []
    @State private var skipped = 0
    @State private var index = 0
    @State private var selected: Int?
    @State private var result: AnswerResult?
    @State private var correctCount = 0
    @State private var finished = false
    @State private var loading = true
    @State private var busy = false
    @State private var errorText: String?

    var body: some View {
        ZStack {
            Palette.bg.ignoresSafeArea()
            VStack(spacing: 0) {
                header
                ScrollView {
                    VStack(alignment: .leading, spacing: 18) {
                        content
                        if let errorText {
                            Text(errorText)
                                .font(AppFont.inter(14, weight: .semibold))
                                .foregroundStyle(Palette.red)
                        }
                    }
                    .padding(20)
                }
            }
            .overlay {
                if loading { ProgressView().tint(Palette.teal) }
            }
        }
        .navigationBarBackButtonHidden(true)
        .toolbar(.hidden, for: .navigationBar)
        .task { await load() }
    }

    // Close button and progress bar, as in the web lesson header.
    private var header: some View {
        HStack(spacing: 14) {
            Button {
                dismiss()
            } label: {
                Image(systemName: "xmark")
                    .font(.system(size: 17, weight: .bold))
                    .foregroundStyle(Palette.muted)
                    .frame(width: 44, height: 44)
            }
            .accessibilityLabel(tr("Закрыть", "Close"))

            GeometryReader { proxy in
                let total = max(questions.count, 1)
                let done = CGFloat(index + (result == nil ? 0 : 1)) / CGFloat(total)
                ZStack(alignment: .leading) {
                    Capsule().fill(Palette.surface2)
                    Capsule()
                        .fill(LinearGradient(colors: [Palette.teal, Palette.blue], startPoint: .leading, endPoint: .trailing))
                        .frame(width: proxy.size.width * done)
                        .animation(.easeOut(duration: 0.2), value: done)
                }
            }
            .frame(height: 16)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
    }

    @ViewBuilder
    private var content: some View {
        if !loading && questions.isEmpty {
            Text(tr("В этой теме пока нет поддерживаемых вопросов", "This topic has no supported questions yet"))
                .font(AppFont.inter(16))
                .foregroundStyle(Palette.muted)
        } else if finished {
            summary
        } else if let q = currentQuestion {
            questionView(q)
        }
    }

    @ViewBuilder
    private func questionView(_ q: QuestionView) -> some View {
        VStack(alignment: .leading, spacing: 18) {
            Text(tr("Вопрос \(index + 1) из \(questions.count)", "Question \(index + 1) of \(questions.count)"))
                .font(AppFont.inter(13, weight: .semibold))
                .foregroundStyle(Palette.muted)
            if skipped > 0 {
                Text(tr("Пропущено вопросов другого типа: \(skipped)", "Skipped questions of other types: \(skipped)"))
                    .font(AppFont.inter(12))
                    .foregroundStyle(Palette.muted)
            }

            Text(q.prompt)
                .font(AppFont.inter(22, weight: .bold))
                .foregroundStyle(Palette.text)
                .fixedSize(horizontal: false, vertical: true)

            if q.type == "LISTEN" {
                Button {
                    Speech.speak(q.audioText ?? q.prompt)
                } label: {
                    Label(tr("Прослушать", "Listen"), systemImage: "speaker.wave.2.fill")
                        .font(AppFont.inter(15, weight: .bold))
                        .foregroundStyle(Palette.blue)
                }
            }

            ForEach(Array((q.options ?? []).enumerated()), id: \.offset) { i, option in
                optionRow(option, index: i)
            }

            if let result {
                resultPanel(result)
                Button(index + 1 < questions.count ? tr("Далее", "Next") : tr("Завершить", "Finish")) {
                    next()
                }
                .buttonStyle(Button3DStyle(tone: .teal))
            } else {
                Button(tr("Проверить", "Check"), action: check)
                    .buttonStyle(Button3DStyle(tone: .teal))
                    .disabled(selected == nil || busy)
            }
        }
    }

    private func optionRow(_ text: String, index i: Int) -> some View {
        let isCorrect = result.map { $0.correctIndex == i } ?? false
        let isWrong = result.map { !$0.correct && i == selected } ?? false
        let isSelected = result == nil && selected == i
        let fill: Color = isCorrect ? Palette.greenBg : (isWrong ? Palette.redBg : Palette.surface)
        let stroke: Color = isCorrect ? Palette.teal : (isWrong ? Palette.red : (isSelected ? Palette.blue : Palette.line))
        let ink: Color = isWrong ? Palette.red : Palette.text

        return Button {
            guard result == nil else { return }
            selected = i
        } label: {
            HStack(spacing: 14) {
                Text(text)
                    .font(AppFont.inter(17, weight: .semibold))
                    .foregroundStyle(ink)
                    .frame(maxWidth: .infinity, alignment: .leading)
                if isCorrect {
                    Image(systemName: "checkmark.circle.fill").foregroundStyle(Palette.teal)
                } else if isWrong {
                    Image(systemName: "xmark.circle.fill").foregroundStyle(Palette.red)
                }
            }
            .padding(.horizontal, 18)
            .frame(minHeight: 58)
            .background(RoundedRectangle(cornerRadius: Metrics.radius).fill(fill))
            .overlay(RoundedRectangle(cornerRadius: Metrics.radius).stroke(stroke, lineWidth: 2))
        }
        .buttonStyle(.plain)
    }

    private func resultPanel(_ result: AnswerResult) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(result.correct ? tr("Верно! +\(result.xpGained) XP", "Correct! +\(result.xpGained) XP")
                                : tr("Неверно", "Not quite"))
                .font(AppFont.inter(18, weight: .heavy))
                .foregroundStyle(result.correct ? Palette.teal : Palette.red)
            Text(result.explanation)
                .font(AppFont.inter(16))
                .foregroundStyle(Palette.text)
                .fixedSize(horizontal: false, vertical: true)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: Metrics.radius).fill(result.correct ? Palette.greenBg : Palette.redBg))
    }

    private var summary: some View {
        VStack(spacing: 18) {
            ByteView(mood: correctCount == questions.count ? .joy : .happy, size: 150)
            Text(tr("Урок пройден", "Lesson complete"))
                .font(AppFont.inter(26, weight: .heavy))
                .foregroundStyle(Palette.text)
            Text(tr("Верных ответов: \(correctCount) из \(questions.count)",
                    "Correct answers: \(correctCount) of \(questions.count)"))
                .font(AppFont.inter(17, weight: .semibold))
                .foregroundStyle(Palette.muted)
            Button(tr("К темам", "Back to topics")) {
                dismiss()
            }
            .buttonStyle(Button3DStyle(tone: .teal))
        }
        .frame(maxWidth: .infinity)
        .padding(.top, 24)
    }

    private var currentQuestion: QuestionView? {
        questions.indices.contains(index) ? questions[index] : nil
    }

    private func load() async {
        loading = true
        errorText = nil
        do {
            let all = try await session.api.get([QuestionView].self,
                                                "api/topics/\(topic.slug)/questions",
                                                query: [URLQueryItem(name: "lang", value: contentLanguage)])
            questions = all.filter { $0.type == "CHOICE" || ($0.type == "LISTEN" && $0.options != nil) }
            skipped = all.count - questions.count
            index = min(max(startIndex, 0), max(questions.count - 1, 0))
        } catch {
            errorText = error.localizedDescription
        }
        loading = false
    }

    private func check() {
        guard let selected, let q = currentQuestion else { return }
        busy = true
        errorText = nil
        Task {
            do {
                let answer = try await session.api.post(AnswerResult.self, "api/answers",
                                                        body: AnswerRequest(questionId: q.id, selectedIndex: selected))
                result = answer
                if answer.correct { correctCount += 1 }
            } catch {
                errorText = error.localizedDescription
            }
            busy = false
        }
    }

    private func next() {
        result = nil
        selected = nil
        if index + 1 < questions.count {
            index += 1
        } else {
            finished = true
        }
    }
}

// Reads a question aloud with the system voice; Cyrillic text uses a Russian voice.
enum Speech {
    private static let synthesizer = AVSpeechSynthesizer()

    static func speak(_ text: String) {
        let language = text.range(of: "\\p{Cyrillic}", options: .regularExpression) != nil ? "ru-RU" : "en-US"
        let utterance = AVSpeechUtterance(string: text)
        utterance.voice = AVSpeechSynthesisVoice(language: language)
        synthesizer.speak(utterance)
    }
}
