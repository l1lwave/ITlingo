import SwiftUI

// The questions of one topic as a zigzag. Tapping a question starts the lesson from it.
struct TopicSnakeView: View {
    let topic: TopicView

    @EnvironmentObject private var session: SessionStore

    @State private var questionCount = 0
    @State private var loading = true
    @State private var errorText: String?

    var body: some View {
        ZStack {
            Palette.bg.ignoresSafeArea()
            ScrollView {
                VStack(spacing: 22) {
                    VStack(alignment: .leading, spacing: 6) {
                        Text(topic.title)
                            .font(AppFont.inter(24, weight: .heavy))
                            .foregroundStyle(Palette.text)
                        Text(tr("Вопросов: \(questionCount)", "Questions: \(questionCount)"))
                            .font(AppFont.inter(15, weight: .semibold))
                            .foregroundStyle(Palette.muted)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)

                    if let errorText {
                        Text(errorText)
                            .font(AppFont.inter(14, weight: .semibold))
                            .foregroundStyle(Palette.red)
                    }

                    if !loading && questionCount == 0 && errorText == nil {
                        Text(tr("В этой теме пока нет вопросов", "This topic has no questions yet"))
                            .font(AppFont.inter(16))
                            .foregroundStyle(Palette.muted)
                    }

                    ForEach(0..<questionCount, id: \.self) { index in
                        NavigationLink {
                            QuizView(topic: topic, startIndex: index)
                        } label: {
                            PathNode(number: index + 1, state: .new)
                        }
                        .buttonStyle(.plain)
                        .offset(x: PathLayout.offset(for: index))
                    }
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 16)
            }
            .overlay {
                if loading { ProgressView().tint(Palette.teal) }
            }
        }
        .navigationTitle(topic.title)
        .navigationBarTitleDisplayMode(.inline)
        .toolbarColorScheme(.dark, for: .navigationBar)
        .task { await load() }
    }

    private func load() async {
        loading = true
        do {
            let all = try await session.api.get([QuestionView].self,
                                                "api/topics/\(topic.slug)/questions",
                                                query: [URLQueryItem(name: "lang", value: contentLanguage)])
            questionCount = all.filter { $0.type == "CHOICE" || ($0.type == "LISTEN" && $0.options != nil) }.count
        } catch {
            errorText = error.localizedDescription
        }
        loading = false
    }
}
