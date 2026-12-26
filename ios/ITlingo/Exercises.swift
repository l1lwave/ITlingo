import SwiftUI

// The question card shared by all exercise types: Byte, the prompt, and the prompt's text is tappable.
struct PromptRow: View {
    let prompt: String
    let mood: ByteView.Mood
    var sourceIsEnglish: Bool? = nil

    var body: some View {
        HStack(alignment: .top, spacing: 14) {
            ByteView(mood: mood, size: 70)
            TappableText(text: prompt, font: AppFont.inter(22, weight: .bold), color: Palette.text)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}

// Option cards of a CHOICE or LISTEN question. After checking they are locked and mark the correct
// option (check) and the picked wrong one (cross), so the state is not shown by colour alone.
struct OptionList: View {
    @ObservedObject var model: LessonModel
    let options: [String]
    let plainText: Bool

    var body: some View {
        VStack(spacing: 12) {
            ForEach(Array(options.enumerated()), id: \.offset) { index, option in
                optionButton(option, index: index)
            }
        }
    }

    private func optionButton(_ option: String, index: Int) -> some View {
        let result = model.result
        let isCorrect = result.map { $0.correctIndex == index } ?? false
        let isWrong = result.map { !$0.correct && index == model.selected } ?? false
        let isSelected = result == nil && model.selected == index
        let fill: Color = isCorrect ? Palette.greenBg : (isWrong ? Palette.redBg : Palette.surface)
        let stroke: Color = isCorrect ? Palette.teal : (isWrong ? Palette.red : (isSelected ? Palette.blue : Palette.line))

        return Button {
            guard result == nil else { return }
            model.selected = index
        } label: {
            HStack(spacing: 14) {
                Group {
                    if isCorrect {
                        Image(systemName: "checkmark")
                    } else if isWrong {
                        Image(systemName: "xmark")
                    } else {
                        Text("\(index + 1)")
                    }
                }
                .font(AppFont.inter(15, weight: .heavy))
                .foregroundStyle(isCorrect ? Palette.teal : (isWrong ? Palette.red : Palette.muted))
                .frame(width: 28, height: 28)
                .background(RoundedRectangle(cornerRadius: 8).stroke(Palette.line, lineWidth: 2))

                TappableText(text: option,
                             font: plainText ? AppFont.inter(17, weight: .semibold) : .system(size: 17, design: .monospaced),
                             color: isWrong ? Palette.red : Palette.text)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(.horizontal, 18)
            .frame(minHeight: 58)
            .background(RoundedRectangle(cornerRadius: Metrics.radius).fill(fill))
            .overlay(RoundedRectangle(cornerRadius: Metrics.radius).stroke(stroke, lineWidth: 2))
        }
        .buttonStyle(.plain)
    }
}

// TRANSLATE: direction label, the source sentence and a text field. Graded by the backend.
struct TranslateView: View {
    @ObservedObject var model: LessonModel
    let prompt: String
    let direction: String

    var body: some View {
        let toEnglish = direction == "RU_EN"
        VStack(alignment: .leading, spacing: 18) {
            Text(toEnglish ? L("exercise.translateToEnglish") : L("exercise.translateToRussian"))
                .font(AppFont.inter(13, weight: .semibold))
                .foregroundStyle(Palette.muted)
            PromptRow(prompt: prompt, mood: model.mood)
            TextField(L("exercise.yourAnswerPlaceholder"), text: $model.text, axis: .vertical)
                .lineLimit(3...6)
                .font(AppFont.inter(17))
                .foregroundStyle(Palette.text)
                .padding(14)
                .background(RoundedRectangle(cornerRadius: Metrics.radius).fill(Palette.surface))
                .overlay(RoundedRectangle(cornerRadius: Metrics.radius).stroke(Palette.line, lineWidth: 2))
                .disabled(model.result != nil || model.submitting)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
        }
    }
}

// WORD_BANK: tap a bank tile to append it, tap a placed tile to return it. A placed tile leaves an
// empty slot in the bank, so the other tiles do not move.
struct WordBankView: View {
    @ObservedObject var model: LessonModel
    let prompt: String
    let direction: String
    let bank: [String]

    var body: some View {
        let toEnglish = direction == "RU_EN"
        let locked = model.result != nil || model.submitting
        let used = Set(model.placed)
        VStack(alignment: .leading, spacing: 18) {
            Text(toEnglish ? L("exercise.translateToEnglish") : L("exercise.translateToRussian"))
                .font(AppFont.inter(13, weight: .semibold))
                .foregroundStyle(Palette.muted)
            PromptRow(prompt: prompt, mood: model.mood)

            VStack(alignment: .leading, spacing: 10) {
                FlowLayout(spacing: 8) {
                    if model.placed.isEmpty {
                        Text(L("exercise.wordBankHint"))
                            .font(AppFont.inter(15))
                            .foregroundStyle(Palette.muted)
                    }
                    ForEach(model.placed, id: \.self) { index in
                        tile(bank[index], locked: locked) {
                            model.placed.removeAll { $0 == index }
                        }
                    }
                }
                .frame(minHeight: 52, alignment: .topLeading)
                .padding(12)
                .background(RoundedRectangle(cornerRadius: Metrics.radius).fill(Palette.surface))
                .overlay(RoundedRectangle(cornerRadius: Metrics.radius).stroke(Palette.line, lineWidth: 2))

                if !model.placed.isEmpty && !locked {
                    Button(L("exercise.clearAll")) { model.placed = [] }
                        .font(AppFont.inter(14, weight: .semibold))
                        .foregroundStyle(Palette.blue)
                }
            }

            FlowLayout(spacing: 8) {
                ForEach(Array(bank.enumerated()), id: \.offset) { index, word in
                    if used.contains(index) {
                        tile(word, locked: true, slot: true) {}
                    } else {
                        tile(word, locked: locked) {
                            model.placed.append(index)
                        }
                    }
                }
            }
        }
    }

    private func tile(_ word: String, locked: Bool, slot: Bool = false, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(word)
                .font(AppFont.inter(16, weight: .semibold))
                .foregroundStyle(slot ? Color.clear : Palette.text)
                .padding(.horizontal, 12)
                .frame(minHeight: 40)
                .background(RoundedRectangle(cornerRadius: 12).fill(slot ? Palette.surface2.opacity(0.4) : Palette.surface2))
                .overlay(RoundedRectangle(cornerRadius: 12).stroke(Palette.line, lineWidth: 2))
        }
        .buttonStyle(.plain)
        .disabled(locked)
    }
}

// TRANSCRIBE: play the English text (normal or slow), type what was heard.
struct TranscribeView: View {
    @ObservedObject var model: LessonModel
    let prompt: String
    let audioText: String
    @StateObject private var speaker = Speaker()

    var body: some View {
        let checked = model.result != nil
        VStack(alignment: .leading, spacing: 18) {
            Text(L("quiz.question"))
                .font(AppFont.inter(13, weight: .semibold))
                .foregroundStyle(Palette.muted)
            PromptRow(prompt: prompt, mood: model.mood)
            ListenControls(speaker: speaker, audioText: audioText, slowAvailable: true)
            TextField(L("exercise.typeWhatYouHear"), text: $model.text, axis: .vertical)
                .lineLimit(3...6)
                .font(AppFont.inter(17))
                .foregroundStyle(Palette.text)
                .padding(14)
                .background(RoundedRectangle(cornerRadius: Metrics.radius).fill(Palette.surface))
                .overlay(RoundedRectangle(cornerRadius: Metrics.radius).stroke(Palette.line, lineWidth: 2))
                .disabled(checked || model.submitting)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
            if checked {
                TranscriptBox(text: audioText)
            }
        }
        .onDisappear { speaker.stop() }
    }
}

// LISTEN: play the passage, then answer like a CHOICE question.
struct ListenView: View {
    @ObservedObject var model: LessonModel
    let prompt: String
    let audioText: String
    let options: [String]
    let plainText: Bool
    @StateObject private var speaker = Speaker()
    @State private var played = false

    var body: some View {
        VStack(alignment: .leading, spacing: 18) {
            Text(L("quiz.question"))
                .font(AppFont.inter(13, weight: .semibold))
                .foregroundStyle(Palette.muted)
            ListenControls(speaker: speaker, audioText: audioText, slowAvailable: false, played: $played)
            PromptRow(prompt: prompt, mood: model.mood)
            OptionList(model: model, options: options, plainText: plainText)
            if model.result != nil {
                TranscriptBox(text: audioText)
            }
        }
        .onDisappear { speaker.stop() }
    }
}

// The play button (and the slow replay of TRANSCRIBE). Speech starts only from a tap.
struct ListenControls: View {
    @ObservedObject var speaker: Speaker
    let audioText: String
    var slowAvailable: Bool
    var played: Binding<Bool>? = nil

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 16) {
                Button {
                    speaker.play(audioText)
                    played?.wrappedValue = true
                } label: {
                    Image(systemName: "speaker.wave.2.fill")
                        .font(.system(size: 26, weight: .bold))
                        .foregroundStyle(Palette.tealInk)
                        .frame(width: 64, height: 64)
                        .background(Circle().fill(speaker.speaking ? Palette.tealDark : Palette.teal))
                }
                .accessibilityLabel(L("exercise.play"))
                VStack(alignment: .leading, spacing: 6) {
                    Text(L("exercise.listenHint"))
                        .font(AppFont.inter(14))
                        .foregroundStyle(Palette.muted)
                    if slowAvailable {
                        Button(L("exercise.playSlow")) { speaker.play(audioText, slow: true) }
                            .font(AppFont.inter(15, weight: .semibold))
                            .foregroundStyle(Palette.blue)
                    } else if played?.wrappedValue == true {
                        Button(L("exercise.replay")) { speaker.play(audioText) }
                            .font(AppFont.inter(15, weight: .semibold))
                            .foregroundStyle(Palette.blue)
                    }
                }
            }
        }
    }
}

// The passage text, shown after checking (the web's transcript panel).
struct TranscriptBox: View {
    let text: String

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(L("exercise.transcript"))
                .font(AppFont.inter(13, weight: .semibold))
                .foregroundStyle(Palette.muted)
            TappableText(text: text, font: AppFont.inter(16), color: Palette.text)
        }
        .padding(14)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: Metrics.radius).fill(Palette.surface))
        .overlay(RoundedRectangle(cornerRadius: Metrics.radius).stroke(Palette.line, lineWidth: 2))
    }
}

// MATCH: tap an item on one side, then its pair on the other side; tap a paired item to unpair it.
struct MatchView: View {
    @ObservedObject var model: LessonModel
    let prompt: String
    let left: [String]
    let right: [String]
    let plainText: Bool
    @State private var active: (side: Int, index: Int)?   // side 0 = left, 1 = right

    var body: some View {
        let locked = model.result != nil || model.submitting
        VStack(alignment: .leading, spacing: 18) {
            PromptRow(prompt: prompt, mood: model.mood)
            Text(L("exercise.matchHint"))
                .font(AppFont.inter(14))
                .foregroundStyle(Palette.muted)
            HStack(alignment: .top, spacing: 12) {
                column(side: 0, items: left, locked: locked)
                column(side: 1, items: right, locked: locked)
            }
        }
    }

    private func pairPosition(side: Int, index: Int) -> Int? {
        model.pairs.firstIndex { $0[side] == index }
    }

    private func column(side: Int, items: [String], locked: Bool) -> some View {
        VStack(spacing: 10) {
            ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                let position = pairPosition(side: side, index: index)
                let isActive = active.map { $0.side == side && $0.index == index } ?? false
                Button {
                    tap(side: side, index: index)
                } label: {
                    HStack(spacing: 6) {
                        Text(item)
                            .font(plainText ? AppFont.inter(15, weight: .semibold) : .system(size: 15, design: .monospaced))
                            .foregroundStyle(Palette.text)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        if let position {
                            Text("\(position + 1)")
                                .font(AppFont.inter(13, weight: .heavy))
                                .foregroundStyle(Palette.tealInk)
                                .frame(width: 22, height: 22)
                                .background(Circle().fill(Palette.teal))
                        }
                    }
                    .padding(12)
                    .frame(maxWidth: .infinity, minHeight: 52, alignment: .leading)
                    .background(RoundedRectangle(cornerRadius: 12).fill(position != nil ? Palette.greenBg : Palette.surface))
                    .overlay(RoundedRectangle(cornerRadius: 12).stroke(isActive ? Palette.blue : (position != nil ? Palette.teal : Palette.line), lineWidth: 2))
                }
                .buttonStyle(.plain)
                .disabled(locked)
            }
        }
        .frame(maxWidth: .infinity)
    }

    private func tap(side: Int, index: Int) {
        if let position = pairPosition(side: side, index: index) {
            model.pairs.remove(at: position)
            active = nil
            return
        }
        guard let current = active, current.side != side else {
            // First pick, or another pick on the same side: the newest pick becomes active.
            active = (active?.side == side && active?.index == index) ? nil : (side, index)
            return
        }
        let pair = side == 0 ? [index, current.index] : [current.index, index]
        model.pairs.append(pair)
        active = nil
    }
}
