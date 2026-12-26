import Foundation

// Where the questions of a lesson come from (ADR 0006 point 3): one topic, or the user's mistakes.
enum LessonSource {
    case topic(slug: String, startIndex: Int)
    case mistakes(course: String?)
}

// Lesson statistics (ADR 0004). accuracy is a whole percent; seconds runs from the first question
// shown to the last answer.
struct LessonSummary: Equatable {
    let xp: Int
    let accuracy: Int
    let seconds: Int
    let correctFirst: Int
    let total: Int
}

// State and logic of one lesson, a port of frontend/src/hooks/useLessonSession.ts.
@MainActor
final class LessonModel: ObservableObject {
    @Published private(set) var questions: [QuestionView] = []
    @Published private(set) var index = 0
    @Published var selected: Int?
    @Published var text = ""
    @Published var placed: [Int] = []          // WORD_BANK: indexes of the placed tiles, in answer order
    @Published var pairs: [[Int]] = []         // MATCH: [left, right] pairs in the order they were made
    @Published private(set) var result: AnswerResult?
    @Published private(set) var run = 0        // correct answers in a row (combo)
    @Published private(set) var submitting = false
    @Published private(set) var errorText: String?
    @Published private(set) var loaded = false
    @Published private(set) var topicTitle = ""
    @Published private(set) var summary: LessonSummary?
    @Published private(set) var streakShown: Int?

    let source: LessonSource
    private let session: SessionStore
    private var startedAt: Date?
    private var lastAnsweredAt: Date?
    private var firstCheck: [Int64: Bool] = [:]
    private var xpTotal = 0
    private var startStreak: Int?
    private var afterStreak: Int?
    private var pendingRefresh: Task<Void, Never>?

    init(source: LessonSource, session: SessionStore) {
        self.source = source
        self.session = session
    }

    // Byte's mood: happy while answering, joyful after a right answer, upset after a wrong one.
    var mood: ByteView.Mood {
        guard let result else { return .happy }
        return result.correct ? .joy : .oops
    }

    var current: QuestionView? { questions.indices.contains(index) ? questions[index] : nil }
    var kind: String { current?.kind ?? "CHOICE" }
    var isEmptyMistakes: Bool {
        if case .mistakes = source { return loaded && questions.isEmpty && errorText == nil }
        return false
    }

    // Tiles joined with single spaces, as the backend expects (ADR 0008).
    var bankText: String {
        let bank = current?.bank ?? []
        return placed.filter { $0 >= 0 && $0 < bank.count }.map { bank[$0] }.joined(separator: " ")
    }

    var canCheck: Bool {
        guard let question = current else { return false }
        switch kind {
        case "TRANSLATE", "TRANSCRIBE":
            return !text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
        case "WORD_BANK":
            return !bankText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
        case "MATCH":
            let leftCount = question.left?.count ?? 0
            return leftCount > 0 && pairs.count == leftCount
        default:
            return selected != nil
        }
    }

    // The answer as text for the result panel.
    var answerText: String {
        kind == "WORD_BANK" ? bankText : text.trimmingCharacters(in: .whitespacesAndNewlines)
    }

    func load() async {
        loaded = false
        errorText = nil
        do {
            switch source {
            case let .topic(slug, start):
                let items = try await session.api.get([QuestionView].self, "api/topics/\(slug)/questions",
                                                      query: [langItem])
                questions = items
                index = min(max(start, 0), max(items.count - 1, 0))
                topicTitle = (try? await session.api.get([TopicView].self, "api/topics", query: [langItem]))?
                    .first { $0.slug == slug }?.title ?? slug
            case let .mistakes(course):
                var query = [langItem]
                if let course { query.append(URLQueryItem(name: "course", value: course)) }
                questions = try await session.api.get([QuestionView].self, "api/me/mistakes", query: query)
                index = 0
            }
            startStreak = session.stats?.streakDays
            startedAt = Date()
            loaded = true
        } catch {
            errorText = L("quiz.submitError")
            loaded = true
        }
    }

    func check() async {
        guard let question = current, canCheck, !submitting else { return }
        submitting = true
        defer { submitting = false }
        do {
            let answer: AnswerResult
            switch kind {
            case "MATCH":
                answer = try await session.api.post(AnswerResult.self, "api/answers", query: [langItem],
                                                    body: PairsAnswerRequest(questionId: question.id, pairs: pairs))
            case "WORD_BANK":
                answer = try await session.api.post(AnswerResult.self, "api/answers", query: [langItem],
                                                    body: TextAnswerRequest(questionId: question.id, text: bankText))
            case "TRANSLATE", "TRANSCRIBE":
                answer = try await submitText(question)
            default:
                if let selected {
                    answer = try await session.api.post(AnswerResult.self, "api/answers", query: [langItem],
                                                        body: OptionAnswerRequest(questionId: question.id, selectedIndex: selected))
                } else {
                    answer = try await submitText(question)
                }
            }
            // Only the first check of a question counts for the combo and for accuracy.
            if firstCheck[question.id] == nil {
                firstCheck[question.id] = answer.correct
                run = answer.correct ? run + 1 : 0
            }
            result = answer
            xpTotal += answer.xpGained
            lastAnsweredAt = Date()
            let refresh = session
            pendingRefresh = Task { [weak self] in
                if let fresh = await refresh.refreshStats() {
                    self?.afterStreak = fresh.streakDays
                }
            }
            errorText = nil
        } catch {
            errorText = L("quiz.submitError")
        }
    }

    private func submitText(_ question: QuestionView) async throws -> AnswerResult {
        try await session.api.post(AnswerResult.self, "api/answers", query: [langItem],
                                   body: TextAnswerRequest(questionId: question.id,
                                                           text: text.trimmingCharacters(in: .whitespacesAndNewlines)))
    }

    func next() {
        result = nil
        selected = nil
        text = ""
        placed = []
        pairs = []
        if index + 1 < questions.count {
            index += 1
        } else {
            summary = buildSummary()
        }
    }

    // Returns true when the streak screen is shown; false when the caller should leave the lesson.
    func finish() async -> Bool {
        await pendingRefresh?.value
        let before = startStreak
        let after = afterStreak ?? session.stats?.streakDays
        if let before, let after, after > before {
            streakShown = after
            return true
        }
        return false
    }

    private func buildSummary() -> LessonSummary {
        let correctFirst = questions.filter { firstCheck[$0.id] == true }.count
        let start = startedAt ?? Date()
        let end = lastAnsweredAt ?? start
        let total = questions.count
        return LessonSummary(
            xp: xpTotal,
            accuracy: total == 0 ? 0 : Int((Double(correctFirst) * 100 / Double(total)).rounded()),
            seconds: Int(end.timeIntervalSince(start).rounded()),
            correctFirst: correctFirst,
            total: total
        )
    }

    private var langItem: URLQueryItem { session.langItem }
}
