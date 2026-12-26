import SwiftUI

// The questions of one topic as a zigzag (F5). Tapping a node opens the lesson from that question.
// No progress per question is known yet, so every node is neutral.
struct TopicSnakeView: View {
    let slug: String

    @EnvironmentObject private var session: SessionStore
    @State private var title: String?
    @State private var questionCount = 0
    @State private var loading = true
    @State private var errorText: String?

    var body: some View {
        ZStack {
            Palette.bg.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 18) {
                    VStack(alignment: .leading, spacing: 6) {
                        Text(title ?? "")
                            .font(AppFont.inter(24, weight: .heavy))
                            .foregroundStyle(Palette.text)
                        if title != nil {
                            Text(L("topicSnake.questions", ["count": questionCount]))
                                .font(AppFont.inter(15, weight: .semibold))
                                .foregroundStyle(Palette.muted)
                        }
                    }
                    if let errorText {
                        Text(errorText)
                            .font(AppFont.inter(14, weight: .semibold))
                            .foregroundStyle(Palette.red)
                    } else if !loading && title == nil {
                        Text(L("topicSnake.notFound"))
                            .font(AppFont.inter(16))
                            .foregroundStyle(Palette.red)
                    } else if !loading && questionCount == 0 {
                        Text(L("topicSnake.empty"))
                            .font(AppFont.inter(16))
                            .foregroundStyle(Palette.muted)
                    }
                    ForEach(0..<questionCount, id: \.self) { index in
                        NavigationLink(value: LessonRoute(slug: slug, start: index)) {
                            PathNode(state: .new) {
                                Text("\(index + 1)")
                                    .font(AppFont.inter(22, weight: .heavy))
                            }
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel(L("topicSnake.node", ["n": index + 1]))
                        .frame(maxWidth: .infinity)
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
        .navigationBarTitleDisplayMode(.inline)
        .toolbarColorScheme(.dark, for: .navigationBar)
        .toolbarBackground(Palette.bg, for: .navigationBar)
        .toolbarBackground(.visible, for: .navigationBar)
        .toolbar(.hidden, for: .tabBar)
        .task { await load() }
    }

    private func load() async {
        loading = true
        errorText = nil
        do {
            var topicQuery = [session.langItem]
            if let scope = session.scopeSlug { topicQuery.append(URLQueryItem(name: "course", value: scope)) }
            let topics = try await session.api.get([TopicView].self, "api/topics", query: topicQuery)
            let questions = try await session.api.get([QuestionView].self, "api/topics/\(slug)/questions",
                                                      query: [session.langItem])
            title = topics.first { $0.slug == slug }?.title
            questionCount = questions.count
        } catch {
            errorText = L("quiz.submitError")
        }
        loading = false
    }
}
