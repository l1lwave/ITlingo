import SwiftUI

// Pops the navigation stack of the current tab back to its root (the path, the practice page).
private struct PopToRootKey: EnvironmentKey {
    static let defaultValue: () -> Void = {}
}

extension EnvironmentValues {
    var popToRoot: () -> Void {
        get { self[PopToRootKey.self] }
        set { self[PopToRootKey.self] = newValue }
    }
}

// One lesson, full screen: no stats row, no tab bar (as on the web).
struct LessonScreen: View {
    @StateObject var model: LessonModel
    let plainText: Bool
    var completeTitle: String? = nil
    var completeSubtitle: String? = nil

    @Environment(\.popToRoot) private var popToRoot
    @EnvironmentObject private var session: SessionStore

    var body: some View {
        ZStack {
            Palette.bg.ignoresSafeArea()
            content
        }
        .toolbar(.hidden, for: .navigationBar)
        .toolbar(.hidden, for: .tabBar)
        .task {
            if !model.loaded { await model.load() }
        }
    }

    @ViewBuilder
    private var content: some View {
        if !model.loaded {
            ProgressView().tint(Palette.teal)
        } else if model.isEmptyMistakes {
            emptyMistakes
        } else if let error = model.errorText, model.questions.isEmpty {
            Text(error)
                .font(AppFont.inter(16, weight: .semibold))
                .foregroundStyle(Palette.red)
                .padding(24)
        } else if let summary = model.summary {
            if let streak = model.streakShown {
                StreakScreen(streak: streak, onContinue: popToRoot)
            } else {
                LessonComplete(
                    topic: model.topicTitle,
                    summary: summary,
                    title: completeTitle,
                    subtitle: completeSubtitle ?? mistakesSubtitle(summary),
                    onContinue: {
                        Task {
                            let showStreak = await model.finish()
                            if !showStreak { popToRoot() }
                        }
                    }
                )
            }
        } else {
            lesson
        }
    }

    // Mistakes review: "Fixed: 3 of 5" (the web mistakes page). Nil for a topic lesson.
    private func mistakesSubtitle(_ summary: LessonSummary) -> String? {
        guard case .mistakes = model.source else { return nil }
        return L("mistakes.completeSubtitle", ["fixed": summary.correctFirst, "total": summary.total])
    }

    private var emptyMistakes: some View {
        VStack(spacing: 18) {
            ByteView(mood: .happy, size: 140)
            Text(L("mistakes.emptyTitle"))
                .font(AppFont.inter(24, weight: .heavy))
                .foregroundStyle(Palette.text)
            Text(L("mistakes.emptyHint"))
                .font(AppFont.inter(16))
                .foregroundStyle(Palette.muted)
                .multilineTextAlignment(.center)
            Button(L("mistakes.backToPractice")) { popToRoot() }
                .buttonStyle(Button3DStyle(tone: .teal))
                .frame(maxWidth: 320)
        }
        .padding(24)
    }

    private var lesson: some View {
        VStack(spacing: 0) {
            header
            ScrollView {
                VStack(alignment: .leading, spacing: 18) {
                    exercise
                    if let error = model.errorText {
                        Text(error)
                            .font(AppFont.inter(14, weight: .semibold))
                            .foregroundStyle(Palette.red)
                    }
                }
                .padding(20)
            }
            ResultPanel(model: model) {
                Task { await model.check() }
            } onContinue: {
                model.next()
            }
            .padding(.horizontal, 20)
            .padding(.bottom, 16)
        }
    }

    // Close button, progress bar, and the combo flame from two correct answers in a row.
    private var header: some View {
        HStack(spacing: 14) {
            Button(action: popToRoot) {
                Image(systemName: "xmark")
                    .font(.system(size: 18, weight: .bold))
                    .foregroundStyle(Palette.muted)
                    .frame(width: 44, height: 44)
            }
            .accessibilityLabel(L("quiz.closeLesson"))

            GeometryReader { proxy in
                let total = max(model.questions.count, 1)
                let done = CGFloat(model.index + (model.result == nil ? 0 : 1)) / CGFloat(total)
                ZStack(alignment: .leading) {
                    Capsule().fill(Palette.surface2)
                    Capsule()
                        .fill(LinearGradient(colors: [Palette.teal, Palette.blue], startPoint: .leading, endPoint: .trailing))
                        .frame(width: proxy.size.width * done)
                        .animation(.easeOut(duration: 0.2), value: done)
                }
            }
            .frame(height: 16)

            if model.run >= 2 {
                HStack(spacing: 4) {
                    Image(systemName: "flame.fill")
                    Text("\(model.run)")
                }
                .font(AppFont.inter(16, weight: .heavy))
                .foregroundStyle(Palette.orange)
                .accessibilityLabel(L("quiz.combo", ["n": model.run]))
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
    }

    @ViewBuilder
    private var exercise: some View {
        if let question = model.current {
            let mood = model.mood
            switch model.kind {
            case "TRANSLATE":
                TranslateView(model: model, prompt: question.prompt, direction: question.translationDirection)
            case "WORD_BANK":
                WordBankView(model: model, prompt: question.prompt, direction: question.translationDirection,
                             bank: question.bank ?? [])
            case "TRANSCRIBE":
                TranscribeView(model: model, prompt: question.prompt, audioText: question.audioText ?? "")
                    .id(question.id)
            case "MATCH":
                MatchView(model: model, prompt: question.prompt, left: question.left ?? [], right: question.right ?? [],
                          plainText: plainText)
                    .id(question.id)
            case "LISTEN":
                ListenView(model: model, prompt: question.prompt, audioText: question.audioText ?? "",
                           options: question.options ?? [], plainText: plainText)
                    .id(question.id)
            default:
                VStack(alignment: .leading, spacing: 18) {
                    Text(L("quiz.question"))
                        .font(AppFont.inter(13, weight: .semibold))
                        .foregroundStyle(Palette.muted)
                    PromptRow(prompt: question.prompt, mood: mood)
                    OptionList(model: model, options: question.options ?? [], plainText: plainText)
                }
            }
        }
    }
}

// Bottom area of the lesson: the check button, then the green or red result panel.
struct ResultPanel: View {
    @ObservedObject var model: LessonModel
    let onCheck: () -> Void
    let onContinue: () -> Void

    var body: some View {
        VStack(spacing: 14) {
            if let result = model.result {
                resultContent(result)
                Button(result.correct ? L("quiz.continue") : L("quiz.gotIt"), action: onContinue)
                    .buttonStyle(Button3DStyle(tone: result.correct ? .teal : .red))
            } else {
                Button(L("quiz.check"), action: onCheck)
                    .buttonStyle(Button3DStyle(tone: .teal))
                    .disabled(!model.canCheck || model.submitting)
            }
        }
    }

    private func resultContent(_ result: AnswerResult) -> some View {
        let isMatch = model.kind == "MATCH"
        let graded = !isMatch && result.score != nil
        let expected = result.expected ?? ""
        let showExpected = graded && !expected.isEmpty && (!result.correct || (result.score ?? 0) < 100)
        let correctText = model.current.flatMap { question -> String? in
            guard let options = question.options, result.correctIndex >= 0, result.correctIndex < options.count else { return nil }
            return options[result.correctIndex]
        } ?? ""

        return VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 8) {
                Image(systemName: result.correct ? "checkmark.circle.fill" : "xmark.circle.fill")
                Text(result.correct ? L("quiz.correct") : L("quiz.wrong"))
                if result.correct && result.xpGained > 0 {
                    Text(L("quiz.xpGained", ["xp": result.xpGained]))
                        .foregroundStyle(Palette.gold)
                }
            }
            .font(AppFont.inter(18, weight: .heavy))
            .foregroundStyle(result.correct ? Palette.teal : Palette.red)

            if isMatch, let score = result.score {
                Text(L("exercise.matchPercent", ["score": score]))
                    .font(AppFont.inter(15, weight: .semibold))
                    .foregroundStyle(Palette.muted)
            } else if graded, let score = result.score {
                Text(L("exercise.score", ["score": score]))
                    .font(AppFont.inter(15, weight: .semibold))
                    .foregroundStyle(Palette.muted)
                if result.correct && result.isArticleOnly {
                    Text(L("exercise.articleHint"))
                        .font(AppFont.inter(14))
                        .foregroundStyle(Palette.gold)
                }
                if !result.correct {
                    labelled(L("exercise.yourAnswer"), model.answerText)
                }
                if showExpected {
                    labelled(L("exercise.expected"), expected)
                }
            } else if !result.correct && !isMatch {
                Text(L("quiz.correctAnswer", ["answer": correctText]))
                    .font(AppFont.inter(15, weight: .semibold))
                    .foregroundStyle(Palette.text)
            }

            if !result.explanation.isEmpty {
                Text(result.explanation)
                    .font(AppFont.inter(16))
                    .foregroundStyle(Palette.text)
                    .fixedSize(horizontal: false, vertical: true)
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: Metrics.radius).fill(result.correct ? Palette.greenBg : Palette.redBg))
    }

    private func labelled(_ label: String, _ value: String) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(label)
                .font(AppFont.inter(13, weight: .semibold))
                .foregroundStyle(Palette.muted)
            Text(value)
                .font(AppFont.inter(16))
                .foregroundStyle(Palette.text)
        }
    }
}

// The lesson is finished: Byte, the title, and the three statistics (XP, accuracy, time).
struct LessonComplete: View {
    let topic: String
    let summary: LessonSummary
    var title: String? = nil
    var subtitle: String? = nil
    let onContinue: () -> Void

    var body: some View {
        VStack(spacing: 18) {
            Spacer(minLength: 12)
            ByteView(mood: .joy, size: 200)
            Text(title ?? L("complete.title"))
                .font(AppFont.inter(28, weight: .heavy))
                .foregroundStyle(Palette.text)
                .multilineTextAlignment(.center)
            Text(subtitle ?? L("complete.subtitle", ["topic": topic]))
                .font(AppFont.inter(16))
                .foregroundStyle(Palette.muted)
                .multilineTextAlignment(.center)
            HStack(spacing: 10) {
                statBox(L("complete.xp"), "\(summary.xp)", "bolt.fill", Palette.gold)
                statBox(L("complete.accuracy"), "\(summary.accuracy)%", "target", Palette.teal)
                statBox(L("complete.time"), formatTime(summary.seconds), "clock.fill", Palette.blue)
            }
            Spacer()
            Button(L("complete.continue"), action: onContinue)
                .buttonStyle(Button3DStyle(tone: .teal))
        }
        .padding(24)
    }

    private func statBox(_ label: String, _ value: String, _ icon: String, _ tint: Color) -> some View {
        VStack(spacing: 6) {
            Text(label)
                .font(AppFont.inter(13, weight: .semibold))
                .foregroundStyle(Palette.muted)
            HStack(spacing: 4) {
                Image(systemName: icon)
                Text(value)
            }
            .font(AppFont.inter(18, weight: .heavy))
            .foregroundStyle(tint)
        }
        .frame(maxWidth: .infinity, minHeight: 76)
        .background(RoundedRectangle(cornerRadius: Metrics.radius).fill(Palette.surface))
        .overlay(RoundedRectangle(cornerRadius: Metrics.radius).stroke(Palette.line, lineWidth: 2))
    }

    // m:ss, for example 134 seconds becomes 2:14.
    private func formatTime(_ seconds: Int) -> String {
        "\(seconds / 60):" + String(format: "%02d", seconds % 60)
    }
}

// The streak grew in this lesson: the flame, the day count, and the week with the streak days marked.
struct StreakScreen: View {
    let streak: Int
    let onContinue: () -> Void

    @State private var today = Date()

    var body: some View {
        VStack(spacing: 18) {
            ZStack {
                FlameView(width: 200)
                ByteView(mood: .cool, size: 150)
            }
            Text(L("streak.title", ["n": streak]))
                .font(AppFont.inter(26, weight: .heavy))
                .foregroundStyle(Palette.text)
                .multilineTextAlignment(.center)
            Text(L("streak.hint"))
                .font(AppFont.inter(16))
                .foregroundStyle(Palette.muted)
                .multilineTextAlignment(.center)
            HStack(spacing: 6) {
                ForEach(weekDays(), id: \.label) { day in
                    VStack(spacing: 6) {
                        Text(day.label)
                            .font(AppFont.inter(12, weight: .semibold))
                            .foregroundStyle(day.today ? Palette.text : Palette.muted)
                        ZStack {
                            RoundedRectangle(cornerRadius: 10)
                                .fill(day.done ? Palette.teal : Palette.surface2)
                                .frame(height: 40)
                            if day.done {
                                Image(systemName: "checkmark")
                                    .font(.system(size: 14, weight: .bold))
                                    .foregroundStyle(Palette.tealInk)
                            }
                        }
                    }
                    .frame(maxWidth: .infinity)
                }
            }
            Spacer()
            Button(L("streak.continue"), action: onContinue)
                .buttonStyle(Button3DStyle(tone: .teal))
        }
        .padding(24)
    }

    struct Day {
        let label: String
        let today: Bool
        let done: Bool
    }

    // Monday to Sunday of this week. A day is done when it lies in the streak that ends today.
    private func weekDays() -> [Day] {
        let calendar = Calendar.current
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: Localizer.shared.lang == .ru ? "ru_RU" : "en_US")
        formatter.setLocalizedDateFormatFromTemplate("EEE")
        let todayIndex = (calendar.component(.weekday, from: today) + 5) % 7 // Monday = 0
        return (0..<7).map { i in
            let offset = i - todayIndex
            let date = calendar.date(byAdding: .day, value: offset, to: today) ?? today
            return Day(label: formatter.string(from: date), today: offset == 0,
                       done: offset <= 0 && offset > -streak)
        }
    }
}
