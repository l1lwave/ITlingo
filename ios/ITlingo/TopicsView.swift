import SwiftUI

// Routes of the Topics tab: a topic opens its question snake, a question opens the lesson from it.
struct TopicRoute: Hashable { let slug: String }
struct LessonRoute: Hashable { let slug: String; let start: Int }

// The ten English themes; their lesson slugs look like en-<theme>-NN (NN = 01..10).
private let themes = ["memory", "hardware", "software", "network", "dev", "cloud", "security", "database", "mobile", "support"]

private func themeOf(_ slug: String) -> String? {
    guard let code = slug.wholeMatch(of: /en-([a-z]+)-\d{2}/)?.1 else { return nil }
    return themes.first { $0 == String(code) }
}

enum PathState { case done, started, new }

struct PathNodeData: Identifiable {
    let slug: String
    let title: String
    let state: PathState
    let correct: Int
    let total: Int
    let theme: String?
    var id: String { slug }
    var percent: Double { total > 0 ? Double(correct) / Double(total) * 100 : 0 }
}

// Joins topics (in API order) with progress by slug. A topic without progress counts as new.
func buildPath(topics: [TopicView], progress: [TopicProgress]) -> [PathNodeData] {
    let bySlug = Dictionary(progress.map { ($0.slug, $0) }, uniquingKeysWith: { first, _ in first })
    return topics.map { topic in
        let item = bySlug[topic.slug]
        let correct = item?.correct ?? 0
        let total = item?.total ?? 0
        let state: PathState = (total > 0 && correct == total) ? .done : (correct > 0 && correct < total ? .started : .new)
        return PathNodeData(slug: topic.slug, title: topic.title, state: state, correct: correct, total: total,
                            theme: themeOf(topic.slug))
    }
}

// Top of every signed-in tab: course switcher on the left, streak and XP on the right (TopStats on the web).
struct TopStatsBar: View {
    @EnvironmentObject private var session: SessionStore
    @State private var showCourses = false

    var body: some View {
        HStack(spacing: 12) {
            if session.courseStatus != .unavailable {
                Button {
                    showCourses = true
                } label: {
                    HStack(spacing: 8) {
                        CourseBadge(course: session.course)
                        Image(systemName: "chevron.down")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundStyle(Palette.muted)
                    }
                }
                .disabled(session.course == nil)
                .sheet(isPresented: $showCourses) {
                    CourseSheet()
                        .presentationDetents([.medium, .large])
                }
            }
            Spacer()
            StatChip(systemImage: "flame.fill", value: session.stats.map { "\($0.streakDays)" } ?? "–", tint: Palette.orange)
            StatChip(systemImage: "bolt.fill", value: session.stats.map { "\($0.xp)" } ?? "–", tint: Palette.gold)
        }
        .padding(.horizontal, 20)
        .padding(.top, 8)
        .padding(.bottom, 4)
    }
}

// Bottom sheet with the courses in two groups (ADR 0005).
struct CourseSheet: View {
    @EnvironmentObject private var session: SessionStore
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        ZStack {
            Palette.bg.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 18) {
                    Text(L("course.sheetTitle"))
                        .font(AppFont.inter(22, weight: .heavy))
                        .foregroundStyle(Palette.text)
                    group(L("course.groupProgramming"), kind: "PROGRAMMING")
                    group(L("course.groupLanguage"), kind: "LANGUAGE")
                }
                .padding(20)
            }
        }
    }

    @ViewBuilder
    private func group(_ title: String, kind: String) -> some View {
        let items = session.courses.filter { $0.kind == kind }
        if !items.isEmpty {
            VStack(alignment: .leading, spacing: 10) {
                Text(title)
                    .font(AppFont.inter(13, weight: .bold))
                    .foregroundStyle(Palette.muted)
                VStack(spacing: 0) {
                    ForEach(items) { course in
                        Button {
                            session.chooseCourse(course)
                            dismiss()
                        } label: {
                            HStack(spacing: 14) {
                                CourseBadge(course: course)
                                Text(course.title)
                                    .font(AppFont.inter(17, weight: .semibold))
                                    .foregroundStyle(Palette.text)
                                Spacer()
                                if course.slug == session.course?.slug {
                                    Image(systemName: "checkmark")
                                        .foregroundStyle(Palette.teal)
                                }
                            }
                            .padding(14)
                        }
                        .buttonStyle(.plain)
                        if course.id != items.last?.id {
                            Divider().overlay(Palette.line)
                        }
                    }
                }
                .card(padding: 0)
            }
        }
    }
}

// The Topics tab: the learning path of the chosen course, with the navigation to snakes and lessons.
struct TopicsTab: View {
    @EnvironmentObject private var session: SessionStore
    @State private var path = NavigationPath()

    var body: some View {
        NavigationStack(path: $path) {
            ZStack {
                Palette.bg.ignoresSafeArea()
                VStack(spacing: 0) {
                    TopStatsBar()
                    PathScreen()
                }
            }
            .toolbar(.hidden, for: .navigationBar)
            .navigationDestination(for: TopicRoute.self) { route in
                TopicSnakeView(slug: route.slug)
            }
            .navigationDestination(for: LessonRoute.self) { route in
                LessonScreen(model: LessonModel(source: .topic(slug: route.slug, startIndex: route.start), session: session),
                             plainText: session.course?.kind == "LANGUAGE")
            }
        }
        .environment(\.popToRoot) { path = NavigationPath() }
        .task { await session.loadCourses() }
    }
}

// Topic path (mock screen 1): a banner for the current topic, then one round node per topic.
struct PathScreen: View {
    @EnvironmentObject private var session: SessionStore
    @State private var nodes: [PathNodeData] = []
    @State private var errorText: String?
    @State private var pickerOpen = false

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                if let errorText {
                    Text(errorText)
                        .font(AppFont.inter(14, weight: .semibold))
                        .foregroundStyle(Palette.red)
                }
                if !nodes.isEmpty {
                    banner
                    ZStack(alignment: .top) {
                        pathRows
                    }
                    .padding(.bottom, 32)
                }
            }
            .padding(.horizontal, 20)
            .padding(.top, 8)
        }
        .task(id: "\(session.courseStatus)-\(session.scopeSlug ?? "all")-\(LangKey.current)") {
            await load()
        }
    }

    private var currentIndex: Int? { nodes.firstIndex { $0.state != .done } }

    @ViewBuilder
    private var banner: some View {
        if let index = currentIndex {
            let current = nodes[index]
            VStack(spacing: 0) {
                Button {
                    withAnimation { pickerOpen.toggle() }
                } label: {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(L("path.kicker", ["n": index + 1, "correct": current.correct, "total": current.total]))
                            .font(AppFont.inter(13, weight: .semibold))
                            .foregroundStyle(Palette.muted)
                        Text(current.title)
                            .font(AppFont.inter(18, weight: .bold))
                            .foregroundStyle(Palette.text)
                            .multilineTextAlignment(.leading)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .card()
                }
                .buttonStyle(.plain)
                if pickerOpen {
                    picker(current: index)
                }
            }
        } else {
            VStack(alignment: .leading, spacing: 4) {
                Text(L("path.allDoneHint"))
                    .font(AppFont.inter(13, weight: .semibold))
                    .foregroundStyle(Palette.muted)
                Text(L("path.allDone"))
                    .font(AppFont.inter(18, weight: .bold))
                    .foregroundStyle(Palette.text)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .card()
        }
    }

    // Every topic of the course in path order. Tapping one opens its snake.
    private func picker(current: Int) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack {
                Text(L("path.pickerTitle"))
                    .font(AppFont.inter(16, weight: .bold))
                    .foregroundStyle(Palette.text)
                Spacer()
                Button(L("path.pickerClose")) { withAnimation { pickerOpen = false } }
                    .font(AppFont.inter(14, weight: .semibold))
                    .foregroundStyle(Palette.muted)
            }
            .padding(14)
            ForEach(Array(nodes.enumerated()), id: \.element.id) { index, node in
                NavigationLink(value: TopicRoute(slug: node.slug)) {
                    HStack {
                        Text(node.title)
                            .font(AppFont.inter(15, weight: index == current ? .bold : .semibold))
                            .foregroundStyle(Palette.text)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        if node.total > 0 {
                            Text("\(node.correct)/\(node.total)")
                                .font(AppFont.inter(13, weight: .bold))
                                .foregroundStyle(node.state == .done ? Palette.teal : Palette.muted)
                        }
                    }
                    .padding(.horizontal, 14)
                    .frame(minHeight: 48)
                }
                .buttonStyle(.plain)
            }
        }
        .card(padding: 0)
    }

    private var pathRows: some View {
        VStack(spacing: 18) {
            ForEach(Array(nodes.enumerated()), id: \.element.id) { index, node in
                if let theme = node.theme, theme != nodes[safe: index - 1]?.theme {
                    divider(theme)
                }
                pathRow(node, index: index)
            }
        }
    }

    private func divider(_ theme: String) -> some View {
        HStack(spacing: 10) {
            Rectangle().fill(Palette.line).frame(height: 1)
            Text(L("path.theme.\(theme)"))
                .font(AppFont.inter(13, weight: .bold))
                .foregroundStyle(Palette.muted)
                .fixedSize()
            Rectangle().fill(Palette.line).frame(height: 1)
        }
        .padding(.vertical, 4)
    }

    private func pathRow(_ node: PathNodeData, index: Int) -> some View {
        let offset = PathLayout.offset(for: index)
        let isCurrent = index == currentIndex
        let byteOnLeft = offset > 0
        return ZStack {
            HStack(spacing: 0) {
                if isCurrent && byteOnLeft {
                    ByteView(mood: .wave, size: 110)
                    Spacer(minLength: 0)
                }
                if isCurrent && !byteOnLeft {
                    Spacer(minLength: 0)
                    ByteView(mood: .wave, size: 110)
                }
            }
            NavigationLink(value: TopicRoute(slug: node.slug)) {
                PathNode(state: isCurrent ? .current : (node.state == .new ? .new : .done),
                         percent: node.percent) {
                    Image(systemName: node.state == .done ? "checkmark" : "chevron.left.forwardslash.chevron.right")
                        .font(.system(size: 30, weight: .bold))
                }
                .overlay(alignment: .top) {
                    if isCurrent {
                        Text(L("path.start"))
                            .font(AppFont.inter(13, weight: .heavy))
                            .foregroundStyle(Palette.tealInk)
                            .padding(.horizontal, 10)
                            .padding(.vertical, 4)
                            .background(Capsule().fill(Palette.teal))
                            .offset(y: -34)
                    }
                }
            }
            .buttonStyle(.plain)
            .accessibilityLabel(node.title)
            .offset(x: offset)
        }
    }

    private func load() async {
        errorText = nil
        guard session.courseStatus != .loading else { return }
        do {
            var query = [session.langItem]
            if let slug = session.scopeSlug { query.append(URLQueryItem(name: "course", value: slug)) }
            let topics = try await session.api.get([TopicView].self, "api/topics", query: query)
            let progress = try await session.api.get([TopicProgress].self, "api/me/progress")
            nodes = buildPath(topics: topics, progress: progress)
        } catch {
            errorText = L("login.errors.network")
        }
    }
}

// Current language as a task id (the path reloads on a language switch).
enum LangKey {
    static var current: String { Localizer.shared.lang.rawValue }
}

extension Array {
    subscript(safe index: Int) -> Element? {
        indices.contains(index) ? self[index] : nil
    }
}
