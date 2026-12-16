import SwiftUI

struct TopicsView: View {
    @EnvironmentObject private var session: SessionStore

    @State private var courses: [CourseView] = []
    @State private var selectedCourse = "java"
    @State private var topics: [TopicView] = []
    @State private var progress: [String: TopicProgress] = [:]
    @State private var loading = false
    @State private var errorText: String?

    var body: some View {
        NavigationStack {
            List {
                if courses.count > 1 {
                    Section {
                        Picker(tr("Курс", "Course"), selection: $selectedCourse) {
                            ForEach(courses) { course in
                                Text(course.title).tag(course.slug)
                            }
                        }
                    }
                }

                Section {
                    ForEach(topics) { topic in
                        NavigationLink {
                            QuizView(topic: topic)
                        } label: {
                            VStack(alignment: .leading, spacing: 4) {
                                Text(topic.title).font(.headline)
                                Text(progressText(for: topic.slug))
                                    .font(.caption)
                                    .foregroundStyle(.secondary)
                            }
                        }
                    }
                }

                if let errorText {
                    Text(errorText).foregroundStyle(.red)
                }
            }
            .overlay {
                if loading && topics.isEmpty { ProgressView() }
            }
            .navigationTitle(tr("Темы", "Topics"))
            .refreshable { await load() }
            .task { await load() }
            .onChange(of: selectedCourse) { _, _ in
                Task { await load() }
            }
        }
    }

    private func progressText(for slug: String) -> String {
        guard let item = progress[slug] else { return tr("Ещё не начато", "Not started") }
        return tr("Верно: \(item.correct) из \(item.total)", "Correct: \(item.correct) of \(item.total)")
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
        } catch {
            errorText = error.localizedDescription
        }
        loading = false
    }
}
