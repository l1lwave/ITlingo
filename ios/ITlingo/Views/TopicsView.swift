import SwiftUI

// Learning path of the selected course, drawn as a zigzag like the web app.
struct TopicsView: View {
    @EnvironmentObject private var session: SessionStore

    @State private var courses: [CourseView] = []
    @State private var selectedCourse = "java"
    @State private var topics: [TopicView] = []
    @State private var progress: [String: TopicProgress] = [:]
    @State private var stats: Stats?
    @State private var loading = false
    @State private var errorText: String?

    var body: some View {
        NavigationStack {
            ZStack {
                Palette.bg.ignoresSafeArea()
                ScrollView {
                    VStack(spacing: 18) {
                        topBar
                        if courses.count > 1 {
                            coursePicker
                        }
                        if let errorText {
                            Text(errorText)
                                .font(AppFont.inter(14, weight: .semibold))
                                .foregroundStyle(Palette.red)
                                .multilineTextAlignment(.center)
                        }
                        path
                    }
                    .padding(.horizontal, 20)
                    .padding(.top, 8)
                    .padding(.bottom, 32)
                }
                .refreshable { await load() }
                .overlay {
                    if loading && topics.isEmpty { ProgressView().tint(Palette.teal) }
                }
            }
            .toolbar(.hidden, for: .navigationBar)
            .task { await load() }
            .onChange(of: selectedCourse) { _, _ in
                Task { await load() }
            }
            .navigationDestination(for: TopicView.self) { topic in
                TopicSnakeView(topic: topic)
            }
        }
    }

    private var topBar: some View {
        HStack {
            Text(tr("Темы", "Topics"))
                .font(AppFont.inter(24, weight: .heavy))
                .foregroundStyle(Palette.text)
            Spacer()
            StatChip(systemImage: "flame.fill", value: stats.map { "\($0.streakDays)" } ?? "–", tint: Palette.orange)
            StatChip(systemImage: "bolt.fill", value: stats.map { "\($0.xp)" } ?? "–", tint: Palette.gold)
        }
    }

    private var coursePicker: some View {
        Menu {
            ForEach(courses) { course in
                Button(course.title) { selectedCourse = course.slug }
            }
        } label: {
            HStack {
                Text(tr("Курс", "Course"))
                    .font(AppFont.inter(16, weight: .semibold))
                    .foregroundStyle(Palette.muted)
                Spacer()
                Text(courses.first { $0.slug == selectedCourse }?.title ?? "")
                    .font(AppFont.inter(16, weight: .bold))
                    .foregroundStyle(Palette.text)
                Image(systemName: "chevron.up.chevron.down")
                    .foregroundStyle(Palette.muted)
            }
            .card(padding: 14)
        }
    }

    private var path: some View {
        let currentIndex = currentTopicIndex
        return VStack(spacing: 22) {
            ForEach(Array(topics.enumerated()), id: \.element.id) { index, topic in
                NavigationLink(value: topic) {
                    PathNode(number: index + 1, state: nodeState(for: topic.slug, index: index, current: currentIndex))
                }
                .buttonStyle(.plain)
                .accessibilityLabel(topic.title)
                .offset(x: PathLayout.offset(for: index))
            }
        }
        .frame(maxWidth: .infinity)
    }

    // The first topic that is not finished yet; the last one when all are done.
    private var currentTopicIndex: Int {
        topics.firstIndex { topic in
            guard let item = progress[topic.slug] else { return true }
            return item.correct < item.total
        } ?? max(topics.count - 1, 0)
    }

    private func nodeState(for slug: String, index: Int, current: Int) -> PathNode.State {
        if index == current { return .current }
        guard let item = progress[slug], item.correct > 0 else { return .new }
        return .done
    }

    private func load() async {
        loading = true
        errorText = nil
        let lang = URLQueryItem(name: "lang", value: contentLanguage)
        do {
            if courses.isEmpty {
                courses = try await session.api.get([CourseView].self, "api/courses", query: [lang])
            }
            topics = try await session.api.get([TopicView].self, "api/topics",
                                               query: [lang, URLQueryItem(name: "course", value: selectedCourse)])
            let items = try await session.api.get([TopicProgress].self, "api/me/progress")
            progress = Dictionary(uniqueKeysWithValues: items.map { ($0.slug, $0) })
            stats = try await session.api.get(Stats.self, "api/me/stats")
        } catch {
            errorText = error.localizedDescription
        }
        loading = false
    }
}
