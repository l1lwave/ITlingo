import SwiftUI
import AVFoundation

// One topic as a short quiz. Supports choice and listen questions; other question types are skipped
// for now and counted in the header.
struct QuizView: View {
    let topic: TopicView

    @EnvironmentObject private var session: SessionStore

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
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if loading {
                    ProgressView().frame(maxWidth: .infinity)
                } else if questions.isEmpty {
                    Text(tr("В этой теме пока нет поддерживаемых вопросов", "This topic has no supported questions yet"))
                        .foregroundStyle(.secondary)
                } else if finished {
                    summary
                } else {
                    question(questions[index])
                }

                if let errorText {
                    Text(errorText).foregroundStyle(.red)
                }
            }
            .padding()
        }
        .navigationTitle(topic.title)
        .navigationBarTitleDisplayMode(.inline)
        .task { await load() }
    }

    @ViewBuilder
    private func question(_ q: QuestionView) -> some View {
        Text(tr("Вопрос \(index + 1) из \(questions.count)", "Question \(index + 1) of \(questions.count)"))
            .font(.caption)
            .foregroundStyle(.secondary)
        if skipped > 0 {
            Text(tr("Пропущено вопросов другого типа: \(skipped)", "Skipped questions of other types: \(skipped)"))
                .font(.caption2)
                .foregroundStyle(.secondary)
        }

        Text(q.prompt).font(.title3.weight(.semibold))

        if q.type == "LISTEN" {
            Button {
                Speech.speak(q.audioText ?? q.prompt)
            } label: {
                Label(tr("Прослушать", "Listen"), systemImage: "speaker.wave.2")
            }
            .buttonStyle(.bordered)
        }

        ForEach(Array((q.options ?? []).enumerated()), id: \.offset) { i, option in
            Button {
                selected = i
            } label: {
                HStack {
                    Text(option).frame(maxWidth: .infinity, alignment: .leading)
                    if let result, i == result.correctIndex {
                        Image(systemName: "checkmark.circle.fill").foregroundStyle(.green)
                    } else if result != nil, i == selected {
                        Image(systemName: "xmark.circle.fill").foregroundStyle(.red)
                    }
                }
                .padding(12)
                .background(selected == i ? Color.accentColor.opacity(0.15) : Color.secondary.opacity(0.08),
                            in: RoundedRectangle(cornerRadius: 10))
            }
            .buttonStyle(.plain)
            .disabled(result != nil)
        }

        if let result {
            Text(result.correct ? tr("Верно! +\(result.xpGained) XP", "Correct! +\(result.xpGained) XP")
                                : tr("Неверно", "Not quite"))
                .font(.headline)
                .foregroundStyle(result.correct ? .green : .red)
            Text(result.explanation).font(.body)
            Button(index + 1 < questions.count ? tr("Далее", "Next") : tr("Завершить", "Finish")) {
                next()
            }
            .buttonStyle(.borderedProminent)
            .frame(maxWidth: .infinity)
        } else {
            Button(action: check) {
                if busy {
                    ProgressView().frame(maxWidth: .infinity)
                } else {
                    Text(tr("Проверить", "Check")).frame(maxWidth: .infinity)
                }
            }
            .buttonStyle(.borderedProminent)
            .disabled(selected == nil || busy)
        }
    }

    private var summary: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(tr("Тема пройдена", "Topic finished")).font(.title2.weight(.bold))
            Text(tr("Верных ответов: \(correctCount) из \(questions.count)",
                    "Correct answers: \(correctCount) of \(questions.count)"))
            Button(tr("Пройти ещё раз", "Try again")) {
                restart()
            }
            .buttonStyle(.bordered)
        }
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

    private func restart() {
        index = 0
        selected = nil
        result = nil
        correctCount = 0
        finished = false
    }

    private var currentQuestion: QuestionView? {
        questions.indices.contains(index) ? questions[index] : nil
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
