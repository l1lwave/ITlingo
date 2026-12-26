import SwiftUI

// Routes of the Practice tab (ADR 0006): review of mistakes, and the flashcards.
struct MistakesRoute: Hashable {}
struct CardsRoute: Hashable {}

// Practice tab: the two activities with their counts. The mistakes count is for the current course;
// the known-cards count is read from this device.
struct PracticeTab: View {
    @EnvironmentObject private var session: SessionStore
    @State private var path = NavigationPath()
    @State private var mistakesCount: Int?
    @State private var cardsTotal: Int?

    var body: some View {
        NavigationStack(path: $path) {
            ZStack {
                Palette.bg.ignoresSafeArea()
                VStack(spacing: 0) {
                    TopStatsBar()
                    ScrollView {
                        VStack(alignment: .leading, spacing: 16) {
                            Text(L("practice.title"))
                                .font(AppFont.inter(24, weight: .heavy))
                                .foregroundStyle(Palette.text)
                            NavigationLink(value: MistakesRoute()) {
                                practiceCard(
                                    title: L("practice.mistakesTitle"),
                                    subtitle: mistakesCount.map { L("practice.mistakesCount", ["n": $0]) } ?? "",
                                    tint: Palette.teal,
                                    icon: "target"
                                )
                            }
                            .buttonStyle(.plain)
                            NavigationLink(value: CardsRoute()) {
                                practiceCard(
                                    title: L("practice.cardsTitle"),
                                    subtitle: cardsTotal.map { L("practice.cardsKnown", ["known": CardProgress.knownCount(), "total": $0]) } ?? "",
                                    tint: Palette.blue,
                                    icon: "rectangle.stack.fill"
                                )
                            }
                            .buttonStyle(.plain)
                        }
                        .padding(.horizontal, 20)
                        .padding(.top, 8)
                    }
                }
            }
            .toolbar(.hidden, for: .navigationBar)
            .navigationDestination(for: MistakesRoute.self) { _ in
                LessonScreen(
                    model: LessonModel(source: .mistakes(course: session.scopeSlug), session: session),
                    plainText: session.course?.kind == "LANGUAGE",
                    completeTitle: L("mistakes.completeTitle")
                )
            }
            .navigationDestination(for: CardsRoute.self) { _ in
                FlashcardsView()
            }
        }
        .environment(\.popToRoot) { path = NavigationPath() }
        .task(id: "\(session.courseStatus)-\(session.scopeSlug ?? "all")-\(LangKey.current)") {
            await loadCounts()
        }
    }

    private func practiceCard(title: String, subtitle: String, tint: Color, icon: String) -> some View {
        HStack(spacing: 14) {
            VStack(alignment: .leading, spacing: 6) {
                Text(title)
                    .font(AppFont.inter(20, weight: .heavy))
                    .foregroundStyle(Palette.text)
                if !subtitle.isEmpty {
                    Text(subtitle)
                        .font(AppFont.inter(15, weight: .semibold))
                        .foregroundStyle(Palette.muted)
                }
            }
            Spacer()
            Image(systemName: icon)
                .font(.system(size: 30, weight: .bold))
                .foregroundStyle(tint)
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .card(padding: 0)
    }

    private func loadCounts() async {
        guard session.courseStatus != .loading else { return }
        var mistakeQuery = [session.langItem]
        if let scope = session.scopeSlug { mistakeQuery.append(URLQueryItem(name: "course", value: scope)) }
        mistakesCount = (try? await session.api.get([QuestionView].self, "api/me/mistakes", query: mistakeQuery))?.count
        cardsTotal = (try? await session.api.get([Flashcard].self, "api/flashcards",
                                                 query: [session.langItem, URLQueryItem(name: "course", value: CardProgress.course)]))?.count
    }
}

// IT English flashcards (ADR 0006 point 5). Progress is kept on this device as a JSON array of slugs.
struct FlashcardsView: View {
    @EnvironmentObject private var session: SessionStore
    @Environment(\.popToRoot) private var popToRoot
    @State private var cards: [Flashcard] = []
    @State private var queue: [Flashcard] = []
    @State private var size = 0
    @State private var done = 0
    @State private var flipped = false
    @State private var loaded = false
    @State private var errorText: String?

    var body: some View {
        ZStack {
            Palette.bg.ignoresSafeArea()
            VStack(spacing: 18) {
                HStack(spacing: 14) {
                    Button(action: popToRoot) {
                        Image(systemName: "xmark")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundStyle(Palette.muted)
                            .frame(width: 44, height: 44)
                    }
                    .accessibilityLabel(L("cards.close"))
                    ProgressView(value: Double(done), total: Double(max(size, 1)))
                        .tint(Palette.teal)
                        .frame(height: 12)
                }
                .padding(.horizontal, 16)

                if let errorText {
                    Text(errorText).foregroundStyle(Palette.red).font(AppFont.inter(15))
                    Spacer()
                } else if !loaded {
                    ProgressView().tint(Palette.teal)
                    Spacer()
                } else if let card = queue.first {
                    flashcard(card)
                    HStack(spacing: 12) {
                        Button(L("cards.again")) { again() }
                            .buttonStyle(Button3DStyle(tone: .ghost))
                            .disabled(!flipped)
                        Button(L("cards.know")) { know(card) }
                            .buttonStyle(Button3DStyle(tone: .teal))
                            .disabled(!flipped)
                    }
                    .padding(.horizontal, 20)
                } else {
                    VStack(spacing: 18) {
                        ByteView(mood: .joy, size: 140)
                        Text(L("cards.doneTitle"))
                            .font(AppFont.inter(24, weight: .heavy))
                            .foregroundStyle(Palette.text)
                        Button(L("cards.restart")) { restart() }
                            .buttonStyle(Button3DStyle(tone: .teal))
                        Button(L("cards.back"), action: popToRoot)
                            .buttonStyle(Button3DStyle(tone: .ghost))
                    }
                    .padding(24)
                    Spacer()
                }
            }
            .padding(.top, 8)
        }
        .toolbar(.hidden, for: .navigationBar)
        .toolbar(.hidden, for: .tabBar)
        .task { await load() }
    }

    private func flashcard(_ card: Flashcard) -> some View {
        Button {
            withAnimation(.easeInOut(duration: 0.3)) { flipped.toggle() }
        } label: {
            VStack(spacing: 16) {
                if flipped {
                    Text(card.meaning)
                        .font(AppFont.inter(24, weight: .heavy))
                        .foregroundStyle(Palette.text)
                    Text("“\(card.example)”")
                        .font(AppFont.inter(17))
                        .foregroundStyle(Palette.muted)
                        .multilineTextAlignment(.center)
                } else {
                    Text(card.term)
                        .font(AppFont.inter(32, weight: .heavy))
                        .foregroundStyle(Palette.text)
                    Text(L("cards.flipHint"))
                        .font(AppFont.inter(14))
                        .foregroundStyle(Palette.muted)
                }
            }
            .padding(24)
            .frame(maxWidth: .infinity, minHeight: 320)
            .background(RoundedRectangle(cornerRadius: 24).fill(Palette.surface))
            .overlay(RoundedRectangle(cornerRadius: 24).stroke(Palette.line, lineWidth: 2))
            .rotation3DEffect(.degrees(flipped ? 180 : 0), axis: (x: 0, y: 1, z: 0))
            .padding(.horizontal, 20)
        }
        .buttonStyle(.plain)
    }

    private func load() async {
        do {
            cards = try await session.api.get([Flashcard].self, "api/flashcards",
                                              query: [session.langItem, URLQueryItem(name: "course", value: CardProgress.course)])
            restart(keepKnown: true)
            loaded = true
        } catch {
            errorText = L("login.errors.network")
        }
    }

    private func restart(keepKnown: Bool = false) {
        if !keepKnown { CardProgress.saveKnown([]) }
        let known = Set(CardProgress.loadKnown())
        queue = cards.filter { !known.contains($0.slug) }
        size = queue.count
        done = 0
        flipped = false
    }

    private func know(_ card: Flashcard) {
        CardProgress.saveKnown(CardProgress.loadKnown().filter { $0 != card.slug } + [card.slug])
        queue.removeFirst()
        done += 1
        flipped = false
    }

    private func again() {
        guard let first = queue.first else { return }
        queue.removeFirst()
        queue.append(first)
        flipped = false
    }
}

// Flashcard progress on this device (ADR 0006 point 5): a JSON array of card slugs.
enum CardProgress {
    static let course = "english-it"
    private static let key = "itlingo.cards.known"

    static func loadKnown() -> [String] {
        guard let data = UserDefaults.standard.data(forKey: key),
              let slugs = try? JSONDecoder().decode([String].self, from: data) else { return [] }
        return slugs
    }

    static func saveKnown(_ slugs: [String]) {
        if let data = try? JSONEncoder().encode(slugs) {
            UserDefaults.standard.set(data, forKey: key)
        }
    }

    static func knownCount() -> Int { loadKnown().count }
}
